package io;

import java.io.*;
import java.util.ArrayList;

import graph.Graph;
import models.Person;
import models.Room;

public class InputFileValidator {

    private final String filePath;

    private ArrayList<Person> persons = new ArrayList<>();
    private ArrayList<Room> rooms = new ArrayList<>();

    private Graph graph;

    /*
     * Énumération des phases du fichier d'entrée.
     */
    private enum Phase {
        PERSON,
        ROOM,
        RELATION,
        PREFERENCE
    }

    /*
     * Constructeur de la classe InputFileValidator.
     *
     * @param filePath Le chemin du fichier d'entrée.
     */
    public InputFileValidator(String filePath) {
        this.filePath = filePath;
    }

    /*
     * Valide le fichier d'entrée.
     *
     * @return true si le fichier est valide, false sinon.
     */
    public boolean validate() {
        persons.clear();
        rooms.clear();
        graph = null;

        Phase currentPhase = Phase.PERSON;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {

            String line;
            int lineNumber = 0;

            while ((line = br.readLine()) != null) {

                lineNumber++;

                // Ignorer les lignes vides
                if (line.isBlank()) {
                    continue;
                }

                // Vérifier que la ligne se termine par un point
                if (!line.trim().endsWith(".")) {
                    System.out.println(
                            "Erreur : point final manquant ligne " + lineNumber);
                    return false;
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
                if (!processLine(line, newPhase)) { // que processLine renvoi également l'origine du problème pour
                                                    // l'afficher ici
                    System.out.println(
                            "Déclaration invalide ligne " + lineNumber);
                    return false;
                }
            }

            if (graph == null) {
                Person[] personArray = persons.toArray(new Person[0]);
                graph = new Graph(personArray);
            }

            return verifyGlobalConsistency();

        } catch (IOException e) {

            System.out.println(
                    "Impossible de lire le fichier : " + e.getMessage());

            return false;
        }

    }

    /*
     * Identifie la phase de la ligne.
     *
     * @param line La ligne à identifier.
     * 
     * @return La phase de la ligne.
     */
    private Phase identifyPhase(String line) {

        if (line.matches(
                "\\s*personne\\s*\\(.*\\)\\s*\\.")) {

            return Phase.PERSON;
        } // person(nom).

        if (line.matches(
                "\\s*chambre\\s*\\(.*\\)\\s*\\.")) {

            return Phase.ROOM;
        } // chambre(nom).

        if (line.matches(
                "\\s*deteste\\s*\\(.*\\)\\s*\\.")) {

            return Phase.RELATION;
        }

        if (line.matches(
                "\\s*preferences\\s*\\(.*\\)\\s*\\.")) {

            return Phase.PREFERENCE;
        }

        return null;
    }

    /*
     * Traite une ligne selon sa phase.
     *
     * @param line La ligne à traiter.
     * 
     * @param phase La phase de la ligne.
     * 
     * @return true si la ligne est traitée avec succès, false sinon.
     */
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
                if (graph == null) {
                    Person[] personArray = persons.toArray(new Person[0]);
                    graph = new Graph(personArray);
                }

                return processRelation(infos);

            case PREFERENCE:
                return processPreferences(infos);

            default:
                return false;
        }
    }

    /*
     * Trouve une personne par son nom.
     *
     * @param person Le nom de la personne.
     * 
     * @return La personne si elle existe, null sinon.
     */
    private Person findPerson(String person) {
        for (Person p : persons) {
            if (p.getName().equals(person)) {
                return p;
            }
        }
        return null;
    }

    /*
     * Traite une ligne pour créer une personne.
     *
     * @param infos Les informations sur la personne.
     * 
     * @return true si la personne est créée avec succès, false sinon.
     */
    private boolean processPerson(String[] infos) {

        // Vérifier qu'on a que le nom de la personne comme information
        if (infos.length != 1) {
            System.out.println(
                    "On attend un seul argument pour la personne, mais on en a reçu " + infos.length);
            return false;
        }

        String name = infos[0];

        // Vérifier que le nom ne contient que des caractères alphanumériques
        if (!name.matches("[a-zA-Z0-9]+")) {
            System.out.println("Le nom de la personne contient des caractères invalides.");
            return false;
        }

        // Vérifier que la personne n'existe pas déjà
        Person p = findPerson(name);
        if (p != null) {
            System.out.println("La personne existe déjà.");
            return false;
        }

        // Créer la nouvelle personne et l'ajouter à la liste
        Person newPerson = new Person(name);
        persons.add(newPerson);

        return true;
    }

    /*
     * Trouve une chambre par son nom.
     *
     * @param room Le nom de la chambre.
     * 
     * @return La chambre si elle existe, null sinon.
     */
    private Room findRoom(String room) {
        for (Room r : rooms) {
            if (r.getName().equals(room)) {
                return r;
            }
        }
        return null;
    }

    /*
     * Trouve une chambre par son nom dans un tableau de chambres.
     *
     * @param room Le nom de la chambre.
     * 
     * @param rooms Le tableau de chambres.
     * 
     * @return La chambre si elle existe, null sinon.
     */
    private Room findRoom(String room, Room[] rooms) {
        for (Room r : rooms) {
            if (r != null && r.getName().equals(room)) {
                return r;
            }
        }
        return null;
    }

    /*
     * Traite une ligne pour créer une chambre.
     *
     * @param infos Les informations sur la chambre.
     * 
     * @return true si la chambre est créée avec succès, false sinon.
     */
    private boolean processRoom(String[] infos) {

        // Vérifier qu'on a que le nom de la chambre comme information
        if (infos.length != 1) {
            System.out.println(
                    "On attend un seul argument pour la chambre, mais on en a reçu " + infos.length);
            return false;
        }

        String name = infos[0];

        // Vérifier que le nom ne contient que des caractères alphanumériques
        if (!name.matches("[a-zA-Z0-9]+")) {
            System.out.println("Le nom de la chambre contient des caractères invalides.");
            return false;
        }

        // Vérifier que la chambre n'existe pas déjà
        Room r = findRoom(name);
        if (r != null) {
            System.out.println("La chambre existe déjà.");
            return false;
        }

        // Créer la nouvelle chambre et l'ajouter au tableau
        Room newRoom = new Room(name);
        rooms.add(newRoom);

        return true;
    }

    /*
     * Traite une ligne pour créer une relation.
     *
     * @param infos Les informations sur la relation.
     * 
     * @return true si la relation est créée avec succès, false sinon.
     */
    private boolean processRelation(String[] infos) {

        // Vérifier qu'on a bien deux arguments pour la relation
        if (infos.length != 2) {
            System.out.println("On attend deux arguments pour la relation, mais on en a reçu " + infos.length);
            return false;
        }

        String firstPersonName = infos[0];
        String secondPersonName = infos[1];

        // Vérifier que les personnes existent
        Person firstPerson = findPerson(firstPersonName);
        Person secondPerson = findPerson(secondPersonName);
        if (firstPerson == null || secondPerson == null) {
            System.out.println("La personne " + (firstPerson == null ? " " + firstPersonName : "") +
                    (secondPerson == null ? " " + secondPersonName : "") +
                    " n'existe pas.");
            return false;
        }

        // Vérifier que les deux personnes ne sont pas les mêmes
        if (firstPersonName.equals(secondPersonName)) {
            System.out.println("Une personne ne peut pas se détester elle-même.");
            return false;
        }

        // Vérifier si la relation existe déjà
        if (graph.hasEdge(firstPerson, secondPerson)) {
            System.out.println("La relation de détestation entre " + firstPersonName + " et " + secondPersonName
                    + " existe déjà.");
            return false;
        }

        // Créer la relation entre les personnes
        graph.addEdge(firstPersonName, secondPersonName);

        return true;
    }

    /*
     * Traite une ligne pour créer les préférences d'une personne.
     * 
     * @param infos Les informations sur les préférences.
     * 
     * @return true si les préférences sont créées avec succès, false sinon.
     */
    private boolean processPreferences(String[] infos) {

        Room[] roomArray = rooms.toArray(new Room[0]);

        // Vérifier qu'on a le nom de la personne et toutes les chambres dans ses
        // préférences
        if (infos.length != roomArray.length + 1) {
            System.out.println("Le nombre de préférences pour la personne " + infos[0] +
                    " est incorrect. On attend " + roomArray.length + " préférences, mais on en a reçu " +
                    (infos.length - 1));
            return false;
        }

        String personName = infos[0];

        // Vérifier que la personne existe
        Person p = findPerson(personName);
        if (p == null) {
            System.out.println("La personne " + personName + " n'existe pas.");
            return false;
        }

        // Vérifier si la personne a déjà des préférences
        Room[] pref = p.getPreferences();
        if (pref.length != 0) {
            System.out.println("La personne " + personName + " a déjà des préférences.");
            return false;
        }

        Room[] preferencesList = new Room[roomArray.length];

        for (int i = 1; i < infos.length; i++) {

            String roomName = infos[i];

            // Vérifier que la chambre existe
            Room r = findRoom(roomName);
            if (r == null) {
                System.out.println("La chambre " + roomName + " n'existe pas.");
                return false;
            }

            // Vérifier que le tableau des préférences ne contient pas déjà la chambre
            if (findRoom(roomName, preferencesList) != null) {
                System.out.println(
                        "La chambre " + roomName + " est déjà dans les préférences de la personne " + personName + ".");
                return false;
            }

            preferencesList[i - 1] = r;
        }

        p.setPreferences(preferencesList);

        return true;
    }

    /*
     * Vérifie la cohérence globale des données.
     *
     * @return true si les données sont cohérentes, false sinon.
     */
    private boolean verifyGlobalConsistency() {
        Person personsArray[] = persons.toArray(new Person[0]);
        Room roomsArray[] = rooms.toArray(new Room[0]);

        // Il faut au moins une personne
        if (personsArray.length <= 0) {
            System.out.println("Erreur : aucune personne n'a été déclarée.");
            return false;
        }

        // Il faut au moins une chambre
        if (roomsArray.length <= 0) {
            System.out.println("Erreur : aucune chambre n'a été déclarée.");
            return false;
        }

        // Il faut que le nombre de personnes soit égal au nombre de chambres
        if (personsArray.length != roomsArray.length) {
            System.out.println(
                    "Erreur : le nombre de personnes et de chambres doit être identique.");
            return false;
        }

        // Chaque personne doit avoir ses préférences
        // Chaque personne doit classer toutes les ROOM
        for (Person p : persons) {
            Room[] pref = p.getPreferences();
            if (pref.length != roomsArray.length) {
                System.out.println(
                        "Erreur : les préférences de " + p.getName()
                                + " sont absentes ou incomplètes.");
                return false;
            }
        }

        return true;
    }

    /*
     * @return Le tableau des personnes.
     */
    public Person[] getPersons() {
        Person[] personArray = persons.toArray(new Person[0]);
        return personArray;
    }

    /*
     * @return Le tableau des chambres.
     */
    public Room[] getRooms() {
        Room[] roomArray = rooms.toArray(new Room[0]);
        return roomArray;
    }

    /*
     * @return Le graphe des relations.
     */
    public Graph getGraph() {
        return graph;
    }

    /*
     * Sauvegarde les affectations dans un fichier.
     *
     * @param persons Le tableau des personnes.
     * 
     * @param savePath Le chemin du fichier de sauvegarde.
     * 
     * @return true si la sauvegarde est effectuée avec succès, false sinon.
     */
    public boolean saveAssignments(Person[] persons, String savePath) {

        File inputFile = new File(filePath);
        File outputFile = new File(savePath);

        try (
                BufferedReader reader = new BufferedReader(new FileReader(inputFile));
                BufferedWriter writer = new BufferedWriter(new FileWriter(outputFile))) {

            if (inputFile.getCanonicalFile().equals(outputFile.getCanonicalFile())) {
                System.out.println(
                        "Erreur : le fichier de sauvegarde doit être différent du fichier source.");
                return false;
            }

            String line;

            // Copier le contenu du fichier initial
            while ((line = reader.readLine()) != null) {
                writer.write(line);
                writer.newLine();
            }

            // Ajouter les affectations
            for (Person person : persons) {

                Room room = person.getAssignedRoom();

                // Vérifier que la personne possède une chambre
                if (room == null) {
                    System.out.println(
                            "Erreur : " + person.getName()
                                    + " ne possède pas de chambre.");
                    return false;
                }

                // Crée une ligne d'affectation pour chaque personne et sa chambre
                String assignment = "affectation("
                        + person.getName() + ","
                        + room.getName() + ").";

                writer.write(assignment);
                writer.newLine();

            }

            System.out.println("Sauvegarde effectuée avec succès !");
            return true;

        } catch (IOException e) {

            System.out.println(
                    "Erreur lors de la sauvegarde : " + e.getMessage());

            return false;
        }
    }

}
