package model;

/**
 * Représente l'état courant du tour du joueur actif (machine à états compatible MVC).
 */
public enum EtatTour {
    ATTENTE_ACTION,
    PIOCHE_DEUXIEME_CARTE,
    CHOIX_TICKET,
    PARTIE_TERMINEE
}
