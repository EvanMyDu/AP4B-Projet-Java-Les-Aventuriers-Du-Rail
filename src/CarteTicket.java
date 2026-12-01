public class CarteTicket extends Carte {
    private final int points;
    private boolean estComplete;
    private final Lieu lieuDepart;
    private final Lieu lieuArrivee;


    public CarteTicket(int p, Lieu d, Lieu a){
        if (d == a){
            throw new IllegalArgumentException("Le lieu de départ ne peut pas être le même que le lieu d'arrivé");
        }
        points = p;
        estComplete = false;
        lieuArrivee = a;
        lieuDepart = d;
    }

    public Lieu getLieuDepart(){
        return lieuDepart;
    }

    public Lieu getLieuArrivee(){
        return lieuArrivee;
    }

    public int getPoints(){
        return points;
    }

    //public boolean verifierAccomplissement(ArrayList<Liaison>) Manque classe liaison

    @Override 

    public void afficherInfos(){
        System.out.println("Le ticket vaut " + points + " points\nLieu de départ : " + lieuDepart + "\nLieu d'arrivée : " + lieuArrivee);
    }

}
