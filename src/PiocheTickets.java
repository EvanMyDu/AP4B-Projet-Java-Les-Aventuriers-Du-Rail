import java.util.ArrayList;

public class PiocheTickets extends Pioche<CarteTicket>{
    

    public PiocheTickets(){super();}

    public PiocheTickets(ArrayList<CarteTicket> tickets){super(tickets);}
    
    public ArrayList<CarteTicket> piocherTroisTickets(){
        ArrayList<CarteTicket> listeTickets = new ArrayList<>();
        int minimum = getNbCartesRestantes();
        for (int i = 0; i < Math.min(3, minimum); i++){
            listeTickets.add(piocher());
        }
        return listeTickets;
    }


    public void remettreSousLaPioche(ArrayList<CarteTicket> rejetes){
        listeCartes.addAll(rejetes);
    }

}
