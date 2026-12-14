package controller;

import model.CarteTicket;
import model.Partie;
import view.FenetrePrincipale;

import java.util.ArrayList;
import java.util.List;

public class ControllerPartie {
    private final Partie partie;
    private FenetrePrincipale vue;

    public ControllerPartie(Partie partie){
        this.partie  = partie;
    }

    public void setVue(FenetrePrincipale vue){
        this.vue = vue;
    }

    public void piocherCarteAveugle(){
        if (!partie.piocherCarteAveugle()){
            System.out.println("Action Impossible");
        }
        vue.rafraichir();
        
    }


    public void piocherCarteVisible(int index){
        if (!partie.piocherCarteVisible(index)){
            System.out.println("Action Impossible");
        }
        vue.rafraichir();
    }

    public List<CarteTicket> piocherTicket(){
        List<CarteTicket> tickets = new ArrayList<>(partie.piocherTickets());
        return tickets;
    }

    public void validerTicketsEnCours(List<CarteTicket> choisis){
        partie.validerTicketsEnCours(choisis);
    }
}
