import java.util.Scanner;

public class AppWithFile {

    static Scanner scanner = new Scanner(System.in);

    public void start(String filePath) {

        InputFileValidator file = new InputFileValidator(filePath);

        if (!file.validate()) {
            System.out.println("Le fichier est invalide.");
            return;
        }

        System.out.println("Le fichier est valide !");

        Person[] persons = file.getPersons();
        Room[] rooms = file.getRooms();
        Graph g = file.getGraph();

        assignRooms(persons, rooms);

        boolean done = false;
        while (!done) {
            System.out.print(
                    "Choisissez l'action à effectuer: \n1.Afficher l’affectation actuelle;\n2.Résolution automatique;\n3.Sauvegarder la solution actuelle;\n4.Fin;\n");

            try {
                int value = Integer.parseInt(scanner.nextLine());

                switch (value) {
                    case 1:
                        printAssignments(persons);
                        int jealous = countJealousPeople(persons, g);
                        System.out.println("Voici le nombre de personnes jalouses: " + jealous);
                        break;
                    case 2:
                        int bestCost = Solver.solve(persons, g);
                        System.out.println("Résolution automatique terminée.");
                        System.out.println("Nombre de personnes jalouses dans la meilleure affectation: " + bestCost);
                        break;
                    case 3:
                        System.out.println("Entrez le nom du fichier de sauvegarde: ");

                        String savePath = scanner.next();

                        file.saveAssignments(persons, savePath);
                        break;
                    case 4:
                        done = true;
                        break;
                    default:
                        System.out.print(
                                "Vous avez entré une valeur invalide. Choisissez entre les valeurs proposées.\n");
                        break;
                }

            } catch (NumberFormatException e) {
                System.out.println("Veuillez entrer un nombre valide.");
            }
        }
    }

    private void assignRooms(Person[] persons, Room[] rooms) {
        for (Room currentRoom : rooms) {
            currentRoom.setOccupied(false);
        }
        for (Person person : persons) {
            Room[] prefs = person.getPreferences();

            for (Room room : prefs) {
                if (room.isOccupied()) {
                    continue;
                }
                room.setOccupied(true);
                person.setAssignedRoom(room);

                break;
            }
        }
    }

    // Affiche les personnes et la chambre qui leur est assignée
    private void printAssignments(Person[] persons) {
        System.out.println("\n--- Attribution des chambres ---");

        for (Person person : persons) {
            if (person.getAssignedRoom() != null) {
                System.out.println(person.getName() + " -> " + person.getAssignedRoom().getName());
            } else {
                System.out.println(person.getName() + " -> Aucune chambre attribuée");
            }
        }
    }

    private int getPreferenceRank(Person person, Room room) {
        Room[] preferences = person.getPreferences();

        for (int i = 0; i < preferences.length; i++) {
            if (preferences[i] == room) {
                return i;
            }
        }

        return preferences.length;
    }

    // true si la personne i préfère la chambre d'au moins une personne qu'elle
    // n'aime pas.
    private boolean isJealous(int i, Person[] persons, Graph g) {
        if (persons[i].getAssignedRoom() == null) {
            return false;
        }

        int j = 0;

        while (j < persons.length) {
            if (i != j
                    && persons[j].getAssignedRoom() != null
                    && g.hasEdge(persons[i], persons[j])
                    && getPreferenceRank(persons[i], persons[j].getAssignedRoom()) < getPreferenceRank(persons[i],
                            persons[i].getAssignedRoom())) {
                return true;
            }
            j++;
        }

        return false;
    }

    // Compte les personnes jalouses, chacune une seule fois.
    private int countJealousPeople(Person[] persons, Graph g) {
        int count = 0;
        for (int i = 0; i < persons.length; i++) {
            if (isJealous(i, persons, g)) {
                count++;
            }
        }
        return count;
    }
}
