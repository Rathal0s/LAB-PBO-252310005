package com.smartroute.service;

import com.smartroute.dao.UserDAO;
import com.smartroute.model.User;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.sql.SQLException;
import java.util.Base64;

/** Autentikasi: password disimpan sebagai hash PBKDF2-HMAC-SHA256 + salt acak (format "salt:hash"). */
public class AuthService {

    private static final int ITERATIONS = 120_000;
    private final UserDAO dao = new UserDAO();

    /** @return user jika username & password cocok, selain itu null. */
    public User login(String username, String password) throws SQLException {
        UserDAO.Row row = dao.findByUsername(username == null ? "" : username.trim());
        if (row == null || !verify(password, row.passwordHash())) return null;
        return row.user();
    }

    public void register(String nama, String username, String password) throws SQLException {
        if (nama == null || nama.isBlank() || username == null || username.isBlank()) {
            throw new IllegalArgumentException("Nama dan username wajib diisi.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password minimal 6 karakter.");
        }
        dao.insert(nama.trim(), username.trim(), hash(password));
    }

    /** Buat akun admin/admin123 jika belum ada satu pun user. */
    public void ensureDefaultUser() throws SQLException {
        if (dao.count() == 0) register("Administrator", "admin", "admin123");
    }

    static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt) + ":"
             + Base64.getEncoder().encodeToString(pbkdf2(password, salt));
    }

    static boolean verify(String password, String stored) {
        String[] parts = stored.split(":");
        if (parts.length != 2) return false;
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, pbkdf2(password, salt));
    }

    private static byte[] pbkdf2(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException(e);
        }
    }
}
