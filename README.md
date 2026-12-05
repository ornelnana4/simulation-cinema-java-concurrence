# Simulation d'un cinéma - TP3 CSR (M1 MIAGE)

Simulation concurrente en Java d'un cinéma composé d'une **billetterie** et d'une **salle de projection**.
Des **clients** (threads) achètent un billet puis regardent le film. Un **employé** (thread) gère le cycle de la salle.

## Lancer le programme

Prérequis : JDK 17 ou plus récent (`java -version`).

Depuis le dossier qui contient `src` :
```powershell
javac -encoding UTF-8 -d out src\*.java
java -cp out Cinema
```

Avec d'autres paramètres (sièges, billets, clients) :
```powershell
java -cp out Cinema 3 9 12
```

Par défaut : **5 sièges, 10 billets, 13 clients**. La simulation dure alors environ 22 secondes.

## Structure du projet

```
src/
├── Cinema.java       programme principal (méthode main) : crée et lance tout
├── Client.java       thread client
├── Employe.java      thread employé
├── Billeterie.java   objet partagé : vente des billets
├── Salle.java        objet partagé : état de la salle et spectateurs
└── EtatSalle.java    énumération des états de la salle
```

## Threads et objets partagés

| Classe | Nature | Rôle |
|---|---|---|
| `Cinema` | programme principal | Crée la billetterie, la salle, l'employé et les clients, les démarre puis attend leur fin (`join`) |
| `Client` | thread | Arrive à un moment aléatoire, achète un billet ou rentre chez lui, entre dans la salle, regarde le film, sort |
| `Employe` | thread | Ouvre la salle (3 s), lance le film (5 s), attend la sortie, nettoie (2 s), et recommence tant qu'il reste des clients |
| `Billeterie` | objet partagé | Vend un billet à la fois, dans la limite du stock |
| `Salle` | objet partagé (moniteur) | Garde l'état et le nombre de spectateurs, et bloque les threads tant qu'ils ne peuvent pas avancer |
| `EtatSalle` | énumération | `CLOSED`, `OPEN`, `PROJECTING`, `EXITING`, `CLEANING` |

## Cycle de la salle

```
CLOSED → OPEN → PROJECTING → EXITING → CLEANING → OPEN → … → CLOSED
          3 s       5 s      (sortie)     2 s
```

- La salle est **initialement CLOSED**. L'employé attend 2 secondes avant la première ouverture : pendant ce temps, les clients achètent leur billet mais ne peuvent pas entrer.
- Après le nettoyage, la salle repasse directement à **OPEN** pour la séance suivante.
- Quand tous les clients munis d'un billet ont vu le film, l'employé remet la salle à **CLOSED** et se termine.

## Problèmes de synchronisation et solutions

| Problème | Solution |
|---|---|
| Deux clients achètent le dernier billet en même temps | `acheterBillet()` est `synchronized` : un seul client à la fois au guichet |
| Plus de spectateurs que de sièges | La vérification de la place libre et `spectateursPresents++` se font dans la même méthode `synchronized` |
| Entrer seulement en OPEN, sortir seulement en EXITING | `wait()` dans une boucle `while` sur l'état, et `notifyAll()` à chaque changement d'état |
| Client qui ne trouve pas de place | Il reste bloqué dans `entrer()` jusqu'à la prochaine ouverture (séance suivante) |
| Nettoyer seulement quand la salle est vide | L'employé attend `spectateursPresents == 0` avant de passer en CLEANING |
| Savoir quand l'employé doit s'arrêter | Compteur `clientsRestants`, décrémenté dans `sortir()` en même temps que la sortie du client |
| L'employé bloquerait la salle pendant ses pauses | Les `Thread.sleep()` de l'employé sont faits **en dehors** des méthodes `synchronized` |

## Choix de conception

- **Moniteurs Java** (`synchronized`, `wait()`, `notifyAll()`) : c'est l'outil le plus simple pour protéger des compteurs et attendre un changement d'état.
- **`wait()` toujours dans un `while`** : un thread réveillé revérifie sa condition, car la situation a pu changer entre le `notifyAll()` et sa reprise.
- **`notifyAll()` plutôt que `notify()`** : plusieurs threads attendent des conditions différentes (les clients attendent OPEN ou EXITING, l'employé attend la salle vide). Il faut tous les réveiller pour que chacun revérifie sa propre condition.
- **Pas de cycle de dépendances** : les threads connaissent les objets partagés, mais pas l'inverse. Les méthodes reçoivent le **nom** du client (`String`), et non l'objet `Client`.
- **`clientsRestants = min(clients, billets)`** : un client sans billet ne vient jamais dans la salle, l'employé n'a donc pas à l'attendre.
- **Arrivées aléatoires** des clients : l'ordre de passage à la billetterie est « anarchique », comme demandé dans l'énoncé.

## Exemple d'exécution (début)

```
Ouverture du cinema : 5 sieges, 10 billets, 13 clients.
[CLOSED] La salle est fermee, l'employe prepare la premiere seance.
Client-12 arrive au cinema.
Client-12 achete un billet (billets restants : 9).
Client-8 arrive au cinema.
Client-8 achete un billet (billets restants : 8).
...
[OPEN] Seance 1 : la salle est ouverte, les spectateurs peuvent entrer.
Client-12 entre dans la salle (1/5).
Client-8 entre dans la salle (2/5).
...
[PROJECTING] Le film commence (5 spectateur(s)).
[EXITING] Fin du film, les spectateurs peuvent sortir.
...
[CLOSED] Tous les clients ont vu le film : la salle est fermee.
Le cinema a termine son activite.
```
