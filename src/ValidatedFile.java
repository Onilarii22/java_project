import java.io.*;

public class ValidatedFile {

    private final String filePath;

    private Person[] persons;
    private Room[] rooms;

    private Graph graph;

    private enum Phase {
        PERSON,
        ROOM,
        RELATION,
        PREFERENCE
    }

    public ValidatedFile(String filePath) {
        this.filePath = filePath;
    }

    public boolean validate() {

        Phase currentPhase = Phase.PERSON;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {

                lineNumber++;

                // Ignorer les lines vides
                if (line.isBlank()) {
                    continue;
                }

                // Identifier le type de déclaration
                Phase newPhase = identifyPhase(line);

                if (newPhase == null) {
                    System.out.println(
                            "Erreur syntaxique ligne " + lineNumber);
                    return false;
                }

                // Vérifier l'ordre des déclarations
                if (newPhase.ordinal() < currentPhase.ordinal()) {

                    System.out.println(
                            "Ordre incorrect ligne " + lineNumber);
                    return false;
                }

                currentPhase = newPhase;

                // Traiter la déclaration
                if (!processLine(line, newPhase)) {
                    System.out.println(
                            "Déclaration invalide ligne " + lineNumber);
                    return false;
                }
            }

            return verifierCoherenceGlobale();

        } catch (IOException e) {

            System.out.println(
                    "Impossible de lire le fichier : " + e.getMessage());

            return false;
        }

    }

    private Phase identifyPhase(String ligne) {

        if (ligne.matches(
                "\\s*personne\\s*\\(.*\\)\\s*\\.")) {

            return Phase.PERSON;
        }

        if (ligne.matches(
                "\\s*chambre\\s*\\(.*\\)\\s*\\.")) {

            return Phase.ROOM;
        }

        if (ligne.matches(
                "\\s*deteste\\s*\\(.*\\)\\s*\\.")) {

            return Phase.RELATION;
        }

        if (ligne.matches(
                "\\s*preferences\\s*\\(.*\\)\\s*\\.")) {

            return Phase.PREFERENCE;
        }

        return null;
    }

    private boolean processLine(String line, Phase phase) {

        // Retirer le point final
        line = line.trim();
        line = line.substring(0, line.length() - 1);

        // Récupérer le contenu entre parenthèses
        int start = line.indexOf('(');
        int end = line.lastIndexOf(')');

        String content = line.substring(start + 1, end);

        String[] infos = content.split(",", -1);

        // Nettoyer les espaces
        for (int i = 0; i < infos.length; i++) {
            infos[i] = infos[i].trim();
        }

        switch (phase) {

            case PERSON:
                return processPerson(infos);

            case ROOM:
                return processRoom(infos);

            case RELATION:
                return processRelation(infos);

            case PREFERENCE:
                return processPreference(infos);

            default:
                return false;
        }
    }

    private Person findPerson(String person) {
        for (Person p : persons) {
            if (p.getName() == person) {
                return p;
            }
        }
        return null;
    }

    private boolean processPerson(String[] infos) {

        // Vérifier qu'on a que le nom de la personne comme informations
        if (infos.length != 1) {
            return false;
        }

        String name = infos[0];

        // Vérifier que le nom ne contient que des caractères alphanumériques
        if (!name.matches("[a-zA-Z0-9]+")) {
            return false;
        }

        // Vérifier que la personne n'existe pas déjà
        Person p = findPerson(name);
        if (p != null) {
            return false;
        }

        // Créer la nouvelle personne et l'ajouter au tableau
        Person newPerson = new Person(name);
        persons[persons.length] = newPerson;

        return true;
    }

    private Room findRoom(String room) {
        for (Room r : rooms) {
            if (r.getName() == room) {
                return r;
            }
        }
        return null;
    }

    private Room findRoom(String room, Room[] rooms) {
        for (Room r : rooms) {
            if (r.getName() == room) {
                return r;
            }
        }
        return null;
    }

    private boolean processRoom(String[] infos) {

        // Vérifier qu'on a que le nom de la chambre comme informations
        if (infos.length != 1) {
            return false;
        }

        String name = infos[0];

        // Vérifier que le nom ne contient que des caractères alphanumériques
        if (!name.matches("[a-zA-Z0-9]+")) {
            return false;
        }

        // Vérifier que la chambre n'existe pas déjà
        Room r = findRoom(name);
        if (r != null) {
            return false;
        }

        // Créer la nouvelle chambre et l'ajouter au tableau
        Room newRoom = new Room(name);
        rooms[rooms.length] = newRoom;

        return true;
    }

    private boolean processRelation(String[] infos) {

        graph = new Graph(persons);

        // Vérifier qu'on a que le nom de la chambre comme informations
        if (infos.length != 2) {
            return false;
        }

        String firstPersonName = infos[0];
        String secondPersonName = infos[1];

        // Vérifier que les personnes existent
        Person firstPerson = findPerson(firstPersonName);
        Person secondPerson = findPerson(secondPersonName);
        if (firstPerson == null || secondPerson == null) {
            return false;
        }

        // Vérifier que les deux noms ne sont pas pareils
        if (firstPersonName.equals(secondPersonName)) {
            return false;
        }

        // Vérifier si la relation existe déjà
        if (graph.hasEdge(firstPerson, secondPerson)) {
            return false;
        }

        // Créer la relation entre les personnes
        graph.addEdge(firstPersonName, secondPersonName);

        return true;
    }

    private boolean processPreference(String[] infos) {

        // Vérifier qu'on a le nom de la personne et toutes les chambres dans ses
        // préférences
        if (infos.length < (rooms.length + 1)) {
            return false;
        }

        String personName = infos[0];

        // Vérifier que la personne existe
        Person p = findPerson(personName);
        if (p == null) {
            return false;
        }

        // Vérifier si la personne a déjà des préférences
        Room[] pref = p.getPreferences();
        if (pref.length != 0) {
            return false;
        }

        Room[] preferencesList = null;

        for (int i = 1; i < infos.length; i++) {

            String roomName = infos[i];

            // Vérifier que la chambre existe
            Room r = findRoom(roomName);
            if (r == null) {
                return false;
            }

            // Vérifier que le tableau des préférences ne contient pas déjà la chambre
            Room rExist = findRoom(roomName, preferencesList);
            if (rExist != null) {
                return false;
            }

            if (preferencesList == null) {
                preferencesList[0] = r;
            }
            preferencesList[preferencesList.length] = r;
        }

        p.setPreferences(preferencesList);

        return true;
    }

    private boolean verifierCoherenceGlobale() {

        // Il faut au moins une personne
        if (persons.length <= 0) {
            return false;
        }

        // Il faut au moins une chambre
        if (rooms.length <= 0) {
            return false;
        }

        // Chaque personne doit avoir ses préférences
        // Chaque personne doit classer toutes les ROOM
        for (Person p : persons) {
            Room[] pref = p.getPreferences();
            if (pref.length <= 0 || pref.length < rooms.length) {
                return false;
            }
        }

        return true;
    }

    public Person[] getPersons() {
        return persons;
    }

    public Room[] getRooms() {
        return rooms;
    }

    public Graph getGraph() {
        return graph;
    }
}
