/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;

public class User {
    public static final String ROLE_ORACLE = "Oracle";
    public static final String ROLE_MORTAL = "Mortal";

    private String username;
    private String password;
    private final String role;

    public User(String username, String password, String role) {
        setUsername(username);
        setPassword(password);
        this.role = normalizeRole(role);
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }

    public void setUsername(String username) {
        this.username = requireValue(username, "Username");
    }

    public void setPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        this.password = password;
    }

    private static String requireValue(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private static String normalizeRole(String role) {
        String normalizedRole = requireValue(role, "Role");
        if (ROLE_ORACLE.equalsIgnoreCase(normalizedRole)) {
            return ROLE_ORACLE;
        }
        if (ROLE_MORTAL.equalsIgnoreCase(normalizedRole)) {
            return ROLE_MORTAL;
        }
        throw new IllegalArgumentException("Role must be Oracle or Mortal.");
    }
}
