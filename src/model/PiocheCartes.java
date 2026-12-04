package model;
import java.util.ArrayList;
import java.util.List;

public class PiocheCartes extends Pioche<CarteTransport> {
    private final int NB_CARTES_VISIBLES = 5;
    private final int NB_CARTES_JOKER_VISIBLES = 3;
    private final List<CarteTransport> cartesVisibles = new ArrayList<>();
    private final DefausseCartes defausse;
    
    public PiocheCartes(DefausseCartes d){
        super();
        defausse = d;
    }

    public PiocheCartes(DefausseCartes d, List<CarteTransport> cartes){
        super(cartes);
        defausse = d;
    }

    public List<CarteTransport> getCartesVisibles(){
        return cartesVisibles;
    }
    public void recyclerDefausse(){
        listeCartes.addAll(defausse.viderDefausse());
        melanger();
    }

    public void remplacerVisible(int index){
        if ((!estVide() || defausse.getNbCartes() > 0)){
            cartesVisibles.add(Math.min(index, cartesVisibles.size()), piocherAveugle());
        }
        
    }


   public void remplacerVisibles(){
    while ( cartesVisibles.size() < NB_CARTES_VISIBLES && ((!estVide() || defausse.getNbCartes() > 0)) ){
        cartesVisibles.add(piocherAveugle());
    }
   }
   
   public CarteTransport piocherAveugle(){
        if (estVide()) recyclerDefausse();
        CarteTransport c = piocher();
        System.out.println("La carte piochée est " + c.getType());
        return c;
   }

    public CarteTransport piocherVisible(int index){
        CarteTransport c = cartesVisibles.remove(index);
        remplacerVisible(index);
        return c;
    }

    public void verifierEtRenouvelerSiTroisJokers(){
        int compteur;
        do{
        compteur = 0;
        for (CarteTransport carteVisible : cartesVisibles){
            if (carteVisible.estJoker()){
                compteur++;
            }
        }
        if (compteur >= NB_CARTES_JOKER_VISIBLES){
            defausse.ajouterCartes(cartesVisibles);
            cartesVisibles.clear();
            remplacerVisibles();
        }}while (compteur >= NB_CARTES_JOKER_VISIBLES);
    }
}
