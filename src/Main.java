import model.*;
import view.*;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("Bienvenue dans Les Aventuriers du Rail !");

        // Le programme commence ici.


        CarteTransport c1 = new CarteTransport(TypeTransport.BUS);
        CarteTransport c2 = new CarteTransport(TypeTransport.MARCHE);
        CarteTransport c3 = new CarteTransport(TypeTransport.NAVETTE);
        CarteTransport c4 = new CarteTransport(TypeTransport.JOKER);
        CarteTransport c5 = new CarteTransport(TypeTransport.VELO);

        c1.afficherInfos();

        Lieu titan = new Lieu("Plateforme Titan", Campus.SEVENANS, 0, 0);
        Lieu bureau = new Lieu("Bureau de Nicolas Goat", Campus.BELFORT, 0, 0);
        Lieu chateauMontbe = new Lieu("Château de Montbéliard", Campus.MONTBELIARD, 0, 0);


        CarteTicket t1 = new CarteTicket(5, titan, bureau);
        CarteTicket t2 = new CarteTicket(5, titan, chateauMontbe);
        CarteTicket t3 = new CarteTicket(5, chateauMontbe, bureau);

        ArrayList<CarteTransport> liste = new ArrayList<>();
        liste.add(c1);
        liste.add(c2);
        liste.add(c3);
        liste.add(c4);
        liste.add(c5);

        ArrayList<CarteTicket> liste2 = new ArrayList<>();
        liste2.add(t1);
        liste2.add(t2);
        liste2.add(t3);



        DefausseCartes defausse = new DefausseCartes();
        PiocheCartes piocheTransport = new PiocheCartes(defausse, liste);
        PiocheTickets piocheTicket = new PiocheTickets(liste2);


        // --- Tests PiocheCartes ---
        System.out.println("\nCartes dans la pioche : " + piocheTransport.getNbCartesRestantes()); // 5

        piocheTransport.remplacerVisibles();
        System.out.println("Cartes visibles : " + piocheTransport.getCartesVisibles().size());     // 5
        System.out.println("Restantes : " + piocheTransport.getNbCartesRestantes());               // 0

        CarteTransport prise = piocheTransport.piocherVisible(1);
        System.out.println("Carte prise : " + prise.getType());
        System.out.println("Visibles après : " + piocheTransport.getCartesVisibles().size());     // 4 (rien pour remplacer)

        // --- Test recyclage ---
        defausse.ajouterCarte(prise);
        System.out.println("Défausse : " + defausse.getNbCartes());                               // 1
        piocheTransport.remplacerVisibles();                                                      // recycle la défausse
        System.out.println("Visibles après recyclage : " + piocheTransport.getCartesVisibles().size()); // 5
        System.out.println("Défausse : " + defausse.getNbCartes());                               // 0

        // --- Tests PiocheTickets ---
        List<CarteTicket> tirés = piocheTicket.piocherTroisTickets();
        System.out.println("\nTickets piochés : " + tirés.size());                                 // 3
        System.out.println("Tickets restants : " + piocheTicket.getNbCartesRestantes());           // 0

        piocheTicket.remettreSousLaPioche(tirés);
        System.out.println("Après remise : " + piocheTicket.getNbCartesRestantes());

        SwingUtilities.invokeLater(() -> new FenetrePrincipale().setVisible(true));
    }
}