/**
 * États possibles de la salle de projection.
 *
 * Cycle d'une séance (piloté par l'employé) :
 *   CLOSED -> OPEN -> PROJECTING -> EXITING -> CLEANING -> OPEN -> ... -> CLOSED
 *
 * - CLOSED     : état initial et état final (la salle n'est pas utilisée).
 * - OPEN       : les clients munis d'un billet peuvent entrer (dans la limite des sièges).
 * - PROJECTING : projection du film, personne ne peut entrer ni sortir.
 * - EXITING    : fin du film, les spectateurs sortent.
 * - CLEANING   : la salle est vide, l'employé la nettoie.
 */
public enum EtatSalle {
    CLOSED,
    OPEN,
    PROJECTING,
    EXITING,
    CLEANING
}
