package model;
public class CarteTransport extends Carte{
    private final TypeTransport typeTransport;

    public CarteTransport(TypeTransport type){
        typeTransport = type;   
    }

    public TypeTransport getType(){
        return typeTransport;
    }

    public boolean estJoker(){
        return (typeTransport == TypeTransport.JOKER);
    }

    @Override 
    public void afficherInfos(){
        System.out.println("Le type de transport de la carte est " + typeTransport + "\n Son ID : #" + getId());
    }

    public TypeTransport getTypeTransport() {
        return typeTransport;
    }
}
