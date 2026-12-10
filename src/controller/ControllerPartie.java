package controller;

import model.Partie;
import view.FenetrePrincipale;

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
}
