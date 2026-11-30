package greekmythology;

import java.util.LinkedList;
import java.util.List;
import java.util.UUID;

// 2. ABSTRACT CLASSES: Serves as a non-instantiable base blueprint that shares
// family-tree logic across all figures while forcing subclasses to implement
// their own unleashPower() method.
public abstract class MythologicalBeing {

    private final String id;

    // 3. ENCAPSULATION: Protects sensitive object attributes as private fields,
    // restricting external modification to validated public getters and setters.
    private String name;
    private String domain;
    private MythologicalBeing parent;
    private List<MythologicalBeing> children;

    // 4. STATIC METHODS AND FIELDS: Belongs to the MythologicalBeing class itself
    // rather than any single instance, tracking and retrieving the total pantheon
    // count across all created objects.
    private static int totalBeingsCount = 0;

    // 5. CONSTRUCTORS: Initializes new objects upon creation using overloaded
    // signatures to handle both parentless primordial beings and linked
    // parent-child lineages.
    public MythologicalBeing(String name, String domain) {
        this(name, domain, null);
    }

    public MythologicalBeing(String name, String domain, MythologicalBeing parent) {
        this(UUID.randomUUID().toString(), name, domain, parent);
    }

    protected MythologicalBeing(String id, String name, String domain, MythologicalBeing parent) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Being ID cannot be empty.");
        }
        this.id = id;
        this.name = name;
        setDomain(domain);
        this.parent = parent;
        this.children = new LinkedList<>();

        if (parent != null) {
            parent.addChild(this);
        }

        totalBeingsCount++;
    }

    // ==============================
    // CRUD - READ
    // ==============================

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDomain() {
        return domain;
    }

    public MythologicalBeing getParent() {
        return parent;
    }

    public List<MythologicalBeing> getChildren() {
        return new LinkedList<>(children);
    }

    @Override
    public String toString() {
        return getName() + " (" + getClass().getSimpleName() + ")";
    }

    public static int getTotalBeingsCount() {
        return totalBeingsCount;
    }

    // ==============================
    // CRUD - UPDATE
    // ==============================

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }

    public void setDomain(String domain) {
        if (domain != null && !domain.trim().isEmpty()) {
            this.domain = domain;
        } else {
            this.domain = "Unknown Realm";
        }
    }

    public void setParent(MythologicalBeing newParent) {

        if (this.parent != null) {
            this.parent.children.remove(this);
        }

        this.parent = newParent;

        if (newParent != null) {
            newParent.children.add(this);
        }
    }

    // ==============================
    // CREATE SUPPORT METHODS
    // ==============================

    private void addChild(MythologicalBeing child) {
        children.add(child);
    }

    // ==============================
    // CRUD - DELETE
    // ==============================

    public boolean removeChild(MythologicalBeing child) {
        return children.remove(child);
    }

    public void delete() {

        if (parent != null) {
            parent.children.remove(this);
        }

        for (MythologicalBeing child : children) {
            child.parent = null;
        }

        children.clear();

        if (totalBeingsCount > 0) {
            totalBeingsCount--;
        }
    }

    // Prints the family tree directly to the console (for CLI mode)
    public void printFamilyTree(String indent) {

        System.out.println(
                indent + "+-- "
                + name
                + " ("
                + getClass().getSimpleName()
                + " of "
                + domain
                + ")");

        for (MythologicalBeing child : children) {
            child.printFamilyTree(indent + "    ");
        }
    }

    // Returns the formatted family tree as a String (for JFrame JTextArea display)
    public String getFamilyTreeText(String indent) {

        StringBuilder sb = new StringBuilder();

        sb.append(indent)
          .append("+-- ")
          .append(name)
          .append(" (")
          .append(getClass().getSimpleName())
          .append(" of ")
          .append(domain)
          .append(")\n");

        for (MythologicalBeing child : children) {
            sb.append(child.getFamilyTreeText(indent + "    "));
        }

        return sb.toString();
    }

    public abstract void unleashPower();
}