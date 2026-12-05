/**
 * Billetterie du cinéma : OBJET PARTAGÉ entre tous les clients.
 *
 * Problème : plusieurs clients peuvent se présenter en même temps. Sans protection,
 * deux clients pourraient lire "il reste 1 billet" au même moment et repartir
 * tous les deux avec un billet.
 *
 * Solution : acheterBillet() est synchronized. Un seul client à la fois exécute
 * la vente, donc la billetterie ne délivre qu'un seul ticket à la fois,
 * et jamais plus que le stock.
 */
public class Billeterie {

    /** Durée simulée d'une vente (la billetterie est occupée pendant ce temps). */
    private static final int DUREE_VENTE = 200;

    /** Nombre de billets encore en vente. */
    private int billetsDisponibles;

    public Billeterie(int nombreBillets) {
        this.billetsDisponibles = nombreBillets;
    }

    public synchronized int getBilletsDisponibles() {
        return billetsDisponibles;
    }

    /**
     * Tente d'acheter un billet.
     *
     * @return true si le client a obtenu un billet, false s'il n'en reste plus
     */
    public synchronized boolean acheterBillet(String nomClient) throws InterruptedException {
        if (billetsDisponibles == 0) {
            System.out.println(nomClient + " : plus de billet disponible.");
            return false;
        }
        // On garde volontairement le verrou pendant la vente :
        // les autres clients attendent leur tour au guichet.
        Thread.sleep(DUREE_VENTE);
        billetsDisponibles--;
        System.out.println(nomClient + " achete un billet (billets restants : " + billetsDisponibles + ").");
        return true;
    }
}
