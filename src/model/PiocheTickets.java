package model;
import java.util.ArrayList;
import java.util.List;

public class PiocheTickets extends Pioche<CarteTicket>{
    

    public PiocheTickets(){super();}

    public PiocheTickets(List<CarteTicket> tickets){super(tickets);}
    
    public List<CarteTicket> piocherTroisTickets(){
        List<CarteTicket> listeTickets = new ArrayList<>();
        int minimum = getNbCartesRestantes();
        for (int i = 0; i < Math.min(3, minimum); i++){
            listeTickets.add(piocher());
        }
        return listeTickets;
    }


    public void remettreSousLaPioche(List<CarteTicket> rejetes){
        listeCartes.addAll(rejetes);
    }

}
