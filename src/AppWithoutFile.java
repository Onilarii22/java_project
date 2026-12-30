import java.util.Scanner;

public class AppWithoutFile {

    Scanner scanner = new Scanner(System.in);

    public void start() {
        System.out.println("Entrez le nombre de personnes: ");
        int n = scanner.nextInt();

        // vérifier qu'il n'entre pas un nombre inférieur à 1 ou supérieur à 26
        while (n < 1 || n > 26) {
            System.out.println("Veuillez entrer un nombre entre 1 et 26: ");
            n = scanner.nextInt();
        }

        Person[] persons = createPerson(n);
        Room[] rooms = createRoom(n);
        Graph g = new Graph(persons);

        boolean done = false;
        while (!done) {
            System.out.print(
                    "Choisissez l'action à effectuer: \n1.Ajouter une relation entre deux personnes;\n2.Ajouter les préférences d’une personne;\n3.Fin;\n");
            int value = scanner.nextInt();

            switch (value) {
                case 1:
                    // crée une relation entre deux personnes
                    addRelation(persons, g);
                    break;
                case 2:
                    // définit les préférences de la personne
                    definePreferences(persons, rooms);
                    break;
                case 3:
                    // vérifie que les préférences de toutes les personnes ont été définies
                    done = areAllPreferencesDefined(persons);
                    break;
                default:
                    System.out.print(
                            "Vous avez entré une valeur invalide. Choisissez entre les valeurs proposées.\n");
                    break;
            }
        }

        assignRooms(persons, rooms);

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
                    int jealous = countJealousPeople(persons, g);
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

    private Person[] createPerson(int n) {
        Person[] persons = new Person[n];
        for (int i = 0; i < n; i++) {
            persons[i] = new Person(String.valueOf((char) (i + 'A')));
        }

        return persons;
    }

    private Person findExistingPerson(Person[] persons) {
        String person = scanner.next();

        // vérifie si la personne existe dans le tableau persons
        Person p = findPerson(persons, person);
        while (p == null) {
            System.out.println("Personne non trouvée.");
            person = scanner.next();
            p = findPerson(persons, person);
        }
        return p;
    }

    private void addRelation(Person[] persons, Graph g) {
        // crée l'arête signifiant la relation "ne s'aime pas" entre deux personnes
        printPersons(persons);
        System.out.print("Première personne de la relation «ne s’aiment pas» ");
        Person p1 = findExistingPerson(persons);

        System.out.print("Deuxième personne de la relation «ne s’aiment pas» ");
        Person p2 = findExistingPerson(persons);

        if (p1.getName().equals(p2.getName())) {
            System.out.println("Il faut choisir deux personnes différentes.");
        } else {
            g.addEdge(p1.getName(), p2.getName());
        }

    }

    private Room[] createRoom(int n) {
        Room[] rooms = new Room[n];
        for (int i = 0; i < n; i++) {
            rooms[i] = new Room(String.valueOf(i + 1));
        }
        return rooms;
    }

    private Room findRoom(Room[] rooms, String roomName) {
        for (Room room : rooms) {
            if (room == null)
                return null;
            if (room.getName().equals(roomName)) {
                return room;
            }
        }
        return null;
    }

    private void setPreferences(Person person, Room[] rooms) {
        System.out.print("Voici les chambres disponibles: ");
        for (Room room : rooms) {
            System.out.print(room.getName() + " ");
        }
        System.out.println();

        System.out.print("Entrez les chambres dans l'ordre de préférence: ");
        Room[] preferences = new Room[rooms.length];

        for (int i = 0; i < rooms.length; i++) {

            String roomName = scanner.next();
            Room room = findRoom(rooms, roomName);

            // Vérifie que la chambre existe et n'est pas déjà choisie
            while (room == null || findRoom(preferences, roomName) != null) {

                if (room == null) {
                    System.out.println("Chambre non trouvée.");
                } else {
                    System.out.println("Chambre déjà dans les préférences.");
                }

                roomName = scanner.next();
                room = findRoom(rooms, roomName);
            }

            preferences[i] = room;
        }

        person.setPreferences(preferences);
    }

    private void definePreferences(Person[] persons, Room[] rooms) {
        printPersons(persons);

        System.out.print(
                "Entrez la personne pour laquelle vous souhaitez ajouter les préférences\n");

        Person p = findExistingPerson(persons);

        if (p.getPreferences().length != 0) {
            int input;

            do {
                System.out.println(
                        "Les préférences de cette personne sont déjà définies.\n" +
                                "1. Maintenir la définition actuelle\n" +
                                "2. Modifier les préférences");
                input = scanner.nextInt();

                if (input != 1 && input != 2) {
                    System.out.println("Entrez un chiffre entre 1 et 2.");
                }

            } while (input != 1 && input != 2);

            if (input == 2) {
                setPreferences(p, rooms);
            }
        } else {
            setPreferences(p, rooms);
        }

    }

    private boolean areAllPreferencesDefined(Person[] people) {
        boolean valid = true;
        for (Person person : people) {
            Room[] preferences = person.getPreferences();
            if (preferences.length == 0) {
                System.out.println(person.getName() + " : préférences absentes");
                valid = false;
            }
        }
        return valid;
    }

    private void printPersons(Person[] persons) {
        System.out.print("Voici la liste des personnes: ");
        for (Person person : persons) {
            System.out.print(person.getName() + " ");
        }
        System.out.println();
    }

    private Person findExistingPerson(Person[] persons, String person) {

        // vérifie si la personne existe dans le tableau persons
        Person p = findPerson(persons, person);
        while (p == null) {
            System.out.println("Personne non trouvée.");
            person = scanner.next();
            p = findPerson(persons, person);
        }
        return p;
    }

    private Person findPerson(Person[] persons, String person) {
        for (Person p : persons) {
            if (p.getName().equals(person)) {
                return p;
            }
        }
        return null;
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

    // Échange les chambres de deux personnes.
    private void swapRooms(Person[] persons) {
        System.out.println("Entrez le nom de la première personne: ");
        String p1Name = scanner.next();

        System.out.println("Entrez le nom de la deuxième personne: ");
        String p2Name = scanner.next();

        // Vérifier que ce sont deux différentes personnes
        boolean isNameSame = (p1Name.equals(p2Name));
        while (isNameSame) {
            System.out.println("Il faut deux personnes différentes.");
            p1Name = scanner.next();
            p2Name = scanner.next();

            isNameSame = (p1Name.equals(p2Name));
        }

        Person p1 = findExistingPerson(persons, p1Name);
        Person p2 = findExistingPerson(persons, p2Name);

        Room temp = p1.getAssignedRoom();

        p1.setAssignedRoom(p2.getAssignedRoom());
        p2.setAssignedRoom(temp);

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

}
