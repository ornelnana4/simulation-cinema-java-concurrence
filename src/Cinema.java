/**
 * Programme principal : le cinéma.
 *
 * Il est composé d'une billetterie et d'une salle de projection (objets partagés).
 * Il crée et démarre l'employé et les clients (threads), puis attend leur fin.
 *
 * Paramètres optionnels : java Cinema [nombreSieges] [nombreBillets] [nombreClients]
 * Par défaut : 5 sièges, 10 billets (multiple du nombre de sièges), 13 clients.
 */
public class Cinema {

    private static final int NB_SIEGES_DEFAUT = 5;
    private static final int NB_BILLETS_DEFAUT = 10;
    private static final int NB_CLIENTS_DEFAUT = 13;

    public static void main(String[] args) {
        int nombreSieges = args.length > 0 ? Integer.parseInt(args[0]) : NB_SIEGES_DEFAUT;
        int nombreBillets = args.length > 1 ? Integer.parseInt(args[1]) : NB_BILLETS_DEFAUT;
        int nombreClients = args.length > 2 ? Integer.parseInt(args[2]) : NB_CLIENTS_DEFAUT;

        System.out.println("Ouverture du cinema : " + nombreSieges + " sieges, "
                + nombreBillets + " billets, " + nombreClients + " clients.");

        // Objets partagés.
        Billeterie billeterie = new Billeterie(nombreBillets);

        // Seuls les clients qui obtiendront un billet viendront dans la salle :
        // c'est le nombre de clients que l'employé doit attendre.
        int clientsAvecBillet = Math.min(nombreClients, nombreBillets);
        Salle salle = new Salle(nombreSieges, clientsAvecBillet);

        // Thread employé.
        Employe employe = new Employe(salle);
        employe.start();

        // Threads clients.
        Client[] clients = new Client[nombreClients];
        for (int i = 0; i < nombreClients; i++) {
            clients[i] = new Client(salle, billeterie, i + 1);
            clients[i].start();
        }

        // Attendre la fin de tous les threads.
        try {
            for (Client client : clients) {
                client.join();
            }
            employe.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Le programme principal a ete interrompu.");
            return;
        }

        System.out.println("Le cinema a termine son activite.");
    }
}
