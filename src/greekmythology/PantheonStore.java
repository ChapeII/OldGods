package greekmythology;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PantheonStore {
    private static final String PRELOADED_ID_PREFIX = "builtin-";
    private final Path filePath;
    private List<DeletionRecord> deletionHistory = new ArrayList<>();
    private List<PrayerRecord> prayerLogs = new ArrayList<>();

    public PantheonStore() {
        this(AppDataPaths.dataFile("pantheon.json"));
    }

    public PantheonStore(Path filePath) {
        if (filePath == null) {
            throw new IllegalArgumentException("Pantheon file path cannot be null.");
        }
        this.filePath = filePath;
    }

    public List<MythologicalBeing> load() {
        if (!Files.exists(filePath)) {
            List<MythologicalBeing> defaults = createDefaultPantheon();
            save(defaults);
            return defaults;
        }

        try {
            Object parsed = new JsonParser(
                    new String(Files.readAllBytes(filePath), StandardCharsets.UTF_8)).parse();
            Map<?, ?> document = requireObject(parsed, "Pantheon document");
            List<?> beingData = requireArray(document.get("beings"), "beings");
            List<?> deletionData = requireArray(document.get("deletions"), "deletions");
            Object prayerValue = document.get("prayers");
            List<?> prayerData = prayerValue == null
                    ? new ArrayList<>() : requireArray(prayerValue, "prayers");

            List<MythologicalBeing> beings = loadBeings(beingData);
            List<DeletionRecord> loadedHistory = new ArrayList<>();
            for (Object value : deletionData) {
                loadedHistory.add(loadDeletionRecord(value));
            }
            List<PrayerRecord> loadedPrayerLogs = new ArrayList<>();
            for (Object value : prayerData) {
                loadedPrayerLogs.add(loadPrayerRecord(value));
            }
            deletionHistory = loadedHistory;
            prayerLogs = loadedPrayerLogs;
            return beings;
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Unable to load pantheon data from " + filePath, e);
        }
    }

    public List<DeletionRecord> getDeletionHistory() {
        return new ArrayList<>(deletionHistory);
    }

    public Map<String, List<DeletionRecord>> getDeletionHistoryByAccount() {
        Map<String, List<DeletionRecord>> historyByAccount = new LinkedHashMap<>();
        for (DeletionRecord record : deletionHistory) {
            historyByAccount
                    .computeIfAbsent(record.getDeletedBy(), account -> new ArrayList<>())
                    .add(record);
        }
        return historyByAccount;
    }

    public void clearDeletionHistory(List<MythologicalBeing> beings, User requester) {
        if (requester == null || !"Oracle".equalsIgnoreCase(requester.getRole())) {
            throw new SecurityException("Only an Oracle account can clear deletion history.");
        }
        if (beings == null) {
            throw new IllegalArgumentException("The pantheon is required to save deletion history.");
        }

        List<DeletionRecord> clearedHistory = new ArrayList<>();
        writeDocument(beings, clearedHistory, prayerLogs);
        deletionHistory = clearedHistory;
    }

    public void recordPrayer(List<MythologicalBeing> beings, User account,
            MythologicalBeing deity, String prayer, String response) {
        if (account == null || deity == null || !(deity instanceof Worshipable)
                || prayer == null || prayer.trim().isEmpty()
                || response == null || response.trim().isEmpty()) {
            throw new IllegalArgumentException("Account, deity, prayer, and response are required.");
        }
        boolean oraclePrayer = "Oracle".equalsIgnoreCase(account.getRole());
        if (!oraclePrayer && !"Mortal".equalsIgnoreCase(account.getRole())) {
            throw new IllegalArgumentException("Only Mortal and Oracle accounts can pray.");
        }

        List<PrayerRecord> updatedPrayerLogs = new ArrayList<>(prayerLogs);
        String submittedAt = Instant.now().toString();
        updatedPrayerLogs.add(new PrayerRecord(
                UUID.randomUUID().toString(),
                account.getUsername(),
                account.getRole(),
                deity.getName(),
                prayer.trim(),
                response.trim(),
                submittedAt,
                oraclePrayer,
                oraclePrayer ? account.getUsername() : null,
                oraclePrayer ? submittedAt : null,
                false,
                null,
                null));
        writeDocument(beings, deletionHistory, updatedPrayerLogs);
        prayerLogs = updatedPrayerLogs;
    }

    public void acceptPrayer(List<MythologicalBeing> beings, User oracle, String prayerId) {
        decidePrayer(beings, oracle, prayerId, true);
    }

    public void declinePrayer(List<MythologicalBeing> beings, User oracle, String prayerId) {
        decidePrayer(beings, oracle, prayerId, false);
    }

    private void decidePrayer(List<MythologicalBeing> beings, User oracle, String prayerId, boolean accepted) {
        if (oracle == null || !"Oracle".equalsIgnoreCase(oracle.getRole())) {
            throw new SecurityException("Only an Oracle account can answer prayers.");
        }
        if (prayerId == null || prayerId.trim().isEmpty()) {
            throw new IllegalArgumentException("A prayer ID is required.");
        }

        List<PrayerRecord> updatedPrayerLogs = new ArrayList<>(prayerLogs);
        boolean found = false;
        for (int i = 0; i < updatedPrayerLogs.size(); i++) {
            PrayerRecord record = updatedPrayerLogs.get(i);
            if (prayerId.equals(record.getId())) {
                if (!"Mortal".equalsIgnoreCase(record.getAccountRole())) {
                    throw new IllegalArgumentException("Only Mortal prayers can be answered by an Oracle.");
                }
                if (!record.isPending()) {
                    throw new IllegalStateException("This prayer has already been handled.");
                }
                String decidedAt = Instant.now().toString();
                updatedPrayerLogs.set(i, accepted
                        ? record.answeredBy(oracle.getUsername(), decidedAt)
                        : record.declinedBy(oracle.getUsername(), decidedAt));
                found = true;
                break;
            }
        }
        if (!found) {
            throw new IllegalArgumentException("The selected prayer could not be found.");
        }

        writeDocument(beings, deletionHistory, updatedPrayerLogs);
        prayerLogs = updatedPrayerLogs;
    }

    public List<PrayerRecord> getVisiblePrayerLogs(User viewer) {
        if (viewer == null) {
            throw new IllegalArgumentException("A viewer account is required.");
        }

        List<PrayerRecord> visibleLogs = new ArrayList<>();
        boolean isOracle = "Oracle".equalsIgnoreCase(viewer.getRole());
        boolean isMortal = "Mortal".equalsIgnoreCase(viewer.getRole());
        for (PrayerRecord record : prayerLogs) {
            if (isOracle && "Mortal".equalsIgnoreCase(record.getAccountRole())) {
                visibleLogs.add(record.withoutResponse());
            } else if (isOracle
                    && "Oracle".equalsIgnoreCase(record.getAccountRole())
                    && viewer.getUsername().equals(record.getUsername())) {
                visibleLogs.add(record.withoutResponse());
            } else if (isMortal
                    && "Mortal".equalsIgnoreCase(record.getAccountRole())
                    && viewer.getUsername().equals(record.getUsername())) {
                visibleLogs.add(record);
            }
        }
        return visibleLogs;
    }

    public void refreshPrayerLogs() {
        try {
            Object parsed = new JsonParser(
                    new String(Files.readAllBytes(filePath), StandardCharsets.UTF_8)).parse();
            Map<?, ?> document = requireObject(parsed, "Pantheon document");
            Object prayerValue = document.get("prayers");
            List<?> prayerData = prayerValue == null
                    ? new ArrayList<>() : requireArray(prayerValue, "prayers");
            List<PrayerRecord> refreshedLogs = new ArrayList<>();
            for (Object value : prayerData) {
                refreshedLogs.add(loadPrayerRecord(value));
            }
            prayerLogs = refreshedLogs;
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Unable to refresh prayer logs from " + filePath, e);
        }
    }

    public boolean isPreloaded(MythologicalBeing being) {
        return being != null && being.getId().startsWith(PRELOADED_ID_PREFIX);
    }

    public void save(List<MythologicalBeing> beings) {
        writeDocument(beings, deletionHistory, prayerLogs);
    }

    public void recordDeletion(List<MythologicalBeing> beings, MythologicalBeing deleted, String deletedBy) {
        if (deleted == null || deletedBy == null || deletedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("A deleted being and deleting account are required.");
        }

        List<MythologicalBeing> remaining = new ArrayList<>();
        boolean found = false;
        for (MythologicalBeing being : beings) {
            if (being.getId().equals(deleted.getId())) {
                found = true;
            } else {
                remaining.add(being);
            }
        }
        if (!found) {
            throw new IllegalArgumentException("The being is not part of this pantheon.");
        }

        List<DeletionRecord> updatedHistory = new ArrayList<>(deletionHistory);
        updatedHistory.add(new DeletionRecord(
                deleted.getName(),
                deleted.getClass().getSimpleName(),
                deletedBy.trim(),
                describeRelationships(deleted),
                Instant.now().toString()));
        writeDocument(remaining, updatedHistory, prayerLogs);
        deletionHistory = updatedHistory;
    }

    private List<MythologicalBeing> loadBeings(List<?> beingData) {
        List<MythologicalBeing> beings = new ArrayList<>();
        Map<String, MythologicalBeing> beingsById = new LinkedHashMap<>();
        List<Map<?, ?>> records = new ArrayList<>();

        for (Object value : beingData) {
            Map<?, ?> record = requireObject(value, "Being record");
            String id = stringField(record, "id");
            String name = stringField(record, "name");
            String domain = stringField(record, "domain");
            String type = stringField(record, "type");
            MythologicalBeing being;
            switch (type) {
                case "Titan":
                    being = new Titan(id, name, domain, null, booleanField(record, "imprisoned"));
                    break;
                case "Olympian":
                    being = new Olympian(id, name, domain, null, stringField(record, "sacredSymbol"));
                    break;
                case "Demigod":
                    being = new Demigod(id, name, domain, null, stringField(record, "mortalParentName"));
                    break;
                default:
                    throw new IllegalArgumentException("Unknown being type: " + type);
            }
            if (beingsById.put(id, being) != null) {
                throw new IllegalArgumentException("Duplicate pantheon ID: " + id);
            }
            beings.add(being);
            records.add(record);
        }

        for (int i = 0; i < records.size(); i++) {
            String parentId = nullableStringField(records.get(i), "parentId");
            if (parentId == null) {
                continue;
            }
            MythologicalBeing being = beings.get(i);
            MythologicalBeing parent = beingsById.get(parentId);
            if (parent == null) {
                throw new IllegalArgumentException("Missing parent ID: " + parentId);
            }
            if (being instanceof Demigod && !(parent instanceof Olympian)) {
                throw new IllegalArgumentException("A Demigod must have an Olympian parent.");
            }
            being.setParent(parent);
        }
        return beings;
    }

    private DeletionRecord loadDeletionRecord(Object value) {
        Map<?, ?> record = requireObject(value, "Deletion record");
        return new DeletionRecord(
                stringField(record, "name"),
                stringField(record, "type"),
                stringField(record, "deletedBy"),
                stringField(record, "relationship"),
                stringField(record, "deletedAt"));
    }

    private PrayerRecord loadPrayerRecord(Object value) {
        Map<?, ?> record = requireObject(value, "Prayer record");
        String id = nullableStringField(record, "id");
        Object answeredValue = record.get("answered");
        if (answeredValue != null && !(answeredValue instanceof Boolean)) {
            throw new IllegalArgumentException("answered must be a boolean.");
        }
        boolean answered = Boolean.TRUE.equals(answeredValue);
        String answeredBy = nullableStringField(record, "answeredBy");
        String answeredAt = nullableStringField(record, "answeredAt");
        Object declinedValue = record.get("declined");
        if (declinedValue != null && !(declinedValue instanceof Boolean)) {
            throw new IllegalArgumentException("declined must be a boolean.");
        }
        boolean declined = Boolean.TRUE.equals(declinedValue);
        String declinedBy = nullableStringField(record, "declinedBy");
        String declinedAt = nullableStringField(record, "declinedAt");
        if (answered && declined) {
            throw new IllegalArgumentException("A prayer cannot be both answered and declined.");
        }
        if (answered && (answeredBy == null || answeredAt == null)) {
            throw new IllegalArgumentException("Answered prayers must identify the Oracle and answer time.");
        }
        if (declined && (declinedBy == null || declinedAt == null)) {
            throw new IllegalArgumentException("Declined prayers must identify the Oracle and decline time.");
        }
        return new PrayerRecord(
                id == null ? UUID.randomUUID().toString() : id,
                stringField(record, "username"),
                stringField(record, "accountRole"),
                stringField(record, "deity"),
                stringField(record, "prayer"),
                stringField(record, "response"),
                stringField(record, "createdAt"),
                answered,
                answeredBy,
                answeredAt,
                declined,
                declinedBy,
                declinedAt);
    }

    private void writeDocument(List<MythologicalBeing> beings,
            List<DeletionRecord> history, List<PrayerRecord> prayers) {
        StringBuilder json = new StringBuilder("{\n  \"beings\": [");
        if (!beings.isEmpty()) {
            json.append('\n');
        }
        for (int i = 0; i < beings.size(); i++) {
            appendBeing(json, beings.get(i));
            if (i + 1 < beings.size()) {
                json.append(',');
            }
            json.append('\n');
        }
        json.append("  ],\n  \"deletions\": [");
        if (!history.isEmpty()) {
            json.append('\n');
        }
        for (int i = 0; i < history.size(); i++) {
            appendDeletion(json, history.get(i));
            if (i + 1 < history.size()) {
                json.append(',');
            }
            json.append('\n');
        }
        json.append("  ],\n  \"prayers\": [");
        if (!prayers.isEmpty()) {
            json.append('\n');
        }
        for (int i = 0; i < prayers.size(); i++) {
            appendPrayer(json, prayers.get(i));
            if (i + 1 < prayers.size()) {
                json.append(',');
            }
            json.append('\n');
        }
        json.append("  ]\n}\n");

        try {
            Path parent = filePath.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(filePath, json.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalStateException("Unable to save pantheon data to " + filePath, e);
        }
    }

    private static void appendBeing(StringBuilder json, MythologicalBeing being) {
        json.append("    {");
        appendField(json, "id", being.getId());
        appendField(json, "type", being.getClass().getSimpleName());
        appendField(json, "name", being.getName());
        appendField(json, "domain", being.getDomain());
        appendNullableField(json, "parentId", being.getParent() == null ? null : being.getParent().getId());
        if (being instanceof Titan) {
            appendBooleanField(json, "imprisoned", ((Titan) being).isImprisonedInTartarus());
        } else if (being instanceof Olympian) {
            appendField(json, "sacredSymbol", ((Olympian) being).getSacredSymbol());
        } else if (being instanceof Demigod) {
            appendField(json, "mortalParentName", ((Demigod) being).getMortalParentName());
        }
        removeTrailingComma(json);
        json.append('}');
    }

    private static void appendDeletion(StringBuilder json, DeletionRecord record) {
        json.append("    {");
        appendField(json, "name", record.name);
        appendField(json, "type", record.type);
        appendField(json, "deletedBy", record.deletedBy);
        appendField(json, "relationship", record.relationship);
        appendField(json, "deletedAt", record.deletedAt);
        removeTrailingComma(json);
        json.append('}');
    }

    private static void appendPrayer(StringBuilder json, PrayerRecord record) {
        json.append("    {");
        appendField(json, "username", record.username);
        appendField(json, "accountRole", record.accountRole);
        appendField(json, "deity", record.deity);
        appendField(json, "prayer", record.prayer);
        appendField(json, "response", record.response);
        appendField(json, "createdAt", record.createdAt);
        appendBooleanField(json, "answered", record.answered);
        appendNullableField(json, "answeredBy", record.answeredBy);
        appendNullableField(json, "answeredAt", record.answeredAt);
        appendBooleanField(json, "declined", record.declined);
        appendNullableField(json, "declinedBy", record.declinedBy);
        appendNullableField(json, "declinedAt", record.declinedAt);
        removeTrailingComma(json);
        json.append('}');
    }

    private static void appendField(StringBuilder json, String name, String value) {
        json.append('"').append(escape(name)).append("\":\"")
                .append(escape(value)).append("\",");
    }

    private static void appendNullableField(StringBuilder json, String name, String value) {
        json.append('"').append(escape(name)).append("\":");
        if (value == null) {
            json.append("null,");
        } else {
            json.append('"').append(escape(value)).append("\",");
        }
    }

    private static void appendBooleanField(StringBuilder json, String name, boolean value) {
        json.append('"').append(escape(name)).append("\":").append(value).append(',');
    }

    private static void removeTrailingComma(StringBuilder json) {
        json.setLength(json.length() - 1);
    }

    private static String escape(String value) {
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

    private static String describeRelationships(MythologicalBeing being) {
        List<String> relationships = new ArrayList<>();
        if (being.getParent() != null) {
            relationships.add("child of " + being.getParent().getName()
                    + " (" + being.getParent().getClass().getSimpleName() + ")");
        }
        for (MythologicalBeing child : being.getChildren()) {
            relationships.add("parent of " + child.getName()
                    + " (" + child.getClass().getSimpleName() + ")");
        }
        return relationships.isEmpty() ? "no parent or children" : String.join("; ", relationships);
    }

    private static List<MythologicalBeing> createDefaultPantheon() {
        List<MythologicalBeing> defaults = new ArrayList<>();
        Titan ouranos = new Titan("builtin-ouranos", "Ouranos", "The Sky", null, true);
        Titan kronos = new Titan("builtin-kronos", "Kronos", "Time & Harvest", ouranos, true);
        Olympian zeus = new Olympian("builtin-zeus", "Zeus", "Sky & Thunder", kronos, "Master Bolt");
        Olympian poseidon = new Olympian("builtin-poseidon", "Poseidon", "The Sea", kronos, "Trident");
        Olympian athena = new Olympian("builtin-athena", "Athena", "Wisdom & War", zeus, "Aegis Shield");
        Demigod heracles = new Demigod("builtin-heracles", "Heracles", "Divine Strength", zeus, "Alcmene");
        defaults.add(ouranos);
        defaults.add(kronos);
        defaults.add(zeus);
        defaults.add(poseidon);
        defaults.add(athena);
        defaults.add(heracles);
        return defaults;
    }

    private static Map<?, ?> requireObject(Object value, String fieldName) {
        if (!(value instanceof Map)) {
            throw new IllegalArgumentException(fieldName + " must be a JSON object.");
        }
        return (Map<?, ?>) value;
    }

    private static List<?> requireArray(Object value, String fieldName) {
        if (!(value instanceof List)) {
            throw new IllegalArgumentException(fieldName + " must be a JSON array.");
        }
        return (List<?>) value;
    }

    private static String stringField(Map<?, ?> object, String fieldName) {
        Object value = object.get(fieldName);
        if (!(value instanceof String)) {
            throw new IllegalArgumentException(fieldName + " must be a string.");
        }
        return (String) value;
    }

    private static String nullableStringField(Map<?, ?> object, String fieldName) {
        Object value = object.get(fieldName);
        if (value == null) {
            return null;
        }
        if (!(value instanceof String)) {
            throw new IllegalArgumentException(fieldName + " must be a string or null.");
        }
        return (String) value;
    }

    private static boolean booleanField(Map<?, ?> object, String fieldName) {
        Object value = object.get(fieldName);
        if (!(value instanceof Boolean)) {
            throw new IllegalArgumentException(fieldName + " must be a boolean.");
        }
        return (Boolean) value;
    }

    public static final class DeletionRecord {
        private final String name;
        private final String type;
        private final String deletedBy;
        private final String relationship;
        private final String deletedAt;

        private DeletionRecord(String name, String type, String deletedBy, String relationship, String deletedAt) {
            this.name = name;
            this.type = type;
            this.deletedBy = deletedBy;
            this.relationship = relationship;
            this.deletedAt = deletedAt;
        }

        public String getDeletedBy() {
            return deletedBy;
        }

        public String getSummary() {
            return name + " (" + type + ") - relation: " + relationship + " - " + deletedAt;
        }

        @Override
        public String toString() {
            return getSummary() + " - deleted by " + deletedBy;
        }
    }
//HELPER - TO ENSURE LINK,ARRAYS,HASHMAP ARE RELEVANT BY IN WHICH AN ORACLE CAN ONLY GRANT PRAYERS TO A MORTAL AND HAVE AN IO |INPUT OUTPUT CALLED STRINGS
    public static final class PrayerRecord {
        private final String id;
        private final String username;
        private final String accountRole;
        private final String deity;
        private final String prayer;
        private final String response;
        private final String createdAt;
        private final boolean answered;
        private final String answeredBy;
        private final String answeredAt;
        private final boolean declined;
        private final String declinedBy;
        private final String declinedAt;

        private PrayerRecord(String id, String username, String accountRole, String deity,
                String prayer, String response, String createdAt,
                boolean answered, String answeredBy, String answeredAt,
                boolean declined, String declinedBy, String declinedAt) {
            this.id = id;
            this.username = username;
            this.accountRole = accountRole;
            this.deity = deity;
            this.prayer = prayer;
            this.response = response;
            this.createdAt = createdAt;
            this.answered = answered;
            this.answeredBy = answeredBy;
            this.answeredAt = answeredAt;
            this.declined = declined;
            this.declinedBy = declinedBy;
            this.declinedAt = declinedAt;
        }

        private PrayerRecord answeredBy(String oracle, String answeredAt) {
            return new PrayerRecord(
                    id, username, accountRole, deity, prayer, response, createdAt,
                    true, oracle, answeredAt, false, null, null);
        }

        private PrayerRecord declinedBy(String oracle, String declinedAt) {
            return new PrayerRecord(
                    id, username, accountRole, deity, prayer, response, createdAt,
                    false, null, null, true, oracle, declinedAt);
        }

        private PrayerRecord withoutResponse() {
            return new PrayerRecord(
                    id, username, accountRole, deity, prayer, "", createdAt,
                    answered, answeredBy, answeredAt, declined, declinedBy, declinedAt);
        }

        public String getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getAccountRole() {
            return accountRole;
        }

        public String getDeity() {
            return deity;
        }

        public String getPrayer() {
            return prayer;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        public boolean isAnswered() {
            return answered;
        }

        public boolean isDeclined() {
            return declined;
        }

        public boolean isPending() {
            return !answered && !declined;
        }

        public String getStatus() {
            if (answered) {
                return "Answered by " + answeredBy + " at " + answeredAt;
            }
            if (declined) {
                return "Prayer was Declined by " + declinedBy + " at " + declinedAt;
            }
            return "Pending Oracle review";
        }

        public String getResponse() {
            return answered ? response : "";
        }

        public String getSummary() {
            StringBuilder summary = new StringBuilder(deity)
                    .append(" - submitted at ").append(createdAt)
                    .append("\nPrayer: ").append(prayer)
                    .append("\nStatus: ").append(getStatus());
            if (answered && !response.isEmpty()) {
                summary.append("\nResponse: ").append(response);
            }
            return summary.toString();
        }

        @Override
        public String toString() {
            return username + " - " + deity + ": " + prayer;
        }
    }

    private static final class JsonParser {
        private final String json;
        private int index;

        private JsonParser(String json) {
            this.json = json;
        }

        private Object parse() {
            Object value = parseValue();
            skipWhitespace();
            if (index != json.length()) {
                throw error("Unexpected trailing JSON content.");
            }
            return value;
        }

        private Object parseValue() {
            skipWhitespace();
            if (index >= json.length()) {
                throw error("Unexpected end of JSON.");
            }
            char character = json.charAt(index);
            if (character == '{') {
                return parseObject();
            }
            if (character == '[') {
                return parseArray();
            }
            if (character == '"') {
                return parseString();
            }
            if (character == 't') {
                consumeLiteral("true");
                return Boolean.TRUE;
            }
            if (character == 'f') {
                consumeLiteral("false");
                return Boolean.FALSE;
            }
            if (character == 'n') {
                consumeLiteral("null");
                return null;
            }
            throw error("Unsupported JSON value.");
        }

        private Map<String, Object> parseObject() {
            Map<String, Object> object = new LinkedHashMap<>();
            index++;
            skipWhitespace();
            if (consume('}')) {
                return object;
            }
            do {
                skipWhitespace();
                if (index >= json.length() || json.charAt(index) != '"') {
                    throw error("Expected an object key.");
                }
                String key = parseString();
                skipWhitespace();
                expect(':');
                object.put(key, parseValue());
                skipWhitespace();
                if (consume('}')) {
                    return object;
                }
                expect(',');
            } while (true);
        }

        private List<Object> parseArray() {
            List<Object> array = new ArrayList<>();
            index++;
            skipWhitespace();
            if (consume(']')) {
                return array;
            }
            do {
                array.add(parseValue());
                skipWhitespace();
                if (consume(']')) {
                    return array;
                }
                expect(',');
            } while (true);
        }

        private String parseString() {
            expect('"');
            StringBuilder value = new StringBuilder();
            while (index < json.length()) {
                char character = json.charAt(index++);
                if (character == '"') {
                    return value.toString();
                }
                if (character != '\\') {
                    value.append(character);
                    continue;
                }
                if (index >= json.length()) {
                    throw error("Incomplete JSON escape.");
                }
                char escaped = json.charAt(index++);
                switch (escaped) {
                    case '"':
                    case '\\':
                    case '/':
                        value.append(escaped);
                        break;
                    case 'b':
                        value.append('\b');
                        break;
                    case 'f':
                        value.append('\f');
                        break;
                    case 'n':
                        value.append('\n');
                        break;
                    case 'r':
                        value.append('\r');
                        break;
                    case 't':
                        value.append('\t');
                        break;
                    case 'u':
                        if (index + 4 > json.length()) {
                            throw error("Incomplete Unicode escape.");
                        }
                        try {
                            value.append((char) Integer.parseInt(json.substring(index, index + 4), 16));
                        } catch (NumberFormatException e) {
                            throw error("Invalid Unicode escape.");
                        }
                        index += 4;
                        break;
                    default:
                        throw error("Invalid JSON escape.");
                }
            }
            throw error("Unterminated JSON string.");
        }

        private void consumeLiteral(String literal) {
            if (!json.startsWith(literal, index)) {
                throw error("Invalid JSON literal.");
            }
            index += literal.length();
        }

        private void skipWhitespace() {
            while (index < json.length() && Character.isWhitespace(json.charAt(index))) {
                index++;
            }
        }

        private void expect(char expected) {
            skipWhitespace();
            if (!consume(expected)) {
                throw error("Expected '" + expected + "'.");
            }
        }

        private boolean consume(char expected) {
            if (index < json.length() && json.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message + " At character " + index + ".");
        }
    }
}
