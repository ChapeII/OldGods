package greekmythology;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AuthManager {
    private static final Pattern FIELD_PATTERN = Pattern.compile(
            "\"(username|password|role)\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    private final Path filePath;
    private final Map<String, User> users = new LinkedHashMap<>();

    public AuthManager() {
        this(AppDataPaths.dataFile("users.json"));
    }

    public AuthManager(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("User data path cannot be null.");
        }
        this.filePath = filePath;
        loadFromJson();
    }

    public boolean isInitialOracleSetupRequired() {
        return countOracleAccounts() == 0;
    }

    public boolean setupInitialOracle(String username, String password) {
        if (!isInitialOracleSetupRequired()) {
            throw new SecurityException("Initial Oracle setup is only available when no Oracle account exists.");
        }
        return registerWithRole(username, password, User.ROLE_ORACLE);
    }

    public boolean registerMortal(String username, String password) {
        if (isInitialOracleSetupRequired()) {
            throw new IllegalStateException("Set up the first Oracle account before Mortal registration.");
        }
        return registerWithRole(username, password, User.ROLE_MORTAL);
    }

    public boolean registerOracle(String oracleUsername, String oraclePassword,
            String username, String password) {
        User oracle = requireAuthenticatedUser(oracleUsername, oraclePassword);
        if (!User.ROLE_ORACLE.equals(oracle.getRole())) {
            throw new SecurityException("Valid Oracle credentials are required to create an Oracle account.");
        }
        return registerWithRole(username, password, User.ROLE_ORACLE);
    }

    private boolean registerWithRole(String username, String password, String role) {
        String normalizedUsername = normalize(username);
        if (normalizedUsername == null || !isValid(password) || !isValid(role)
                || users.containsKey(normalizedUsername)) {
            return false;
        }

        users.put(normalizedUsername, new User(normalizedUsername, password, role));
        saveToJson();
        return true;
    }

    public User login(String username, String password) {
        User user = findUser(username);
        return user != null && user.getPassword().equals(password) ? user : null;
    }

    public User findUser(String username) {
        String normalizedUsername = normalize(username);
        User user = normalizedUsername == null ? null : users.get(normalizedUsername);
        return user == null ? null : copyUser(user);
    }

    public List<User> getUsers() {
        List<User> result = new ArrayList<>();
        for (User user : users.values()) {
            result.add(copyUser(user));
        }
        return result;
    }

    public boolean updateUser(String requesterUsername, String requesterPassword,
            String username, String newUsername, String newPassword) {
        User requester = requireAuthenticatedUser(requesterUsername, requesterPassword);
        String normalizedRequester = normalize(requesterUsername);
        String normalizedUsername = normalize(username);
        String normalizedNewUsername = normalize(newUsername);
        User existing = normalizedUsername == null ? null : users.get(normalizedUsername);
        if (!User.ROLE_ORACLE.equals(requester.getRole())
                && !normalizedRequester.equals(normalizedUsername)) {
            throw new SecurityException("You can only update your own account.");
        }
        if (existing == null || normalizedNewUsername == null || !isValid(newPassword)
                || (!normalizedUsername.equals(normalizedNewUsername)
                && users.containsKey(normalizedNewUsername))) {
            return false;
        }

        users.remove(normalizedUsername);
        existing.setUsername(normalizedNewUsername);
        existing.setPassword(newPassword);
        users.put(normalizedNewUsername, existing);
        saveToJson();
        return true;
    }

    public boolean deleteUser(String requesterUsername, String requesterPassword, String username) {
        User requester = requireAuthenticatedUser(requesterUsername, requesterPassword);
        String normalizedRequester = normalize(requesterUsername);
        String normalizedUsername = normalize(username);
        User target = normalizedUsername == null ? null : users.get(normalizedUsername);
        if (!User.ROLE_ORACLE.equals(requester.getRole())
                && !normalizedRequester.equals(normalizedUsername)) {
            throw new SecurityException("You can only delete your own account.");
        }
        if (target == null) {
            return false;
        }
        if (User.ROLE_ORACLE.equals(target.getRole()) && countOracleAccounts() == 1) {
            throw new IllegalStateException("The last Oracle account cannot be deleted.");
        }
        if (users.remove(normalizedUsername) == null) {
            return false;
        }
        saveToJson();
        return true;
    }

    private void saveToJson() {
        StringBuilder json = new StringBuilder("[\n");
        int count = 0;
        for (User user : users.values()) {
            json.append("  {\"username\": \"").append(escapeJson(user.getUsername()))
                    .append("\", \"password\": \"").append(escapeJson(user.getPassword()))
                    .append("\", \"role\": \"").append(escapeJson(user.getRole())).append("\"}");
            if (++count < users.size()) {
                json.append(',');
            }
            json.append('\n');
        }
        json.append(']');

        try {
            Files.write(filePath, json.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save user data to " + filePath, e);
        }
    }

    private void loadFromJson() {
        if (!Files.exists(filePath)) {
            return;
        }

        try {
            String content = new String(Files.readAllBytes(filePath), StandardCharsets.UTF_8);
            Matcher matcher = FIELD_PATTERN.matcher(content);
            String username = null;
            String password = null;
            String role = null;

            while (matcher.find()) {
                if (isEscaped(content, matcher.start())) {
                    continue;
                }
                String key = matcher.group(1);
                String value = unescapeJson(matcher.group(2));
                if ("username".equals(key)) {
                    if (username != null) {
                        addLoadedUser(username, password, role);
                        password = null;
                        role = null;
                    }
                    username = value;
                } else if ("password".equals(key)) {
                    password = value;
                } else if ("role".equals(key)) {
                    role = value;
                }
            }
            if (username != null) {
                addLoadedUser(username, password, role);
            }
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Unable to load user data from " + filePath, e);
        }
    }

    private void addLoadedUser(String username, String password, String role) {
        if (!isValid(username) || !isValid(password) || !isValid(role)) {
            throw new IllegalArgumentException("User data contains an incomplete account.");
        }
        users.put(username, new User(username, password, role));
    }

    private User requireAuthenticatedUser(String username, String password) {
        String normalizedUsername = normalize(username);
        User user = normalizedUsername == null ? null : users.get(normalizedUsername);
        if (user == null || password == null || !user.getPassword().equals(password)) {
            throw new SecurityException("Valid account credentials are required.");
        }
        return user;
    }

    private int countOracleAccounts() {
        int count = 0;
        for (User user : users.values()) {
            if (User.ROLE_ORACLE.equals(user.getRole())) {
                count++;
            }
        }
        return count;
    }

    private static User copyUser(User user) {
        return new User(user.getUsername(), user.getPassword(), user.getRole());
    }

    private static String normalize(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private static boolean isValid(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private static boolean isEscaped(String value, int index) {
        int backslashCount = 0;
        for (int i = index - 1; i >= 0 && value.charAt(i) == '\\'; i--) {
            backslashCount++;
        }
        return backslashCount % 2 != 0;
    }

    private static String escapeJson(String value) {
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (character < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
            }
        }
        return escaped.toString();
    }

    private static String unescapeJson(String value) {
        StringBuilder unescaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            if (character != '\\') {
                unescaped.append(character);
                continue;
            }
            if (++i >= value.length()) {
                throw new IllegalArgumentException("Invalid JSON escape sequence.");
            }
            char escaped = value.charAt(i);
            switch (escaped) {
                case '"':
                case '\\':
                case '/':
                    unescaped.append(escaped);
                    break;
                case 'b':
                    unescaped.append('\b');
                    break;
                case 'f':
                    unescaped.append('\f');
                    break;
                case 'n':
                    unescaped.append('\n');
                    break;
                case 'r':
                    unescaped.append('\r');
                    break;
                case 't':
                    unescaped.append('\t');
                    break;
                case 'u':
                    if (i + 4 >= value.length()) {
                        throw new IllegalArgumentException("Invalid JSON Unicode escape.");
                    }
                    unescaped.append((char) Integer.parseInt(value.substring(i + 1, i + 5), 16));
                    i += 4;
                    break;
                default:
                    throw new IllegalArgumentException("Invalid JSON escape sequence.");
            }
        }
        return unescaped.toString();
    }
}
