package com.smartroute.ui;

import com.smartroute.model.Edge;
import com.smartroute.model.Location;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Peta interaktif berbasis tile OpenStreetMap (tanpa library tambahan).
 * Drag = geser, scroll = zoom, klik titik lokasi = pilih asal/tujuan.
 * Butuh koneksi internet untuk memuat gambar peta; tanpa internet, graf dan rute tetap tampil.
 */
public class MapPanel extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int TILE = 256;
    private static final int MIN_ZOOM = 3, MAX_ZOOM = 17;
    private static final String USER_AGENT = "SmartRoute-StudentProject/1.0 (Java Swing)";

    /**
     * Garis rute di peta. Jika label null, garis tidak muncul di legenda (mis. efek sorot).
     * offsetPx menggeser garis ke samping agar rute yang jalurnya identik tetap terlihat berdampingan.
     */
    public record RouteLine(List<Location> points, Color color, float width, String label, float offsetPx) {}

    private double centerLat = -6.35, centerLon = 106.80;
    private int zoom = 10;

    private List<Location> locations = List.of();
    private List<Edge> edges = List.of();
    private final Map<Integer, Location> locById = new HashMap<>();
    private List<RouteLine> routes = List.of();
    private Location origin, destination;
    private Consumer<Location> clickListener;

    private final Map<String, BufferedImage> cache = Collections.synchronizedMap(
            new LinkedHashMap<>(256, 0.75f, true) {
                private static final long serialVersionUID = 1L;

                @Override
                protected boolean removeEldestEntry(Map.Entry<String, BufferedImage> e) {
                    return size() > 300;
                }
            });
    private final Set<String> loading = ConcurrentHashMap.newKeySet();
    private final Map<String, Long> failedAt = new ConcurrentHashMap<>();
    private final ExecutorService pool = Executors.newFixedThreadPool(4, r -> {
        Thread t = new Thread(r, "tile-loader");
        t.setDaemon(true);
        return t;
    });

    public MapPanel() {
        setPreferredSize(new Dimension(800, 600));
        setBackground(new Color(0xE5E3DF));

        MouseAdapter ma = new MouseAdapter() {
            private Point last;
            private int moved;

            @Override
            public void mousePressed(MouseEvent e) {
                last = e.getPoint();
                moved = 0;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (last == null) return;
                int dx = e.getX() - last.x, dy = e.getY() - last.y;
                moved += Math.abs(dx) + Math.abs(dy);
                last = e.getPoint();
                double cx = worldX(centerLon, zoom) - dx;
                double cy = worldY(centerLat, zoom) - dy;
                centerLon = lonFromX(cx, zoom);
                centerLat = Math.max(-84, Math.min(84, latFromY(cy, zoom)));
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (moved < 5 && clickListener != null) {
                    Location hit = hitTest(e.getPoint());
                    if (hit != null) clickListener.accept(hit);
                }
                last = null;
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                int nz = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom - e.getWheelRotation()));
                if (nz == zoom) return;
                Point p = e.getPoint();
                double ox = p.x - getWidth() / 2.0, oy = p.y - getHeight() / 2.0;
                double lat = latFromY(worldY(centerLat, zoom) + oy, zoom);
                double lon = lonFromX(worldX(centerLon, zoom) + ox, zoom);
                zoom = nz;
                centerLon = lonFromX(worldX(lon, zoom) - ox, zoom);
                centerLat = latFromY(worldY(lat, zoom) - oy, zoom);
                repaint();
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        addMouseWheelListener(ma);
    }

    // ---------- API ----------

    public void setData(List<Location> locs, List<Edge> edgeList) {
        this.locations = locs;
        this.edges = edgeList;
        locById.clear();
        for (Location l : locs) locById.put(l.id(), l);
        fitTo(locs);
    }

    public void setRoutes(List<RouteLine> lines) {
        this.routes = lines;
        repaint();
    }

    public void setEndpoints(Location origin, Location destination) {
        this.origin = origin;
        this.destination = destination;
        repaint();
    }

    public void setOnLocationClick(Consumer<Location> listener) {
        this.clickListener = listener;
    }

    public void fitTo(Collection<Location> pts) {
        if (pts.isEmpty()) return;
        double minLat = 90, maxLat = -90, minLon = 180, maxLon = -180;
        for (Location l : pts) {
            minLat = Math.min(minLat, l.latitude());
            maxLat = Math.max(maxLat, l.latitude());
            minLon = Math.min(minLon, l.longitude());
            maxLon = Math.max(maxLon, l.longitude());
        }
        int w = Math.max(getWidth(), 600), h = Math.max(getHeight(), 450);
        int z = MAX_ZOOM;
        for (; z > MIN_ZOOM; z--) {
            double pw = worldX(maxLon, z) - worldX(minLon, z);
            double ph = worldY(minLat, z) - worldY(maxLat, z);
            if (pw < w - 140 && ph < h - 140) break;
        }
        zoom = z;
        centerLat = (minLat + maxLat) / 2;
        centerLon = (minLon + maxLon) / 2;
        repaint();
    }

    // ---------- proyeksi Web Mercator ----------

    private static double worldX(double lon, int z) {
        return (lon + 180.0) / 360.0 * TILE * (1L << z);
    }

    private static double worldY(double lat, int z) {
        double s = Math.sin(Math.toRadians(lat));
        return (0.5 - Math.log((1 + s) / (1 - s)) / (4 * Math.PI)) * TILE * (1L << z);
    }

    private static double lonFromX(double x, int z) {
        return x / (TILE * (double) (1L << z)) * 360.0 - 180.0;
    }

    private static double latFromY(double y, int z) {
        double n = Math.PI - 2 * Math.PI * y / (TILE * (double) (1L << z));
        return Math.toDegrees(Math.atan(Math.sinh(n)));
    }

    private Point2D.Double toScreen(double lat, double lon) {
        double cx = worldX(centerLon, zoom), cy = worldY(centerLat, zoom);
        return new Point2D.Double(worldX(lon, zoom) - cx + getWidth() / 2.0,
                                  worldY(lat, zoom) - cy + getHeight() / 2.0);
    }

    private Location hitTest(Point p) {
        Location best = null;
        double bestD = 14;
        for (Location l : locations) {
            Point2D.Double s = toScreen(l.latitude(), l.longitude());
            double d = s.distance(p);
            if (d < bestD) {
                bestD = d;
                best = l;
            }
        }
        return best;
    }

    // ---------- tile ----------

    private BufferedImage getTile(int z, int x, int y) {
        String key = z + "/" + x + "/" + y;
        BufferedImage img = cache.get(key);
        if (img != null) return img;
        Long failed = failedAt.get(key);
        if (failed != null && System.currentTimeMillis() - failed < 15_000) return null;
        if (loading.add(key)) {
            pool.submit(() -> {
                try {
                    HttpURLConnection c = (HttpURLConnection) URI.create(
                            "https://tile.openstreetmap.org/" + key + ".png").toURL().openConnection();
                    c.setRequestProperty("User-Agent", USER_AGENT);
                    c.setConnectTimeout(5000);
                    c.setReadTimeout(8000);
                    try (InputStream in = c.getInputStream()) {
                        BufferedImage loaded = ImageIO.read(in);
                        if (loaded != null) {
                            cache.put(key, loaded);
                            failedAt.remove(key);
                            repaint();
                        }
                    }
                } catch (Exception ex) {
                    failedAt.put(key, System.currentTimeMillis());
                } finally {
                    loading.remove(key);
                }
            });
        }
        return null;
    }

    // ---------- painting ----------

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawTiles(g);
        drawEdges(g);
        drawRoutes(g);
        drawNodes(g);
        drawLegend(g);
        drawAttribution(g);
        g.dispose();
    }

    private void drawTiles(Graphics2D g) {
        double left = worldX(centerLon, zoom) - getWidth() / 2.0;
        double top = worldY(centerLat, zoom) - getHeight() / 2.0;
        int n = 1 << zoom;
        int tx0 = (int) Math.floor(left / TILE), tx1 = (int) Math.floor((left + getWidth()) / TILE);
        int ty0 = (int) Math.floor(top / TILE), ty1 = (int) Math.floor((top + getHeight()) / TILE);
        for (int ty = ty0; ty <= ty1; ty++) {
            if (ty < 0 || ty >= n) continue;
            for (int tx = tx0; tx <= tx1; tx++) {
                int wrapped = ((tx % n) + n) % n;
                int px = (int) Math.round(tx * TILE - left), py = (int) Math.round(ty * TILE - top);
                BufferedImage img = getTile(zoom, wrapped, ty);
                if (img != null) {
                    g.drawImage(img, px, py, null);
                } else {
                    g.setColor(new Color(0, 0, 0, 18));
                    g.drawRect(px, py, TILE, TILE);
                }
            }
        }
    }

    private void drawEdges(Graphics2D g) {
        g.setStroke(new BasicStroke(1.4f));
        g.setColor(new Color(90, 90, 90, 120));
        for (Edge e : edges) {
            Location a = locById.get(e.from()), b = locById.get(e.to());
            if (a == null || b == null) continue;
            Point2D.Double pa = toScreen(a.latitude(), a.longitude()), pb = toScreen(b.latitude(), b.longitude());
            g.drawLine((int) pa.x, (int) pa.y, (int) pb.x, (int) pb.y);
        }
    }

    private void drawRoutes(Graphics2D g) {
        for (RouteLine r : routes) {
            if (r.points().size() < 2) continue;
            g.setStroke(new BasicStroke(r.width(), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(r.color());
            List<Point2D.Double> pts = new ArrayList<>();
            for (Location l : r.points()) pts.add(toScreen(l.latitude(), l.longitude()));
            Point2D.Double[] shifted = offsetPolyline(pts, r.offsetPx());
            for (int i = 1; i < shifted.length; i++) {
                g.drawLine((int) Math.round(shifted[i - 1].x), (int) Math.round(shifted[i - 1].y),
                           (int) Math.round(shifted[i].x), (int) Math.round(shifted[i].y));
            }
        }
    }

    /** Geser polyline tegak lurus arah garis (normal di simpul = rata-rata normal ruas yang bertemu). */
    private static Point2D.Double[] offsetPolyline(List<Point2D.Double> p, double off) {
        Point2D.Double[] out = new Point2D.Double[p.size()];
        for (int i = 0; i < p.size(); i++) {
            double nx = 0, ny = 0;
            if (i > 0) {
                double dx = p.get(i).x - p.get(i - 1).x, dy = p.get(i).y - p.get(i - 1).y;
                double len = Math.hypot(dx, dy);
                if (len > 0) { nx += -dy / len; ny += dx / len; }
            }
            if (i < p.size() - 1) {
                double dx = p.get(i + 1).x - p.get(i).x, dy = p.get(i + 1).y - p.get(i).y;
                double len = Math.hypot(dx, dy);
                if (len > 0) { nx += -dy / len; ny += dx / len; }
            }
            double len = Math.hypot(nx, ny);
            if (len > 0) { nx /= len; ny /= len; }
            out[i] = new Point2D.Double(p.get(i).x + nx * off, p.get(i).y + ny * off);
        }
        return out;
    }

    private void drawNodes(Graphics2D g) {
        Font base = getFont().deriveFont(Font.PLAIN, 11f);
        g.setFont(base);
        for (Location l : locations) {
            Point2D.Double p = toScreen(l.latitude(), l.longitude());
            if (p.x < -50 || p.y < -50 || p.x > getWidth() + 50 || p.y > getHeight() + 50) continue;
            g.setColor(Color.WHITE);
            g.fillOval((int) p.x - 6, (int) p.y - 6, 12, 12);
            g.setColor(new Color(70, 70, 70));
            g.setStroke(new BasicStroke(1.5f));
            g.drawOval((int) p.x - 6, (int) p.y - 6, 12, 12);
            if (zoom >= 9) drawHaloText(g, l.nama(), (int) p.x + 9, (int) p.y - 8);
        }
        drawMarker(g, origin, new Color(22, 163, 74), "A");
        drawMarker(g, destination, new Color(220, 38, 38), "B");
    }

    private void drawMarker(Graphics2D g, Location l, Color color, String text) {
        if (l == null) return;
        Point2D.Double p = toScreen(l.latitude(), l.longitude());
        int x = (int) p.x, y = (int) p.y;
        g.setColor(color);
        g.fillOval(x - 11, y - 11, 22, 22);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2f));
        g.drawOval(x - 11, y - 11, 22, 22);
        g.setFont(getFont().deriveFont(Font.BOLD, 12f));
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x - fm.stringWidth(text) / 2, y + (fm.getAscent() - fm.getDescent()) / 2);
    }

    private void drawHaloText(Graphics2D g, String s, int x, int y) {
        g.setColor(new Color(255, 255, 255, 230));
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) g.drawString(s, x + dx, y + dy);
        }
        g.setColor(new Color(30, 30, 30));
        g.drawString(s, x, y);
    }

    private void drawLegend(Graphics2D g) {
        int rows = 0;
        for (RouteLine r : routes) if (r.label() != null) rows++;
        if (rows == 0) return;
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        int w = 230, h = rows * 20 + 12, x = 10, y = 10;
        g.setColor(new Color(255, 255, 255, 225));
        g.fillRoundRect(x, y, w, h, 10, 10);
        g.setColor(new Color(0, 0, 0, 60));
        g.drawRoundRect(x, y, w, h, 10, 10);
        int row = 0;
        for (RouteLine r : routes) {
            if (r.label() == null) continue;
            int cy = y + 16 + row * 20;
            g.setColor(r.color());
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x + 10, cy, x + 36, cy);
            g.setColor(new Color(30, 30, 30));
            g.drawString(r.label(), x + 44, cy + 4);
            row++;
        }
    }

    private void drawAttribution(Graphics2D g) {
        String s = "\u00A9 OpenStreetMap contributors";
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(s) + 8;
        g.setColor(new Color(255, 255, 255, 200));
        g.fillRect(getWidth() - w, getHeight() - 16, w, 16);
        g.setColor(new Color(40, 40, 40));
        g.drawString(s, getWidth() - w + 4, getHeight() - 4);
    }
}
