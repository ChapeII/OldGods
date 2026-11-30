/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package greekmythology;

// Subclass 1

// 6. INHERITANCE: Enables Titan to reuse non-private fields and family-tree
// methods from MythologicalBeing via the 'extends' keyword while adding
// specialized traits.
public class Titan extends MythologicalBeing {

    // 3. ENCAPSULATION: Restricts direct access to the Titan-specific state,
    // requiring interaction through the object's public behavior.
    private boolean imprisonedInTartarus;

    // 5. CONSTRUCTORS: Initializes Titan objects while delegating common
    // initialization responsibilities to the MythologicalBeing superclass.
    public Titan(String name, String domain, boolean imprisonedInTartarus) {
        super(name, domain);
        this.imprisonedInTartarus = imprisonedInTartarus;
    }

    public Titan(String name, String domain,
                 MythologicalBeing parent,
                 boolean imprisonedInTartarus) {

        super(name, domain, parent);
        this.imprisonedInTartarus = imprisonedInTartarus;
    }

    Titan(String id, String name, String domain,
          MythologicalBeing parent, boolean imprisonedInTartarus) {
        super(id, name, domain, parent);
        this.imprisonedInTartarus = imprisonedInTartarus;
    }

    public boolean isImprisonedInTartarus() {
        return imprisonedInTartarus;
    }

    // 8. POLYMORPHISM (METHOD OVERRIDING): Supplies a Titan-specific
    // implementation of the abstract unleashPower() method declared in
    // MythologicalBeing.
    @Override
    public void unleashPower() {

        String status = imprisonedInTartarus
                ? "from the depths of Tartarus"
                : "freely";

        System.out.println(
                "[TITAN] "
                + getName()
                + " shakes the cosmos with primordial "
                + getDomain()
                + " energy "
                + status
                + "!"
        );
    }
}