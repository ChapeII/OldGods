/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package greekmythology;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GreekMythologyDemo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AuthManager auth = new AuthManager();
        User currentUser = null;

        // Phase 1: JSON Authentication Gate
        while (currentUser == null) {
            System.out.println("\n=== OLYMPUS GATEKEEPER (JSON AUTH) ===");
            boolean initialSetupRequired = auth.isInitialOracleSetupRequired();
            if (initialSetupRequired) {
                System.out.println("1. Set Up First Oracle Account");
            } else {
                System.out.println("1. Login");
                System.out.println("2. Register New Mortal Account");
            }
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            String authChoice = scanner.nextLine();

            if (initialSetupRequired && authChoice.equals("1")) {
                System.out.print("First Oracle username: ");
                String username = scanner.nextLine();
                System.out.print("First Oracle password: ");
                String password = scanner.nextLine();

                if (auth.setupInitialOracle(username, password)) {
                    System.out.println("Initial Oracle account created. Please log in.");
                } else {
                    System.out.println("Account details are invalid.");
                }
            } else if (!initialSetupRequired && authChoice.equals("1")) {
                System.out.print("Username: ");
                String user = scanner.nextLine();
                System.out.print("Password: ");
                String pass = scanner.nextLine();

                currentUser = auth.login(user, pass);
                if (currentUser != null) {
                    System.out.println("Welcome, " + currentUser.getUsername() + " [" + currentUser.getRole() + "]!");
                } else {
                    System.out.println("Invalid credentials. Try again.");
                }
            } else if (!initialSetupRequired && authChoice.equals("2")) {
                System.out.print("New Username: ");
                String newUser = scanner.nextLine();
                System.out.print("New Password: ");
                String newPass = scanner.nextLine();

                if (auth.registerMortal(newUser, newPass)) {
                    System.out.println("Registered successfully as Mortal! Saved to users.json.");
                } else {
                    System.out.println("Username already exists or account details are invalid.");
                }
            } else if (authChoice.equals("0")) {
                System.out.println("Goodbye!");
                scanner.close();
                return;
            } else {
                System.out.println("Invalid choice.");
            }
        }

        // Phase 2: Pre-load Greek Pantheon Family Tree (Initialization | Helper Method)
        List<MythologicalBeing> pantheon = new ArrayList<>();
        Titan ouranos = new Titan("Ouranos", "The Sky", true);
        Titan kronos = new Titan("Kronos", "Time & Harvest", ouranos, true);
        Olympian zeus = new Olympian("Zeus", "Sky & Thunder", kronos, "Master Bolt");
        Olympian poseidon = new Olympian("Poseidon", "The Sea", kronos, "Trident");
        Olympian athena = new Olympian("Athena", "Wisdom & War", zeus, "Aegis Shield");
    

        pantheon.add(ouranos);
        pantheon.add(kronos);
        pantheon.add(zeus);
        pantheon.add(poseidon);
        pantheon.add(athena);
        

        // Phase 3: Main Application Loop
        boolean running = true;
        while (running) {
            System.out.println("\n=== GREEK MYTHOLOGY FAMILY TREE (" + currentUser.getUsername() + " - " + currentUser.getRole() + ") ===");
            System.out.println("1. View Full Family Tree");
            System.out.println("2. Add a New Demigod (Oracle Role Only)");
            System.out.println("3. Unleash All Powers");
            System.out.println("4. Olympian Smite Attack");
            System.out.println("5. Pray at a Shrine");
            System.out.println("6. View Total Pantheon Census");
            System.out.println("0. Logout & Exit");
            System.out.print("Choose an option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.println("\n--- Generational Family Tree ---");
                    ouranos.printFamilyTree("");
                    break;

                case 2:
                    if (!currentUser.getRole().equalsIgnoreCase("Oracle")) {
                        System.out.println("Access Denied: Only 'Oracle' accounts can add to the sacred family tree!");
                        break;
                    }
                    System.out.print("Enter Demigod's Name: ");
                    String name = scanner.nextLine();
                    System.out.print("Enter Domain/Power: ");
                    String domain = scanner.nextLine();
                    System.out.print("Enter Mortal Parent's Name: ");
                    String mortalParent = scanner.nextLine();

                    System.out.println("Select Godly Parent:");
                    List<Olympian> olympians = new ArrayList<>();
                    for (MythologicalBeing b : pantheon) {
                        if (b instanceof Olympian) {
                            olympians.add((Olympian) b);
                            System.out.println(olympians.size() + ". " + b.getName());
                        }
                    }
                    System.out.print("Parent number: ");
                    int parentIdx = Integer.parseInt(scanner.nextLine()) - 1;

                    if (parentIdx >= 0 && parentIdx < olympians.size()) {
                        Demigod newHero = new Demigod(name, domain, olympians.get(parentIdx), mortalParent);
                        pantheon.add(newHero);
                        System.out.println("Added " + name + " under " + olympians.get(parentIdx).getName() + "!");
                    } else {
                        System.out.println("Invalid parent selection.");
                    }
                    break;

                case 3:
                    // 8. POLYMORPHISM: Allows a single MythologicalBeing reference in the loop to dynamically invoke each subclass's specific overridden unleashPower() implementation at runtime.
                    System.out.println("\n--- Unleashing Divine Powers ---");
                    for (MythologicalBeing being : pantheon) {
                        being.unleashPower();
                    }
                    break;

                case 4:
                    System.out.print("Enter target to smite (e.g., Medusa): ");
                    String target = scanner.nextLine();
                    System.out.print("Enter power level (or 0 for standard strike): ");
                    int power = Integer.parseInt(scanner.nextLine());

                    if (power > 0) {
                        zeus.smite(target, power);
                    } else {
                        zeus.smite(target);
                    }
                    break;

                case 5:
                    System.out.print("What would you like to pray for? ");
                    String prayer = scanner.nextLine().trim();
                    if (prayer.isEmpty()) {
                        System.out.println("A prayer cannot be empty.");
                        break;
                    }
                    for (MythologicalBeing being : pantheon) {
                        if (being instanceof Worshipable) {
                            System.out.println(((Worshipable) being).grantBlessing(currentUser.getUsername(), prayer));
                        }
                    }
                    break;

                case 6:
                    System.out.println("Total Mythological Beings Created: " + MythologicalBeing.getTotalBeingsCount());
                    break;

                case 0:
                    running = false;
                    System.out.println("Exiting Olympus...");
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
        scanner.close();
    }
}

