package Pembelajaran8;

import java.util.ArrayList;
import java.util.List;

/** Model user + penyimpanan sederhana (in-memory). */
public class User {
    public static final List<User> USERS = new ArrayList<>();

    static {
       
        USERS.add(new User("Asisten Dosen PBO", "asdos.pbo@ibik.ac.id", "0800000000",
                "Male", "Indonesia", "123456"));
    }

    private final String fullname, email, phone, gender, citizenship, password;

    public User(String fullname, String email, String phone, String gender,
                String citizenship, String password) {
        this.fullname = fullname;
        this.email = email;
        this.phone = phone;
        this.gender = gender;
        this.citizenship = citizenship;
        this.password = password;
    }

    public String getFullname() { return fullname; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getGender() { return gender; }
    public String getCitizenship() { return citizenship; }
    public String getPassword() { return password; }

    public static User find(String email, String password) {
        for (User u : USERS) {
            if (u.email.equalsIgnoreCase(email) && u.password.equals(password)) {
                return u;
            }
        }
        return null;
    }
}
