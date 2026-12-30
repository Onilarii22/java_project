package solver;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;

import graph.Graph;
import models.Person;
import models.Room;

/** Recherche locale avec calcul incrémental et redémarrages aléatoires. */
public final class Solver {
    private final int n;
    private final Room[] rooms;
    private final int[][] ranks;
    private final boolean[][] adjacent;
    private final int[] assignment, envy;
    private final Random random = new Random(42);

    /** Prépare les rangs, les relations et l'affectation de départ. */
    private Solver(Person[] persons, Graph graph) {
        n = persons.length;
        rooms = persons[0].getPreferences().clone();
        ranks = new int[n][n];
        adjacent = new boolean[n][n];
        assignment = new int[n];
        envy = new int[n];
        Map<Room, Integer> ids = new IdentityHashMap<>();
        for (int r = 0; r < n; r++)
            ids.put(rooms[r], r);
        for (int i = 0; i < n; i++) {
            for (int r = 0; r < n; r++)
                ranks[i][ids.get(persons[i].getPreferences()[r])] = r;
            assignment[i] = ids.get(persons[i].getAssignedRoom());
            for (int j = 0; j < n; j++)
                adjacent[i][j] = i != j && graph.hasEdge(persons[i], persons[j]);
        }
    }

    /**
     * Optimise une affectation existante en explorant plusieurs minimums locaux.
     * 
     * @param persons personnes déjà affectées, avec préférences complètes et
     *                uniques
     * @param graph   graphe des relations symétriques du groupe
     * @return nombre de personnes jalouses dans la meilleure affectation
     */
    public static int solve(Person[] persons, Graph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Le graphe ne peut pas être null.");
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
        int[] best = s.assignment.clone();
        int bestCost = s.cost();
        for (int attempt = 0; attempt < 5 && bestCost > 0; attempt++) {
            if (attempt > 0)
                s.shuffle();
            int cost = s.descend();
            if (cost < bestCost) {
                bestCost = cost;
                best = s.assignment.clone();
            }
        }
        for (int i = 0; i < s.n; i++)
            persons[i].setAssignedRoom(s.rooms[best[i]]);

        s.updateRoomOccupancy(persons);
        return bestCost;
    }

    /** Renvoie 1 si p préfère la chambre r à sa chambre, sinon 0. */
    private int prefers(int p, int r) {
        return ranks[p][r] < ranks[p][assignment[p]] ? 1 : 0;
    }

    /** Compte les voisins enviés par une personne. */
    private int countEnvy(int p) {
        int count = 0;
        for (int j = 0; j < n; j++)
            if (adjacent[p][j])
                count += prefers(p, assignment[j]);
        return count;
    }

    /** Initialise les compteurs d'envie et renvoie le coût total. */
    private int cost() {
        int cost = 0;
        for (int p = 0; p < n; p++) {
            envy[p] = countEnvy(p);
            if (envy[p] > 0)
                cost++;
        }
        return cost;
    }

    /** Échange les indices des chambres de deux personnes. */
    private void swap(int a, int b) {
        int temp = assignment[a];
        assignment[a] = assignment[b];
        assignment[b] = temp;
    }

    /**
     * Simule un échange, ou l'applique si apply est vrai. Renvoie la variation du
     * coût.
     */
    private int delta(int a, int b, boolean apply) {
        int ra = assignment[a], rb = assignment[b], change = 0;
        swap(a, b);
        for (int p = 0; p < n; p++) {
            int updated = envy[p];
            if (p == a || p == b) {
                updated = countEnvy(p);
            } else {
                if (adjacent[p][a])
                    updated += prefers(p, rb) - prefers(p, ra);
                if (adjacent[p][b])
                    updated += prefers(p, ra) - prefers(p, rb);
            }
            if (envy[p] == 0 && updated > 0)
                change++;
            if (envy[p] > 0 && updated == 0)
                change--;
            if (apply)
                envy[p] = updated;
        }
        if (!apply)
            swap(a, b);
        return change;
    }

    /** Répète le meilleur échange améliorant jusqu'à un minimum local. */
    private int descend() {
        int cost = cost();
        while (cost > 0) {
            int bestDelta = 0, bestA = -1, bestB = -1;
            for (int a = 0; a < n; a++) {
                for (int b = a + 1; b < n; b++) {
                    int d = delta(a, b, false);
                    if (d < bestDelta) {
                        bestDelta = d;
                        bestA = a;
                        bestB = b;
                    }
                }
            }
            if (bestA == -1)
                break;
            cost += delta(bestA, bestB, true);
        }
        return cost;
    }

    /** Mélange les chambres en conservant une affectation sans doublons. */
    private void shuffle() {
        for (int i = n - 1; i > 0; i--)
            swap(i, random.nextInt(i + 1));
    }

    /* Mets à jour l'occupation des chambres. */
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
