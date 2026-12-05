import java.util.concurrent.ThreadLocalRandom;

/**
 * Client du cinéma : THREAD.
 *
 *  1. arrive au cinéma après un délai aléatoire ;
 *  2. essaie d'acheter un billet ; s'il n'y en a plus, il rentre chez lui ;
 *  3. attend de pouvoir entrer dans la salle (état OPEN et siège libre) ;
 *  4. reste jusqu'à la fin du film, puis sort (état EXITING).
 */
public class Client extends Thread {

    /** Délai d'arrivée maximal au cinéma (en ms), pour un ordre d'arrivée aléatoire. */
    private static final int ARRIVEE_MAX = 4000;

    private final Salle salle;
    private final Billeterie billeterie;
    private final int id;

    public Client(Salle salle, Billeterie billeterie, int id) {
        super("Client-" + id);
        this.salle = salle;
        this.billeterie = billeterie;
        this.id = id;
    }

    @Override
    public void run() {
        try {
            // 1. Arrivée au cinéma à un moment aléatoire.
            Thread.sleep(ThreadLocalRandom.current().nextInt(ARRIVEE_MAX));
            System.out.println(getName() + " arrive au cinema.");

            // 2. Achat du billet.
            if (!billeterie.acheterBillet(getName())) {
                System.out.println(getName() + " rentre chez lui.");
                return;
            }

            // 3. Entrée dans la salle (bloquant tant que ce n'est pas possible).
            salle.entrer(getName());

            // 4. Le client regarde le film, puis sort quand c'est autorisé.
            salle.sortir(getName());

            System.out.println(getName() + " a vu le film et quitte le cinema.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(getName() + " a ete interrompu.");
        }
    }

    public int getIdClient() {
        return id;
    }
}
