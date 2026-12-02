package com.hotel;

import com.hotel.beans.Chambre;
import com.hotel.beans.Client;
import com.hotel.beans.Historique;
import com.hotel.beans.Reservation;
import com.hotel.beans.Utilisateur;
import com.hotel.dao.ChambreDao;
import com.hotel.dao.ClientDao;
import com.hotel.dao.HistoriqueDao;
import com.hotel.dao.ReservationDao;
import com.hotel.dao.UtilisateurDao;
import com.hotel.util.JpaUtil;
import com.hotel.util.PasswordUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HotelDaoIntegrationTest {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final ChambreDao chambreDao = new ChambreDao();
    private final ClientDao clientDao = new ClientDao();
    private final ReservationDao reservationDao = new ReservationDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @BeforeAll
    static void setUp() {
        System.setProperty("hotel.persistence.unit", "hotelTestPU");
    }

    @AfterAll
    static void tearDown() {
        JpaUtil.close();
        System.clearProperty("hotel.persistence.unit");
    }

    @Test
    void fullJpaCrudSearchSortPaginationOverlapAndHistorique() {
        // 1. Utilisateurs
        Utilisateur admin = utilisateurDao.save(new Utilisateur(
                0, "Admin Test", "admin_test", PasswordUtil.hash("admin123"), "ADMIN"));
        assertTrue(admin.getId() > 0);
        assertNotNull(utilisateurDao.authentifier("ADMIN_TEST", "admin123"));
        assertNull(utilisateurDao.authentifier("admin_test", "badpass"));
        assertEquals(1, utilisateurDao.countAdmins());

        // 2. Chambres + tri
        Chambre c101 = chambreDao.save(new Chambre("101", "SIMPLE", 1, new BigDecimal("120.00"), 1, "DISPONIBLE", null));
        Chambre c202 = chambreDao.save(new Chambre("202", "SUITE", 4, new BigDecimal("350.00"), 2, "DISPONIBLE", null));
        chambreDao.save(new Chambre("303", "DOUBLE", 2, new BigDecimal("200.00"), 3, "MAINTENANCE", null));

        List<Chambre> sortedByPriceDesc = chambreDao.findAll("prixParNuit", "desc");
        assertEquals("202", sortedByPriceDesc.get(0).getNumero());
        assertEquals(2, chambreDao.findDisponibles().size());

        // 3. Clients + recherche mot-clé
        Client cl1 = clientDao.save(new Client("Trabelsi", "Amine", "amine@mail.tn", "+216 20 111 222", "TN100200"));
        Client cl2 = clientDao.save(new Client("Gharbi", "Salma", "salma@mail.tn", "+216 55 333 444", "TN300400"));
        assertEquals(1, clientDao.findAll("Trabelsi", "nom", "asc").size());
        assertEquals(1, clientDao.findAll("TN300400", "nom", "asc").size());

        // 4. Réservations + règles de chevauchement + pagination + revenu
        LocalDate today = LocalDate.now();
        Reservation r1 = new Reservation();
        r1.setClient(cl1);
        r1.setChambre(c101);
        r1.setDateArrivee(today);
        r1.setDateDepart(today.plusDays(3));
        r1.setNbPersonnes(1);
        r1.setStatut("EN_COURS");
        r1.setMontantTotal(new BigDecimal("360.00"));
        r1 = reservationDao.save(r1);

        Reservation r2 = new Reservation();
        r2.setClient(cl2);
        r2.setChambre(c202);
        r2.setDateArrivee(today.plusDays(5));
        r2.setDateDepart(today.plusDays(7));
        r2.setNbPersonnes(2);
        r2.setStatut("ANNULEE");
        r2.setMontantTotal(new BigDecimal("700.00"));
        reservationDao.save(r2);

        // Chevauchement sur c101
        assertTrue(reservationDao.hasOverlappingReservation(c101.getId(), today.plusDays(1), today.plusDays(4), null));
        // Jour de départ == jour d'arrivée suivant : pas de chevauchement
        assertFalse(reservationDao.hasOverlappingReservation(c101.getId(), today.plusDays(3), today.plusDays(5), null));
        // Exclure soi-même lors d'une modification
        assertFalse(reservationDao.hasOverlappingReservation(c101.getId(), today, today.plusDays(3), r1.getId()));
        // Réservation annulée ignorée pour le chevauchement
        assertFalse(reservationDao.hasOverlappingReservation(c202.getId(), today.plusDays(5), today.plusDays(7), null));

        // Client avec réservation active ne doit pas être supprimable
        assertTrue(clientDao.hasActiveReservations(cl1.getId()));
        assertFalse(clientDao.hasActiveReservations(cl2.getId()));

        // Revenu estimé exclut ANNULEE
        assertEquals(0, new BigDecimal("360.00").compareTo(reservationDao.sumRevenuEstime()));
        assertEquals(1, reservationDao.countOccupiedAvailableRooms(today));

        // Recherche et pagination
        assertEquals(2, reservationDao.countSearch("", ""));
        assertEquals(1, reservationDao.search("", "", "id", "asc", 1, 1).size());
        assertEquals(1, reservationDao.search("Amine", "", "id", "asc", 1, 10).size());

        // 5. Historique
        historiqueDao.enregistrer(admin, "CREATION", "Réservation #" + r1.getId());
        historiqueDao.enregistrer(admin, "EXPORT_CSV", "Export test");
        assertEquals(2, historiqueDao.countAll(""));
        List<Historique> onlyCreation = historiqueDao.findAll("CREATION", 1, 10);
        assertEquals(1, onlyCreation.size());
        assertEquals("admin_test", onlyCreation.get(0).getUtilisateur().getLogin());
    }
}
