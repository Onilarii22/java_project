# README – Projet d'attribution de chambres

## 1. Exécution du programme

Pour exécuter le programme, il faut lancer la classe `Main`, qui contient la méthode `main()`.

Cette classe permet de démarrer le programme, de récupérer le fichier d'entrée, de vérifier sa validité et de lancer l'algorithme d'attribution des chambres.

Le fichier d'entrée doit respecter le format demandé, avec les déclarations des personnes, des chambres, des relations et des préférences.

## 2. Algorithmes de résolution

Deux méthodes d'attribution des chambres ont été implémentées.

### 2.1. Algorithme initial

Le premier algorithme parcourt les personnes dans l'ordre du tableau et attribue à chacune sa chambre préférée parmi celles qui sont encore disponibles.

Il s'agit d'une méthode gloutonne : chaque personne reçoit la meilleure chambre disponible au moment où elle est traitée, sans tenir compte des conséquences de ce choix sur les attributions suivantes.

Cette méthode est simple et rapide, mais elle ne garantit pas de minimiser le nombre de personnes jalouses.

### 2.2. Algorithme amélioré : Backtracking

Une deuxième méthode a été implémentée afin de rechercher une attribution qui minimise le nombre de personnes jalouses.

Elle repose sur le principe du backtracking (retour sur trace). Contrairement à l'algorithme initial, elle ne prend pas une décision définitive pour chaque personne au fur et à mesure. Elle explore les différentes possibilités d'attribution.

Pour cela, l'algorithme :

- Essaie d'attribuer une chambre disponible à la première personne.
- Passe à la personne suivante et essaie à son tour les chambres encore disponibles.
- Continue jusqu'à ce que toutes les personnes aient reçu une chambre.
- Calcule alors le nombre de personnes jalouses pour cette attribution.
- Conserve l'attribution si elle donne un nombre de personnes jalouses inférieur à celui de la meilleure solution trouvée jusque-là.
- Revient en arrière pour essayer les autres possibilités.

Une fois toutes les possibilités explorées, l'algorithme applique l'attribution qui donne le plus petit nombre de personnes jalouses.

Cette approche est donc différente du fait d'exécuter plusieurs fois l'algorithme initial : elle construit et évalue directement plusieurs combinaisons d'affectations, sans se limiter aux résultats de la méthode gloutonne.

Elle permet de trouver une solution optimale parmi les attributions possibles, mais son temps d'exécution augmente rapidement avec le nombre de personnes. En effet, lorsque le nombre de personnes et de chambres est égal à n, le nombre d'attributions possibles est de n!.

## 3. Fonctionnalités implémentées

Les fonctionnalités suivantes ont été réalisées :

- Lecture du fichier d'entrée.
- Vérification de la syntaxe des déclarations et de la présence du point final.
- Vérification de l'ordre des différentes déclarations.
- Vérification de la validité des noms et de l'absence de doublons.
- Vérification de l'existence des personnes et des chambres utilisées dans les relations et les préférences.
- Construction des objets `Person` et `Room`.
- Représentation des relations entre les personnes à l'aide d'un graphe.
- Enregistrement des préférences de chaque personne.
- Attribution des chambres avec l'algorithme glouton initial.
- Attribution des chambres avec l'algorithme amélioré par backtracking.
- Détection des personnes jalouses et calcul de leur nombre.
- Sauvegarde des résultats dans un fichier distinct, en conservant le contenu du fichier d'entrée et en ajoutant les affectations sous la forme `affectation(personne,chambre).`.

## 4. Fonctionnalités manquantes ou limitations

L'algorithme par backtracking explore toutes les attributions possibles. Son principal inconvénient est donc son temps d'exécution, qui devient important lorsque le nombre de personnes augmente.

Par ailleurs, l'algorithme recherche une attribution qui minimise le nombre de personnes jalouses, mais ne cherche pas à départager les solutions ayant le même nombre de personnes jalouses selon d'autres critères, comme la satisfaction globale des préférences.

Aucune autre fonctionnalité manquante ou aucun autre problème particulier n'a été identifié dans les fonctionnalités implémentées.
