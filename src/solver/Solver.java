package solver;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

import graph.Graph;
import models.Person;
import models.Room;

/**
 * Permet d'optimiser une affectation de chambres afin de
 * minimiser le nombre de personnes jalouses.
 *
 * L'algorithme repose sur une recherche locale par échanges,
 * un calcul incrémental du coût et plusieurs redémarrages
 * aléatoires permettant d'explorer différentes affectations.
 */
public final class Solver {

    /** Nombre de personnes et de chambres. */
    private final int n;

    /** Tableau des chambres disponibles. */
    private final Room[] rooms;

    /**
     * Matrice des rangs de préférence.
     * ranks[p][r] représente le rang de la chambre r
     * dans les préférences de la personne p.
     */
    private final int[][] ranks;

    /**
     * Matrice représentant les relations de détestation
     * entre les personnes.
     */
    private final boolean[][] adjacent;

    /**
     * Tableau représentant les affectations actuelles.
     * assignment[p] contient l'indice de la chambre
     * attribuée à la personne p.
     */
    private final int[] assignment;

    /**
     * Tableau des compteurs d'envie.
     * envy[p] représente le nombre de voisins dont la
     * personne p préfère la chambre à la sienne.
     */
    private final int[] envy;

    /** Générateur utilisé pour mélanger les affectations. */
    private final Random random = new Random(42);

    /**
     * Initialise les structures nécessaires à l'optimisation.
     *
     * Construit la matrice des rangs de préférence, la matrice
     * d'adjacence et le tableau représentant l'affectation initiale.
     *
     * @param persons tableau des personnes déjà affectées
     * @param graph   graphe des relations de détestation
     */
    private Solver(Person[] persons, Graph graph) {

        n = persons.length;
        rooms = persons[0].getPreferences().clone();

        ranks = new int[n][n];
        adjacent = new boolean[n][n];
        assignment = new int[n];
        envy = new int[n];

        // Associe chaque chambre à un indice unique.
        Map<Room, Integer> ids = new IdentityHashMap<>();

        for (int r = 0; r < n; r++)
            ids.put(rooms[r], r);

        for (int i = 0; i < n; i++) {

            // Construit les rangs de préférence de chaque personne.
            for (int r = 0; r < n; r++)
                ranks[i][ids.get(persons[i].getPreferences()[r])] = r;

            // Enregistre la chambre initialement attribuée.
            assignment[i] = ids.get(persons[i].getAssignedRoom());

            // Enregistre les relations de détestation.
            for (int j = 0; j < n; j++)
                adjacent[i][j] = i != j
                        && graph.hasEdge(persons[i], persons[j]);
        }
    }

    /**
     * Optimise une affectation existante en explorant plusieurs
     * minima locaux.
     *
     * Effectue au maximum cinq recherches locales et conserve
     * la meilleure affectation rencontrée.
     *
     * La première recherche utilise l'affectation initiale,
     * tandis que les suivantes utilisent des affectations mélangées.
     *
     * La recherche s'arrête dès qu'une affectation sans
     * personne jalouse est trouvée ou que toutes les tentatives
     * ont été effectuées.
     *
     * Modifie les chambres attribuées aux personnes et actualise
     * leur état d'occupation.
     *
     * @param persons personnes déjà affectées, avec des
     *                préférences complètes et sans doublons,
     *                et une affectation unique par chambre
     * @param graph   graphe des relations de détestation
     * @return nombre de personnes jalouses dans la meilleure affectation
     * @throws IllegalArgumentException si le tableau des personnes
     *                                  ou le graphe est nul, si une personne ne
     *                                  possède
     *                                  pas de chambre ou si ses préférences sont
     *                                  incomplètes
     */
    public static int solve(Person[] persons, Graph graph) {

        if (persons == null) {
            throw new IllegalArgumentException(
                    "Le tableau des personnes ne peut pas être null.");
        }

        if (graph == null) {
            throw new IllegalArgumentException(
                    "Le graphe ne peut pas être null.");
        }

        for (Person person : persons) {

            if (person.getAssignedRoom() == null) {
                throw new IllegalArgumentException(
                        "Toutes les personnes doivent avoir une chambre attribuée.");
            }

            if (person.getPreferences() == null
                    || person.getPreferences().length != persons.length) {

                throw new IllegalArgumentException(
                        "Chaque personne doit avoir une liste complète de préférences.");
            }
        }

        if (persons.length == 0)
            return 0;

        Solver s = new Solver(persons, graph);

        // Conserve l'affectation initiale comme première solution.
        int[] best = s.assignment.clone();
        int bestCost = s.cost();

        for (int attempt = 0; attempt < 5 && bestCost > 0; attempt++) {

            // Mélange l'affectation à partir de la deuxième tentative.
            if (attempt > 0)
                s.shuffle();

            int cost = s.descend();

            // Conserve la solution uniquement si elle est meilleure
            // que la meilleure solution déjà rencontrée.
            if (cost < bestCost) {
                bestCost = cost;
                best = s.assignment.clone();
            }
        }

        // Applique la meilleure affectation aux personnes.
        for (int i = 0; i < s.n; i++)
            persons[i].setAssignedRoom(s.rooms[best[i]]);

        s.updateRoomOccupancy(persons);

        return bestCost;
    }

    /**
     * Vérifie si une personne préfère une chambre à celle
     * qui lui est actuellement attribuée.
     *
     * @param p indice de la personne
     * @param r indice de la chambre à comparer
     * @return 1 si la chambre est préférée, 0 sinon
     */
    private int prefers(int p, int r) {

        return ranks[p][r] < ranks[p][assignment[p]] ? 1 : 0;
    }

