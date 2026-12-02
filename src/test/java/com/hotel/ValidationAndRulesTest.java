package com.hotel;

import com.hotel.beans.Chambre;
import com.hotel.beans.Client;
import com.hotel.util.PasswordUtil;
import com.hotel.util.ReservationRules;
import com.hotel.util.ValidationUtil;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ValidationAndRulesTest {

    @Test
    void passwordHashAndVerifyWork() {
        String hash = PasswordUtil.hash("admin123");
        assertNotNull(hash);
        assertTrue(PasswordUtil.verify("admin123", hash));
        assertFalse(PasswordUtil.verify("wrong", hash));
    }

    @Test
    void validationUtilChecksFormatsProperly() {
        assertTrue(ValidationUtil.isValidEmail("client.test@hotel.tn"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));

        assertTrue(ValidationUtil.isValidTelephone("+216 22 334 455"));
        assertFalse(ValidationUtil.isValidTelephone("123"));

        assertTrue(ValidationUtil.isValidCin("AB123456"));
        assertFalse(ValidationUtil.isValidCin("12"));

        assertEquals(LocalDate.of(2026, 12, 10), ValidationUtil.parseDate("2026-12-10"));
        assertNull(ValidationUtil.parseDate("10/12/2026"));
    }

    @Test
    void calculerMontantTotalMultipliesNightsByPrice() {
        BigDecimal total = ReservationRules.calculerMontantTotal(
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 14),
                new BigDecimal("150.00"));
        assertEquals(new BigDecimal("600.00"), total);
    }

    @Test
    void reservationRulesRejectInvalidDatesCapacityMaintenanceAndOverlap() {
        Client client = new Client("Ben Ali", "Sami", "sami@mail.tn", "+216 20 111 222", "AB123456");
        Chambre chambre = new Chambre("101", "DOUBLE", 2, new BigDecimal("180.00"), 1, "DISPONIBLE", null);
        LocalDate today = LocalDate.of(2026, 12, 2);

        // Date d'arrivée dans le passé
        List<String> pastErr = ReservationRules.valider(
                client, chambre, today.minusDays(1), today.plusDays(2), 2, "CONFIRMEE", today, true, false);
        assertTrue(pastErr.stream().anyMatch(m -> m.contains("passé")));

        // Date de départ <= date d'arrivée
        List<String> orderErr = ReservationRules.valider(
                client, chambre, today.plusDays(3), today.plusDays(3), 2, "CONFIRMEE", today, true, false);
        assertTrue(orderErr.stream().anyMatch(m -> m.contains("strictement postérieure")));

        // Capacité dépassée
        List<String> capErr = ReservationRules.valider(
                client, chambre, today.plusDays(1), today.plusDays(3), 4, "CONFIRMEE", today, true, false);
        assertTrue(capErr.stream().anyMatch(m -> m.contains("capacité")));

        // Chevauchement
        List<String> overlapErr = ReservationRules.valider(
                client, chambre, today.plusDays(1), today.plusDays(3), 2, "CONFIRMEE", today, true, true);
        assertTrue(overlapErr.stream().anyMatch(m -> m.contains("chevauchent")));

        // Chambre en maintenance
        chambre.setStatut("MAINTENANCE");
        List<String> maintErr = ReservationRules.valider(
                client, chambre, today.plusDays(1), today.plusDays(3), 2, "CONFIRMEE", today, true, false);
        assertTrue(maintErr.stream().anyMatch(m -> m.contains("maintenance")));

        // Cas valide
        chambre.setStatut("DISPONIBLE");
        List<String> ok = ReservationRules.valider(
                client, chambre, today.plusDays(1), today.plusDays(3), 2, "CONFIRMEE", today, true, false);
        assertTrue(ok.isEmpty());
    }
}
