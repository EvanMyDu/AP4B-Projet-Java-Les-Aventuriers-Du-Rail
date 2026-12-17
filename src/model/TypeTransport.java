package model;

/**
 * Représente les types de transport disponibles pour les cartes et les liaisons.
 * - NEUTRE : réservé aux liaisons grises (payables avec n'importe quel type uniforme + Jokers).
 * - JOKER  : réservé aux cartes locomotives/jokers (remplace n'importe quel type).
 */
public enum TypeTransport {
    BUS,
    VELO,
    TRAIN,
    VOITURE,
    MARCHE,
    NEUTRE,
    JOKER
}
