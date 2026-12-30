# README – Projet d'attribution de chambres

## 1. Exécution du programme

Pour exécuter le programme, il faut lancer la classe `App`, qui contient la méthode `main()`.

Cette classe permet de démarrer le programme selon le mode choisi :

- **Sans argument :** le programme démarre en mode manuel. L'utilisateur peut saisir les personnes, les chambres, les relations et les préférences directement dans le terminal.
- **Avec un argument :** le programme démarre en mode fichier. L'argument correspond au chemin du fichier d'entrée contenant les informations du groupe.

Le fichier d'entrée doit respecter le format demandé, avec les déclarations des personnes, des chambres, des relations et des préférences, dans cet ordre.

## 2. Algorithmes de résolution

Deux méthodes d'attribution des chambres ont été implémentées.

### 2.1. Algorithme initial : méthode gloutonne

Le premier algorithme parcourt les personnes dans l'ordre du tableau et attribue à chacune sa chambre préférée parmi celles qui sont encore disponibles.

Il s'agit d'une méthode gloutonne : chaque personne reçoit la meilleure chambre disponible au moment où elle est traitée, sans tenir compte des conséquences de ce choix sur les attributions suivantes.

Cette méthode est simple et rapide, mais elle ne garantit pas de minimiser le nombre de personnes jalouses.

### 2.2. Algorithme amélioré : recherche locale par échanges

Une deuxième méthode a été implémentée afin d'améliorer l'attribution initiale et de réduire le nombre de personnes jalouses.

Elle repose sur une recherche locale par échanges de chambres. Au lieu d'explorer toutes les attributions possibles, l'algorithme part d'une attribution existante et cherche à l'améliorer progressivement.

Pour cela, l'algorithme :

- Part d'une attribution initiale des chambres.
- Parcourt les paires de personnes qui ont une relation de conflit.
- Essaie d'échanger les chambres attribuées à ces deux personnes.
- Calcule la variation du nombre de personnes jalouses que provoquerait cet échange.
- Conserve l'échange uniquement s'il permet de réduire le nombre de personnes jalouses.
- Répète cette recherche jusqu'à ce qu'aucun échange améliorant ne soit trouvé.

Afin d'essayer différentes configurations de départ, l'algorithme effectue plusieurs recherches locales. Il conserve finalement la meilleure attribution obtenue parmi les différentes tentatives.

Cette approche permet d'améliorer l'attribution gloutonne sans avoir à tester toutes les combinaisons possibles. Cependant, elle ne garantit pas de trouver la solution optimale : l'algorithme peut atteindre une situation dans laquelle aucun échange ne permet d'améliorer le résultat, même s'il existe une meilleure attribution.

## 3. Fonctionnalités implémentées

Les fonctionnalités suivantes ont été réalisées :

- Lecture du fichier d'entrée.
- Vérification de la syntaxe des déclarations et de la présence du point final.
- Vérification de l'ordre des différentes déclarations.
- Vérification de la validité des noms et de l'absence de doublons.
- Vérification de l'existence des personnes et des chambres utilisées dans les relations et les préférences.
- Vérification de la cohérence entre le nombre de personnes et le nombre de chambres.
- Construction des objets `Person` et `Room`.
- Représentation des relations entre les personnes à l'aide d'un graphe.
- Enregistrement des préférences de chaque personne.
- Attribution initiale des chambres avec l'algorithme glouton.
- Amélioration de l'attribution avec l'algorithme de recherche locale par échanges.
- Détection des personnes jalouses et calcul de leur nombre.
- Affichage des affectations et de leur coût.
- Sauvegarde des résultats dans un fichier distinct, en conservant le contenu du fichier d'entrée et en ajoutant les affectations sous la forme `affectation(personne,chambre).`.

## 4. Fonctionnalités manquantes ou limitations

L'algorithme de recherche locale ne garantit pas de trouver une attribution optimale. Comme il accepte uniquement les échanges qui diminuent le nombre de personnes jalouses, il peut s'arrêter sur un minimum local.

Par ailleurs, même si plusieurs recherches sont effectuées avec des configurations de départ différentes, cela ne garantit pas que toutes les solutions possibles seront explorées.

L'algorithme cherche uniquement à minimiser le nombre de personnes jalouses. Il ne cherche pas à départager les solutions ayant le même nombre de personnes jalouses selon d'autres critères, comme la satisfaction globale des préférences.

Enfin, le nombre de recherches et le nombre d'échanges testés peuvent influencer le temps d'exécution lorsque le groupe devient plus important.
