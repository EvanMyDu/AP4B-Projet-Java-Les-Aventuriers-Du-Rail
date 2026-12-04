package model;
import java.util.List;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Set;
import java.util.HashSet;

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
    public boolean verifierAccomplissement(List<Liaison> liaisons){
        if(liaisons == null || liaisons.isEmpty()) {
            this.estComplete = false;
            return this.estComplete;
        }

        if (this.lieuDepart.equals(this.lieuArrivee)) {
            this.estComplete = true;
            return this.estComplete;
        }


        Queue<Lieu> fileAExplorer = new ArrayDeque<>();
        Set<Lieu> lieuxVisites = new HashSet<>();

        fileAExplorer.add(this.lieuDepart);
        lieuxVisites.add(this.lieuDepart);

        while(!fileAExplorer.isEmpty()) {
            Lieu lieuActuel = fileAExplorer.poll();

            if (lieuActuel.equals(this.lieuArrivee)) {
                this.estComplete = true;
                return this.estComplete;
            }

            for (Liaison liaison : liaisons) {
                if (liaison.relie(lieuActuel)) {
                    Lieu voisin = liaison.getAutreExtremite(lieuActuel);
                    
                    if (voisin.equals(this.lieuArrivee)) {
                        this.estComplete = true;
                        return this.estComplete;
                    }
                    
                    if (!lieuxVisites.contains(voisin)) {
                        lieuxVisites.add(voisin);
                        fileAExplorer.add(voisin);
                    }
                }
            }
        }
        return this.estComplete;
    }


    @Override 
    public void afficherInfos(){
        System.out.println("Le ticket vaut " + points + " points\nLieu de départ : " + lieuDepart + "\nLieu d'arrivée : " + lieuArrivee);
    }

}
