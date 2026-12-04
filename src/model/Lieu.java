package model;
public class Lieu {
    private final String nom;
    private final Campus campus;
    private final int coordX;
    private final int coordY;

    public Lieu(String n, Campus c, int x, int y){
        nom = n;
        campus = c;
        coordX = x;
        coordY = y;
    }

    public String getNom(){
        return nom;
    }

    public Campus getCampus(){
        return campus;
    }

    public int getX(){
        return coordX;
    }

    public int getY(){
        return coordY;
    }

    @Override 
    public String toString(){
        return nom + ", (" + campus + ")";
    }
}   
