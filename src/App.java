import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class App {
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) throws Exception {

        System.out.println("Entrez le chemin vers le fichier: ");
        String filePath = scanner.next();

        ValidatedFile file = new ValidatedFile(filePath);

        if (!file.validate()) {
            System.out.println("Le fichier est invalide.");
            return;
        }

        System.out.println("Le fichier est valide !");

        Person[] persons = file.getPersons();
        Room[] rooms = file.getRooms();
        Graph g = file.getGraph();

        g.printGraph();

        assignRoom(persons);

        printAssignments(persons);

        int choice = 0;

        while (choice != 3) {
            System.out.print(
                    "Choisissez l'action à effectuer: \n1.Echanger les chambres de deux personnes;\n2.Afficher le nombre de personnes jalouses;\n3.Fin;\n");
            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    // échange les chambres de deux personnes
                    swapRooms(persons);
                    printAssignments(persons);
                    break;
                case 2:
                    // affiche le nombre de personne jalouse
                    int jealous = countJealous(persons, g);
                    System.out.println("Voici le nombre de personnes jalouses: " + jealous);
                    break;
                case 3:
                    // fin du programme
                    break;
                default:
                    System.out.print("Vous avez entré une valeur invalide. Choisissez entre les valeurs proposées.\n");

                    break;
            }
        }
    }

    public static void printPersons(Person[] persons) {
        System.out.print("Voici la liste des personnes: ");
        for (Person person : persons) {
            System.out.print(person.getName() + " ");
        }
        System.out.println();
    }

    public static void assignRoom(Person[] persons) {
        for (Person person : persons) {
            Room[] prefs = person.getPreferences();

            for (Room room : prefs) {
                if (room.isOccupied()) {
                    continue;
                }
                room.setOccupied(true);
                person.setRoom(room);

                break;
            }
        }
    }

    /* Échange les chambres de deux personnes. */
    public static void swapRooms(Person[] persons) {
        System.out.println("Entrez les noms des deux personnes (ex. A B):");

        Person p1 = verifyPersonExistence(persons);
        Person p2 = verifyPersonExistence(persons);

        if (p1.getName() == p2.getName() /*
                                          * je compare les noms des deux personnes pour être sûre qu'on ne remet pas la
                                          * mm personne deux fois
                                          */) {
            System.out.println("Il faut deux personnes différentes.");
        } else {

            Room temp = p1.getAssignedRoom();

            p1.setRoom(p2.getAssignedRoom());
            p2.setRoom(temp);
        }
    }

    public static int rank(Person person, Room room) {
        Room[] preferences = person.getPreferences();

        for (int i = 0; i < preferences.length; i++) {
            if (preferences[i] == room) {
                return i;
            }
        }

        return preferences.length;
    }

    /**
     * true si la personne i préfère la chambre d'au moins une personne qu'elle
     * n'aime pas.
     */
    public static boolean isJealous(int i, Person[] persons, Graph g) {
        if (persons[i].getAssignedRoom() == null) {
            return false;
        }

        int j = 0;

        while (j < persons.length) {
            if (i != j
                    && persons[j].getAssignedRoom() != null
                    && g.hasEdge(persons[i], persons[j])
                    && rank(persons[i], persons[j].getAssignedRoom()) < rank(persons[i],
                            persons[i].getAssignedRoom())) {
                return true;
            }
            j++;
        }

        return false;
    }

    /** Compte les personnes jalouses, chacune une seule fois. */
    public static int countJealous(Person[] persons, Graph g) {
        int count = 0;
        for (int i = 0; i < persons.length; i++) {
            if (isJealous(i, persons, g)) {
                count++;
            }
        }
        return count;
    }

    public static void printAssignments(Person[] persons) {
        System.out.println("\n--- Attribution des chambres ---");

        for (Person person : persons) {
            if (person.getAssignedRoom() != null) {
                System.out.println(person.getName() + " -> " + person.getAssignedRoom().getNumber());
            } else {
                System.out.println(person.getName() + " -> Aucune chambre attribuée");
            }
        }
    }
}