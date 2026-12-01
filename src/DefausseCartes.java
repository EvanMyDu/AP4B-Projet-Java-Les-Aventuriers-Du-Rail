import java.util.ArrayList;
public class DefausseCartes {
    private final ArrayList<CarteTransport> carteDefaussees = new ArrayList<>();

    public void ajouterCarte(CarteTransport carte){
        carteDefaussees.add(carte);
    }

    public void ajouterCartes(ArrayList<CarteTransport> cartes){
        for (CarteTransport carte : cartes){
            carteDefaussees.add(carte);
        }
    }

    public ArrayList<CarteTransport> viderDefausse(){
        ArrayList<CarteTransport> r = new ArrayList<>(carteDefaussees);
        carteDefaussees.clear();
        return r;
    }

    public int getNbCartes(){
        return carteDefaussees.size();
    }
}   