    /**
     * Compte les voisins dont une personne préfère la chambre
     * à sa propre chambre.
     *
     * Seules les personnes avec lesquelles elle possède une
     * relation de détestation sont prises en compte.
     *
     * @param p indice de la personne étudiée
     * @return nombre de voisins enviés
     */
    private int countEnvy(int p) {

        int count = 0;

        for (int j = 0; j < n; j++)
            if (adjacent[p][j])
                count += prefers(p, assignment[j]);

        return count;
    }

    /**
     * Recalcule les compteurs d'envie de toutes les personnes
     * et détermine le coût total de l'affectation.
     *
     * Une personne est comptée une seule fois dans le coût,
     * même si elle envie plusieurs voisins.
     *
     * @return nombre total de personnes jalouses
     */
    private int cost() {

        int cost = 0;

        for (int p = 0; p < n; p++) {

            envy[p] = countEnvy(p);

            if (envy[p] > 0)
                cost++;
        }

        return cost;
    }

    /**
     * Échange les indices des chambres attribuées
     * à deux personnes.
     *
     * @param a indice de la première personne
     * @param b indice de la deuxième personne
     */
    private void swap(int a, int b) {

        int temp = assignment[a];

        assignment[a] = assignment[b];
        assignment[b] = temp;
    }

    /**
     * Calcule la variation du coût provoquée par un échange
     * de chambres entre deux personnes.
     *
     * Les compteurs d'envie des deux personnes échangées
     * sont entièrement recalculés.
     *
     * Pour les autres personnes, seules les contributions
     * liées aux deux chambres échangées sont actualisées.
     * Cela évite de recalculer entièrement le coût de
     * l'affectation après chaque échange.
     *
     * Lorsque l'échange est uniquement simulé, l'affectation
     * initiale est restaurée sans modifier les compteurs d'envie.
     *
     * @param a     indice de la première personne
     * @param b     indice de la deuxième personne
     * @param apply true pour appliquer définitivement l'échange,
     *              false pour le simuler
     * @return variation du coût : négative si l'échange améliore
     *         l'affectation, positive s'il la dégrade, nulle sinon
     */
    private int delta(int a, int b, boolean apply) {

        int ra = assignment[a];
        int rb = assignment[b];
        int change = 0;

        swap(a, b);

        for (int p = 0; p < n; p++) {

            int updated = envy[p];

            // Les deux personnes échangées ont changé de chambre.
            // Leur compteur d'envie doit être entièrement recalculé.
            if (p == a || p == b) {

                updated = countEnvy(p);

            } else {

                // Actualise uniquement l'envie liée à la personne a.
                if (adjacent[p][a])
                    updated += prefers(p, rb) - prefers(p, ra);

                // Actualise uniquement l'envie liée à la personne b.
                if (adjacent[p][b])
                    updated += prefers(p, ra) - prefers(p, rb);
            }

            // Une personne qui n'était pas jalouse le devient.
            if (envy[p] == 0 && updated > 0)
                change++;

            // Une personne qui était jalouse ne l'est plus.
            if (envy[p] > 0 && updated == 0)
                change--;

            // Actualise le compteur uniquement si l'échange
            // doit être appliqué définitivement.
            if (apply)
                envy[p] = updated;
        }

        // Annule l'échange lorsqu'il s'agit d'une simulation.
        if (!apply)
            swap(a, b);

        return change;
    }

    /**
     * Améliore l'affectation courante par recherche locale.
     *
     * À chaque itération, tous les échanges possibles entre
     * deux personnes sont évalués.
     *
     * L'échange qui réduit le plus le nombre de personnes
     * jalouses est ensuite sélectionné et appliqué.
     *
     * La recherche s'arrête lorsque plus aucun échange ne
     * permet d'améliorer l'affectation ou lorsque le coût
     * atteint zéro.
     *
     * @return coût de l'affectation obtenue
     */
    private int descend() {

        int cost = cost();

        while (cost > 0) {

            int bestDelta = 0;
            int bestA = -1;
            int bestB = -1;

            // Évalue toutes les paires de personnes possibles.
            for (int a = 0; a < n; a++) {

                for (int b = a + 1; b < n; b++) {

                    int d = delta(a, b, false);

                    // Mémorise l'échange le plus améliorant.
                    if (d < bestDelta) {
                        bestDelta = d;
                        bestA = a;
                        bestB = b;
                    }
                }
            }

            // Aucun échange améliorant n'a été trouvé.
            if (bestA == -1)
                break;

            // Applique le meilleur échange et actualise le coût.
            cost += delta(bestA, bestB, true);
        }

        return cost;
    }

    /**
     * Mélange aléatoirement les chambres attribuées en utilisant
     * l'algorithme de Fisher-Yates.
     *
     * Permet de démarrer une nouvelle recherche locale à partir
     * d'une affectation différente, tout en préservant l'unicité
     * des chambres dans une affectation initialement valide.
     */
    private void shuffle() {

        for (int i = n - 1; i > 0; i--)
            swap(i, random.nextInt(i + 1));
    }

    /**
     * Actualise l'état d'occupation des chambres après
     * l'application de la meilleure affectation.
     *
     * Toutes les chambres disponibles sont d'abord libérées,
     * puis les chambres attribuées aux personnes sont marquées
     * comme occupées.
     *
     * @param persons tableau des personnes après optimisation
     */
    private void updateRoomOccupancy(Person[] persons) {

        for (Room room : rooms) {
            room.setOccupied(false);
        }

        for (Person person : persons) {

            Room assignedRoom = person.getAssignedRoom();

            if (assignedRoom != null) {
                assignedRoom.setOccupied(true);
            }
        }
    }
}