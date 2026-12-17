package controller;

import model.CarteTicket;
import model.Joueur;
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

    public void piocherTicketInitial(){
        for ( Joueur j : partie.getJoueurs()){
            vue.getPanneauMain().afficherJoueur(j);
            List<CarteTicket> tickets = new ArrayList<>(j.getTicketsEnAttente());

            List<CarteTicket> choisis = vue.getPanneauPioches().afficherChoixTicket(tickets, Partie.MIN_TICKETS_INITIAUX);
            validerTicketsInitiaux(j, choisis);

        }
        
    }

    public List<CarteTicket> piocherTicket(){
        List<CarteTicket> tickets = new ArrayList<>(partie.piocherTickets());
        List<CarteTicket> choisis = vue.getPanneauPioches().afficherChoixTicket(tickets, Partie.MIN_TICKETS_EN_COURS);
        validerTicketsEnCours(choisis);
        return tickets;
    }

    public void validerTicketsEnCours(List<CarteTicket> choisis){
        partie.validerTicketsEnCours(choisis);
        vue.rafraichir();
    }

    public void validerTicketsInitiaux(Joueur j, List<CarteTicket> choisis){
        partie.validerTicketsInitiaux(j, choisis);
        vue.rafraichir();
    }
}
