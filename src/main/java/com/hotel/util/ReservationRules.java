package com.hotel.util;

import com.hotel.beans.Chambre;
import com.hotel.beans.Client;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Règles métier des réservations (section 5.2 du cahier des charges). */
public final class ReservationRules {
    public static final Set<String> STATUTS_VALIDES =
            Set.of("CONFIRMEE", "EN_COURS", "TERMINEE", "ANNULEE");

    private ReservationRules() { }

    public static BigDecimal calculerMontantTotal(LocalDate dateArrivee, LocalDate dateDepart, BigDecimal prixParNuit) {
        if (dateArrivee == null || dateDepart == null || prixParNuit == null || !dateDepart.isAfter(dateArrivee)) {
            return BigDecimal.ZERO;
        }
        long nuits = ChronoUnit.DAYS.between(dateArrivee, dateDepart);
        return prixParNuit.multiply(BigDecimal.valueOf(nuits));
    }

    public static List<String> valider(Client client, Chambre chambre, LocalDate dateArrivee, LocalDate dateDepart,
                                       Integer nbPersonnes, String statut, LocalDate referenceToday,
                                       boolean checkArrivalNotPast, boolean hasOverlap) {
        List<String> erreurs = new ArrayList<>();

        if (client == null) {
            erreurs.add("Veuillez sélectionner un client valide.");
        }
        if (chambre == null) {
            erreurs.add("Veuillez sélectionner une chambre valide.");
        }
        if (dateArrivee == null) {
            erreurs.add("La date d'arrivée est obligatoire et doit être valide.");
        }
        if (dateDepart == null) {
            erreurs.add("La date de départ est obligatoire et doit être valide.");
        }
        if (statut == null || !STATUTS_VALIDES.contains(statut)) {
            erreurs.add("Le statut de la réservation est invalide.");
        }
        if (nbPersonnes == null || nbPersonnes < 1) {
            erreurs.add("Le nombre de personnes doit être au moins égal à 1.");
        }

        if (dateArrivee != null && checkArrivalNotPast && dateArrivee.isBefore(referenceToday)) {
            erreurs.add("La date d'arrivée ne peut pas être dans le passé.");
        }
        if (dateArrivee != null && dateDepart != null && !dateDepart.isAfter(dateArrivee)) {
            erreurs.add("La date de départ doit être strictement postérieure à la date d'arrivée.");
        }

        boolean activeOrCompleted = !"ANNULEE".equals(statut);
        if (chambre != null && activeOrCompleted) {
            if (chambre.isMaintenance()) {
                erreurs.add("Une chambre en maintenance ne peut pas être réservée.");
            }
            if (nbPersonnes != null && nbPersonnes > chambre.getCapacite()) {
                erreurs.add("Le nombre de personnes (" + nbPersonnes + ") dépasse la capacité de la chambre ("
                        + chambre.getCapacite() + ").");
            }
            if (hasOverlap) {
                erreurs.add("Cette chambre est déjà réservée sur des dates qui chevauchent la période demandée.");
            }
        }

        return erreurs;
    }
}
