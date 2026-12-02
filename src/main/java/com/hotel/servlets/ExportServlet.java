package com.hotel.servlets;

import com.hotel.beans.Reservation;
import com.hotel.beans.Utilisateur;
import com.hotel.dao.HistoriqueDao;
import com.hotel.dao.ReservationDao;
import com.hotel.util.ServletUtil;
import com.hotel.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** O7 : export CSV de la liste des réservations. */
@WebServlet("/export")
public class ExportServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ReservationDao reservationDao = new ReservationDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String keyword = ValidationUtil.clean(req.getParameter("keyword"));
        String statutFilter = ValidationUtil.clean(req.getParameter("statut"));
        String sortBy = ValidationUtil.clean(req.getParameter("sortBy"));
        if (sortBy.isEmpty()) sortBy = "dateCreation";
        String sortDir = ValidationUtil.clean(req.getParameter("sortDir"));
        if (sortDir.isEmpty()) {
            sortDir = "dateCreation".equals(sortBy) ? "desc" : "asc";
        }

        List<Reservation> reservations = reservationDao.findAllForExport(keyword, statutFilter, sortBy, sortDir);

        Utilisateur currentUser = ServletUtil.getCurrentUser(req);
        historiqueDao.enregistrer(currentUser, "EXPORT_CSV",
                "Export CSV de " + reservations.size() + " réservation(s)");

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        resp.setHeader("Content-Disposition", "attachment; filename=\"reservations.csv\"");

        PrintWriter out = resp.getWriter();
        out.write('\uFEFF'); // BOM UTF-8 pour ouverture directe dans Excel
        out.println("ID;Client;CIN;Chambre;Type;Date arrivee;Date depart;Nuits;Personnes;Montant total (DT);Statut;Date creation");

        for (Reservation r : reservations) {
            out.print(r.getId());
            out.print(';');
            out.print(csvCell(r.getClient().getNomComplet()));
            out.print(';');
            out.print(csvCell(r.getClient().getCin()));
            out.print(';');
            out.print(csvCell(r.getChambre().getNumero()));
            out.print(';');
            out.print(csvCell(r.getChambre().getType()));
            out.print(';');
            out.print(csvCell(r.getDateArriveeFormatted()));
            out.print(';');
            out.print(csvCell(r.getDateDepartFormatted()));
            out.print(';');
            out.print(r.getNombreNuits());
            out.print(';');
            out.print(r.getNbPersonnes());
            out.print(';');
            out.print(r.getMontantTotal() != null ? r.getMontantTotal().toPlainString() : "0");
            out.print(';');
            out.print(csvCell(r.getStatut()));
            out.print(';');
            out.println(csvCell(r.getDateCreationFormatted()));
        }
        out.flush();
    }

    private String csvCell(String value) {
        if (value == null) return "\"\"";
        String safe = value;
        if (!safe.isEmpty()) {
            char first = safe.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
                safe = "'" + safe;
            }
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }
}
