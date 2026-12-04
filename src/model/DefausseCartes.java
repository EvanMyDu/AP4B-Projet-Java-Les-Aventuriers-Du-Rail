package model;
import java.util.List;
import java.util.ArrayList;
public class DefausseCartes {
    private final List<CarteTransport> carteDefaussees = new ArrayList<>();

    public void ajouterCarte(CarteTransport carte){
        carteDefaussees.add(carte);
    }

    public void ajouterCartes(List<CarteTransport> cartes){
        for (CarteTransport carte : cartes){
            carteDefaussees.add(carte);
        }
    }

    public List<CarteTransport> viderDefausse(){
        List<CarteTransport> r = new ArrayList<>(carteDefaussees);
        carteDefaussees.clear();
        return r;
    }

    public int getNbCartes(){
        return carteDefaussees.size();
    }
}   
