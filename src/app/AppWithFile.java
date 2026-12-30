package app;

import java.util.Scanner;

import graph.Graph;
import io.InputFileValidator;
import models.Person;
import models.Room;
import solver.Solver;

public class AppWithFile {

    static Scanner scanner = new Scanner(System.in);

    /*
     * Démarre l'application avec un fichier d'entrée.
     *
     * @param filePath Le chemin du fichier d'entrée.
     */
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
                continue;
            }
        }
    }

    /*
     * Attribue les chambres aux personnes.
     *
     * @param persons Le tableau de personnes.
     * 
     * @param rooms Le tableau de chambres.
     */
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

    /*
     * Affiche les personnes et la chambre qui leur est assignée.
     *
     * @param persons Le tableau de personnes.
     */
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

    /*
     * Renvoie le rang de la chambre dans les préférences de la personne.
     *
     * @param person La personne.
     * 
     * @param room La chambre.
     * 
     * @return Le rang de la chambre dans les préférences de la personne.
     */
    private int getPreferenceRank(Person person, Room room) {
        Room[] preferences = person.getPreferences();

        for (int i = 0; i < preferences.length; i++) {
            if (preferences[i] == room) {
                return i;
            }
        }

        return preferences.length;
    }

    /*
     * Vérifie si une personne est jalouse.
     *
     * @param i L'indice de la personne dans le tableau.
     * 
     * @param persons Le tableau de personnes.
     * 
     * @param g Le graphe des relations.
     * 
     * @return true si la personne est jalouse, false sinon.
     */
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

    /*
     * Compte les personnes jalouses, chacune une seule fois.
     *
     * @param persons Le tableau de personnes.
     * 
     * @param g Le graphe des relations.
     * 
     * @return Le nombre de personnes jalouses.
     */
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
