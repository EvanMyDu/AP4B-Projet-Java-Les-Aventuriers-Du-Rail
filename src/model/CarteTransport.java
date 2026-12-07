package model;

/**
 * Représente une carte de transport (équivalent des cartes Wagon / Locomotive).
 */
public class CarteTransport extends Carte {

    private final TypeTransport typeTransport;

    public CarteTransport(TypeTransport typeTransport) {
        super();
        if (typeTransport == null || typeTransport == TypeTransport.NEUTRE) {
            throw new IllegalArgumentException("Une carte transport doit avoir un type valide (hors NEUTRE).");
        }
        this.typeTransport = typeTransport;
    }

    public TypeTransport getTypeTransport() {
        return typeTransport;
    }

    public boolean estJoker() {
        return typeTransport == TypeTransport.JOKER;
    }

    @Override
    public String toString() {
        return "CarteTransport #" + getId() + " [" + typeTransport + "]";
    }
}
