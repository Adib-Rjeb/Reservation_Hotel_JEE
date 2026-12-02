package com.hotel.servlets;

import com.hotel.beans.Chambre;
import com.hotel.beans.Client;
import com.hotel.beans.Reservation;
import com.hotel.beans.Utilisateur;
import com.hotel.dao.ChambreDao;
import com.hotel.dao.ClientDao;
import com.hotel.dao.HistoriqueDao;
import com.hotel.dao.ReservationDao;
import com.hotel.util.ReservationRules;
import com.hotel.util.ServletUtil;
import com.hotel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** F3, F4, F5, F6, O3, O4 : gestion des réservations avec règles métier, recherche, tri et pagination. */
@WebServlet("/reservations")
public class ReservationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 8;

    private final ReservationDao reservationDao = new ReservationDao();
    private final ClientDao clientDao = new ClientDao();
    private final ChambreDao chambreDao = new ChambreDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        String action = ValidationUtil.clean(req.getParameter("action"));

        if ("new".equals(action)) {
            Reservation reservation = new Reservation();
            reservation.setStatut("CONFIRMEE");
            reservation.setNbPersonnes(1);
            reservation.setDateArrivee(LocalDate.now());
            reservation.setDateDepart(LocalDate.now().plusDays(1));
            preparerFormulaire(req, reservation, true);
            req.getRequestDispatcher("/WEB-INF/views/reservation-form.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action)) {
            int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
            Reservation reservation = id > 0 ? reservationDao.findById(id) : null;
            if (reservation == null) {
                ServletUtil.setFlashError(req, "Réservation introuvable.");
                resp.sendRedirect(req.getContextPath() + "/reservations");
                return;
            }
            preparerFormulaire(req, reservation, false);
            req.getRequestDispatcher("/WEB-INF/views/reservation-form.jsp").forward(req, resp);
            return;
        }

        String keyword = ValidationUtil.clean(req.getParameter("keyword"));
        String statutFilter = ValidationUtil.clean(req.getParameter("statut"));
        String sortBy = ValidationUtil.clean(req.getParameter("sortBy"));
        if (sortBy.isEmpty()) sortBy = "dateCreation";
        String sortDir = ValidationUtil.clean(req.getParameter("sortDir"));
        if (sortDir.isEmpty()) {
            sortDir = "dateCreation".equals(sortBy) ? "desc" : "asc";
        }
        int page = ServletUtil.parsePositiveInt(req.getParameter("page"), 1);

        long totalItems = reservationDao.countSearch(keyword, statutFilter);
        int totalPages = ServletUtil.computeTotalPages(totalItems, PAGE_SIZE);
        if (page > totalPages) page = totalPages;

        List<Reservation> reservations = reservationDao.search(keyword, statutFilter, sortBy, sortDir, page, PAGE_SIZE);

        req.setAttribute("reservations", reservations);
        req.setAttribute("keyword", keyword);
        req.setAttribute("statutFilter", statutFilter);
        req.setAttribute("sortBy", sortBy);
        req.setAttribute("sortDir", sortDir);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalItems", totalItems);
        req.getRequestDispatcher("/WEB-INF/views/reservations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur currentUser = ServletUtil.getCurrentUser(req);
        String action = ValidationUtil.clean(req.getParameter("action"));

        if ("cancel".equals(action)) {
            annuler(req, resp, currentUser);
            return;
        }
        if ("delete".equals(action)) {
            supprimer(req, resp, currentUser);
            return;
        }

        enregistrer(req, resp, currentUser);
    }

    private void annuler(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser) throws IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        Reservation reservation = id > 0 ? reservationDao.findById(id) : null;
        if (reservation == null) {
            ServletUtil.setFlashError(req, "Réservation introuvable.");
        } else if ("ANNULEE".equals(reservation.getStatut())) {
            ServletUtil.setFlashError(req, "Cette réservation est déjà annulée.");
        } else {
            reservation.setStatut("ANNULEE");
            reservationDao.save(reservation);
            historiqueDao.enregistrer(currentUser, "ANNULATION",
                    "Réservation #" + reservation.getId() + " (Chambre " + reservation.getChambre().getNumero() + ")");
            ServletUtil.setFlashSuccess(req, "Réservation #" + reservation.getId() + " annulée.");
        }
        resp.sendRedirect(req.getContextPath() + "/reservations");
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser) throws IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        Reservation reservation = id > 0 ? reservationDao.findById(id) : null;
        if (reservation == null) {
            ServletUtil.setFlashError(req, "Réservation introuvable.");
        } else {
            String details = "Réservation #" + reservation.getId()
                    + " (" + reservation.getClient().getNomComplet()
                    + " / Chambre " + reservation.getChambre().getNumero() + ")";
            reservationDao.delete(id);
            historiqueDao.enregistrer(currentUser, "SUPPRESSION", details);
            ServletUtil.setFlashSuccess(req, "Réservation #" + id + " supprimée.");
        }
        resp.sendRedirect(req.getContextPath() + "/reservations");
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser)
            throws ServletException, IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        int clientId = ServletUtil.parsePositiveInt(req.getParameter("clientId"), 0);
        int chambreId = ServletUtil.parsePositiveInt(req.getParameter("chambreId"), 0);
        LocalDate dateArrivee = ValidationUtil.parseDate(req.getParameter("dateArrivee"));
        LocalDate dateDepart = ValidationUtil.parseDate(req.getParameter("dateDepart"));
        Integer nbPersonnes = ValidationUtil.parseInt(req.getParameter("nbPersonnes"));
        String statut = ValidationUtil.clean(req.getParameter("statut")).toUpperCase();
        if (statut.isEmpty()) statut = "CONFIRMEE";

        Reservation existing = (id > 0) ? reservationDao.findById(id) : null;
        if (id > 0 && existing == null) {
            ServletUtil.setFlashError(req, "Réservation introuvable.");
            resp.sendRedirect(req.getContextPath() + "/reservations");
            return;
        }

        Client client = clientId > 0 ? clientDao.findById(clientId) : null;
        Chambre chambre = chambreId > 0 ? chambreDao.findById(chambreId) : null;

        boolean checkArrivalNotPast = (existing == null)
                || (dateArrivee != null && !dateArrivee.equals(existing.getDateArrivee()));

        boolean hasOverlap = false;
        if (chambre != null && dateArrivee != null && dateDepart != null && dateDepart.isAfter(dateArrivee)) {
            hasOverlap = reservationDao.hasOverlappingReservation(
                    chambre.getId(), dateArrivee, dateDepart, id > 0 ? id : null);
        }

        List<String> erreurs = ReservationRules.valider(
                client, chambre, dateArrivee, dateDepart, nbPersonnes, statut,
                LocalDate.now(), checkArrivalNotPast, hasOverlap);

        Reservation reservation = existing != null ? existing : new Reservation();
        reservation.setClient(client);
        reservation.setChambre(chambre);
        reservation.setDateArrivee(dateArrivee);
        reservation.setDateDepart(dateDepart);
        if (nbPersonnes != null) reservation.setNbPersonnes(nbPersonnes);
        reservation.setStatut(statut);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            preparerFormulaire(req, reservation, existing == null);
            req.getRequestDispatcher("/WEB-INF/views/reservation-form.jsp").forward(req, resp);
            return;
        }

        BigDecimal montantTotal = ReservationRules.calculerMontantTotal(
                dateArrivee, dateDepart, chambre.getPrixParNuit());
        reservation.setMontantTotal(montantTotal);

        boolean creation = (reservation.getId() == 0);
        Reservation saved = reservationDao.save(reservation);
        historiqueDao.enregistrer(currentUser, creation ? "CREATION" : "MODIFICATION",
                "Réservation #" + saved.getId() + " - " + client.getNomComplet()
                        + " (Chambre " + chambre.getNumero() + ")");
        ServletUtil.setFlashSuccess(req, creation
                ? "Réservation #" + saved.getId() + " créée (montant : " + montantTotal + " DT)."
                : "Réservation #" + saved.getId() + " mise à jour.");
        resp.sendRedirect(req.getContextPath() + "/reservations");
    }

    private void preparerFormulaire(HttpServletRequest req, Reservation reservation, boolean onlyDisponibles) {
        req.setAttribute("reservation", reservation);
        req.setAttribute("clients", clientDao.findAll(null, "nom", "asc"));
        req.setAttribute("chambres", onlyDisponibles ? chambreDao.findDisponibles() : chambreDao.findAll("numero", "asc"));
    }
}
