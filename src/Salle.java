/**
 * Salle de projection : OBJET PARTAGÉ entre l'employé et les clients.
 *
 * C'est un moniteur Java : toutes les méthodes publiques sont synchronized
 * (un seul thread à la fois manipule l'état de la salle), et les threads
 * qui ne peuvent pas avancer attendent avec wait() jusqu'à ce qu'un autre
 * thread change la situation et les réveille avec notifyAll().
 *
 * Chaque wait() est dans une boucle while : un thread réveillé
 * doit revérifier sa condition avant de continuer.
 *
 * Invariant : 0 <= spectateursPresents <= nombreSieges
 */
public class Salle {

    private EtatSalle etat;

    /** Capacité de la salle. */
    private final int nombreSieges;

    /** Nombre de spectateurs actuellement assis dans la salle. */
    private int spectateursPresents;

    /** Nombre de clients munis d'un billet qui n'ont pas encore vu le film. */
    private int clientsRestants;

    /** Numéro de la séance en cours (pour l'affichage). */
    private int numeroSeance;

    public Salle(int nombreSieges, int clientsRestants) {
        this.nombreSieges = nombreSieges;
        this.clientsRestants = clientsRestants;
        this.spectateursPresents = 0;
        this.numeroSeance = 0;
        this.etat = EtatSalle.CLOSED;
    }

    // ===================== Méthodes appelées par les CLIENTS =====================

    /**
     * Le client attend de pouvoir entrer (salle OPEN et siège libre), puis s'assoit.
     * Si la salle est pleine, il reste bloqué jusqu'à la séance suivante.
     */
    public synchronized void entrer(String nomClient) throws InterruptedException {
        while (etat != EtatSalle.OPEN || spectateursPresents >= nombreSieges) {
            if (etat == EtatSalle.OPEN) {
                System.out.println(nomClient + " : salle pleine, attend la seance suivante.");
            }
            wait();
        }
        spectateursPresents++;
        System.out.println(nomClient + " entre dans la salle (" + spectateursPresents + "/" + nombreSieges + ").");
    }

    /**
     * Le client attend la fin du film (état EXITING), puis sort.
     * Sa sortie et le fait qu'il a vu le film sont comptés en une seule opération.
     */
    public synchronized void sortir(String nomClient) throws InterruptedException {
        while (etat != EtatSalle.EXITING) {
            wait();
        }
        spectateursPresents--;
        clientsRestants--;
        System.out.println(nomClient + " sort de la salle (spectateurs restants : " + spectateursPresents
                + ", clients qui n'ont pas encore vu le film : " + clientsRestants + ").");
        // Réveille l'employé qui attend que la salle soit vide.
        notifyAll();
    }

    // ===================== Méthodes appelées par l'EMPLOYÉ =====================

    public synchronized int getClientsRestants() {
        return clientsRestants;
    }

    /** Ouvre la salle : les clients munis d'un billet peuvent entrer. */
    public synchronized void ouvrirSalle() {
        numeroSeance++;
        changerEtat(EtatSalle.OPEN, "Seance " + numeroSeance + " : la salle est ouverte, les spectateurs peuvent entrer.");
    }

    /** Lance le film : plus personne ne peut entrer ni sortir. */
    public synchronized void demarrerProjection() {
        changerEtat(EtatSalle.PROJECTING, "Le film commence (" + spectateursPresents + " spectateur(s)).");
    }

    /** Fin du film : les spectateurs peuvent sortir. */
    public synchronized void terminerProjection() {
        changerEtat(EtatSalle.EXITING, "Fin du film, les spectateurs peuvent sortir.");
    }

    /** L'employé attend que la salle soit vide, puis la nettoie. */
    public synchronized void attendreSalleVide() throws InterruptedException {
        while (spectateursPresents > 0) {
            wait();
        }
        changerEtat(EtatSalle.CLEANING, "La salle est vide, l'employe la nettoie.");
    }

    /** Fin du nettoyage : la salle est prête pour une nouvelle séance. */
    public synchronized void terminerNettoyage() {
        System.out.println("Nettoyage termine, la salle est prete.");
    }

    /** Fin de la simulation : la salle est fermée définitivement. */
    public synchronized void fermerSalle() {
        changerEtat(EtatSalle.CLOSED, "Tous les clients ont vu le film : la salle est fermee.");
    }

    // ===================== Méthode interne =====================

    /**
     * Change l'état de la salle et réveille tous les threads en attente,
     * pour qu'ils revérifient leur condition avec ce nouvel état.
     */
    private void changerEtat(EtatSalle nouvelEtat, String message) {
        etat = nouvelEtat;
        System.out.println("[" + nouvelEtat + "] " + message);
        notifyAll();
    }
}
