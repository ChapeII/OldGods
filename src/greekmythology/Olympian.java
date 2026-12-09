/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;
//subclass 2 Declarations where Olympian as parent class or superclass, Demigod as child class while Worshipable is the interface that Demigod implements 
public class Olympian extends MythologicalBeing implements Worshipable {
    private String sacredSymbol;

    public Olympian(String name, String domain, MythologicalBeing parent, String sacredSymbol) {
        super(name, domain, parent);
        this.sacredSymbol = sacredSymbol;
    }

    Olympian(String id, String name, String domain, MythologicalBeing parent, String sacredSymbol) {
        super(id, name, domain, parent);
        this.sacredSymbol = sacredSymbol;
    }

    @Override
    public String getSacredSymbol() {
        return sacredSymbol;
    }

    // 7. METHOD OVERLOADING: Provides compile-time polymorphism by defining two smite() methods with the same name that execute differently based on whether a powerLevel argument is passed.
    public void smite(String target) {
        System.out.println(getName() + " strikes " + target + " using the " + sacredSymbol + "!");
    }

    public void smite(String target, int powerLevel) {
        System.out.println(getName() + " unleashes a Level " + powerLevel + " divine wrath upon " + target + "!");
    }

    @Override
    public String grantBlessing(String worshipperName, String prayer) {
        return "* " + getName() + ", guardian of " + getDomain() + ", hears "
                + worshipperName + "'s prayer: \"" + prayer + "\". May the "
                + sacredSymbol + " guide you.";
    }

    @Override
    public void unleashPower() {
        System.out.println("[OLYMPIAN] " + getName() + " commands the power of " + getDomain() + " wielding the " + sacredSymbol + "!");
    }
}
