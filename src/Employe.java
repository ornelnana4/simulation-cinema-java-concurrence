/**
 * Employé du cinéma : THREAD.
 *
 * Au départ, la salle est fermée (CLOSED). L'employé attend un peu, puis répète en boucle,
 * tant qu'il reste des clients qui n'ont pas vu le film :
 *  1. ouvrir la salle                     (OPEN, 3 s)
 *  2. lancer la projection                (PROJECTING, 5 s)
 *  3. attendre la sortie des spectateurs  (EXITING)
 *  4. nettoyer la salle                   (CLEANING, 2 s)
 * puis il ferme la salle et se termine.
 *
 * Les Thread.sleep() sont faits EN DEHORS des méthodes synchronized de la salle :
 * sinon l'employé garderait le verrou et aucun client ne pourrait entrer.
 */
public class Employe extends Thread {

    private static final int DELAI_AVANT_OUVERTURE = 2000;
    private static final int DUREE_OUVERTURE = 3000;
    private static final int DUREE_PROJECTION = 5000;
    private static final int DUREE_NETTOYAGE = 2000;

    private final Salle salle;

    public Employe(Salle salle) {
        super("Employe");
        this.salle = salle;
    }

    @Override
    public void run() {
        try {
            // Au départ, la salle est fermée (CLOSED) : l'employé prépare la première séance.
            // Pendant ce temps, les clients arrivent et achètent leur billet, mais ne peuvent pas entrer.
            System.out.println("[CLOSED] La salle est fermee, l'employe prepare la premiere seance.");
            Thread.sleep(DELAI_AVANT_OUVERTURE);

            while (salle.getClientsRestants() > 0) {

                // 1. Ouverture : les clients munis d'un billet peuvent entrer.
                salle.ouvrirSalle();
                Thread.sleep(DUREE_OUVERTURE);

                // 2. Projection : personne n'entre ni ne sort.
                salle.demarrerProjection();
                Thread.sleep(DUREE_PROJECTION);

                // 3. Fin du film : on attend que tous les spectateurs soient sortis.
                salle.terminerProjection();
                salle.attendreSalleVide();

                // 4. Nettoyage de la salle vide.
                Thread.sleep(DUREE_NETTOYAGE);
                salle.terminerNettoyage();
            }

            salle.fermerSalle();
            System.out.println("Tous les clients ont vu le film, l'employe termine sa journee.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("L'employe a ete interrompu.");
        }
    }
}