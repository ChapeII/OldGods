/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;
//subclass 3 Declarations
public class Demigod extends MythologicalBeing implements Worshipable {
    private String mortalParentName;

    public Demigod(String name, String domain, Olympian godlyParent, String mortalParentName) {
        super(name, domain, godlyParent);
        setMortalParentName(mortalParentName);
    }

    Demigod(String id, String name, String domain, Olympian godlyParent, String mortalParentName) {
        super(id, name, domain, godlyParent);
        setMortalParentName(mortalParentName);
    }

    public String getMortalParentName() {
        return mortalParentName;
    }

    public void setMortalParentName(String mortalParentName) {
        if (mortalParentName == null || mortalParentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Mortal parent name cannot be empty.");
        }
        this.mortalParentName = mortalParentName.trim();
    }

    @Override
    public String getSacredSymbol() {
        return "Heroic Weapon";
    }

    @Override
    public String grantBlessing(String worshipperName, String prayer) {
        return "* " + getName() + ", child of " + mortalParentName + ", hears "
                + worshipperName + "'s prayer: \"" + prayer + "\". May courage and "
                + getDomain() + " strengthen you.";
    }

    @Override
    public void unleashPower() {
        System.out.println("[DEMIGOD] " + getName() + " channels half-blood strength of " + getDomain() + "!");
    }

    @Override
    public String toString() {
        return getName() + " (" + getDomain() + ")";
    }
}

