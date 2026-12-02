package com.hotel.servlets;

import com.hotel.beans.Chambre;
import com.hotel.beans.Utilisateur;
import com.hotel.dao.ChambreDao;
import com.hotel.dao.HistoriqueDao;
import com.hotel.util.ServletUtil;
import com.hotel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** F2, F3, O4 : gestion et consultation des chambres. */
@WebServlet("/chambres")
public class ChambreServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Set<String> TYPES_VALIDES = Set.of("SIMPLE", "DOUBLE", "SUITE");
    private static final Set<String> STATUTS_VALIDES = Set.of("DISPONIBLE", "MAINTENANCE");

    private final ChambreDao chambreDao = new ChambreDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        String action = ValidationUtil.clean(req.getParameter("action"));

        if ("new".equals(action)) {
            req.setAttribute("chambre", new Chambre());
            req.getRequestDispatcher("/WEB-INF/views/chambre-form.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action)) {
            int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
            Chambre chambre = id > 0 ? chambreDao.findById(id) : null;
            if (chambre == null) {
                ServletUtil.setFlashError(req, "Chambre introuvable.");
                resp.sendRedirect(req.getContextPath() + "/chambres");
                return;
            }
            req.setAttribute("chambre", chambre);
            req.getRequestDispatcher("/WEB-INF/views/chambre-form.jsp").forward(req, resp);
            return;
        }

        String sortBy = ValidationUtil.clean(req.getParameter("sortBy"));
        if (sortBy.isEmpty()) sortBy = "numero";
        String sortDir = "desc".equalsIgnoreCase(req.getParameter("sortDir")) ? "desc" : "asc";

        req.setAttribute("chambres", chambreDao.findAll(sortBy, sortDir));
        req.setAttribute("sortBy", sortBy);
        req.setAttribute("sortDir", sortDir);
        req.getRequestDispatcher("/WEB-INF/views/chambres.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur currentUser = ServletUtil.getCurrentUser(req);
        if (currentUser == null || !currentUser.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = ValidationUtil.clean(req.getParameter("action"));
        if ("delete".equals(action)) {
            supprimer(req, resp, currentUser);
            return;
        }

        enregistrer(req, resp, currentUser);
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser) throws IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        Chambre chambre = id > 0 ? chambreDao.findById(id) : null;
        if (chambre == null) {
            ServletUtil.setFlashError(req, "Chambre introuvable.");
        } else if (chambreDao.hasActiveReservations(id)) {
            ServletUtil.setFlashError(req, "Suppression impossible : la chambre " + chambre.getNumero()
                    + " possède des réservations actives.");
        } else if (chambreDao.hasAnyReservations(id)) {
            ServletUtil.setFlashError(req, "Suppression impossible : la chambre " + chambre.getNumero()
                    + " est liée à des réservations existantes.");
        } else {
            chambreDao.delete(id);
            historiqueDao.enregistrer(currentUser, "SUPPRESSION", "Chambre #" + chambre.getNumero());
            ServletUtil.setFlashSuccess(req, "Chambre " + chambre.getNumero() + " supprimée avec succès.");
        }
        resp.sendRedirect(req.getContextPath() + "/chambres");
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser)
            throws ServletException, IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        String numero = ValidationUtil.clean(req.getParameter("numero"));
        String type = ValidationUtil.clean(req.getParameter("type")).toUpperCase();
        Integer capacite = ValidationUtil.parseInt(req.getParameter("capacite"));
        BigDecimal prixParNuit = ValidationUtil.parseBigDecimal(req.getParameter("prixParNuit"));
        Integer etage = ValidationUtil.parseInt(req.getParameter("etage"));
        String statut = ValidationUtil.clean(req.getParameter("statut")).toUpperCase();
        String photo = ValidationUtil.clean(req.getParameter("photo"));

        List<String> erreurs = new ArrayList<>();
        if (numero.isEmpty() || numero.length() > 20) {
            erreurs.add("Le numéro de chambre est obligatoire (max 20 caractères).");
        } else {
            Chambre existante = chambreDao.findByNumero(numero);
            if (existante != null && existante.getId() != id) {
                erreurs.add("Ce numéro de chambre est déjà utilisé.");
            }
        }
        if (!TYPES_VALIDES.contains(type)) {
            erreurs.add("Le type de chambre doit être SIMPLE, DOUBLE ou SUITE.");
        }
        if (capacite == null || capacite < 1 || capacite > 20) {
            erreurs.add("La capacité doit être un entier compris entre 1 et 20.");
        }
        if (prixParNuit == null || prixParNuit.compareTo(BigDecimal.ZERO) <= 0) {
            erreurs.add("Le prix par nuit doit être supérieur à 0.");
        }
        if (etage == null || etage < 0 || etage > 100) {
            erreurs.add("L'étage doit être un entier compris entre 0 et 100.");
        }
        if (!STATUTS_VALIDES.contains(statut)) {
            erreurs.add("Le statut doit être DISPONIBLE ou MAINTENANCE.");
        }
        if (!photo.isEmpty() && !isSafePhotoPath(photo)) {
            erreurs.add("Le chemin ou l'URL de la photo est invalide.");
        }

        Chambre chambre = (id > 0) ? chambreDao.findById(id) : new Chambre();
        if (id > 0 && chambre == null) {
            ServletUtil.setFlashError(req, "Chambre introuvable.");
            resp.sendRedirect(req.getContextPath() + "/chambres");
            return;
        }

        chambre.setNumero(numero);
        chambre.setType(type);
        if (capacite != null) chambre.setCapacite(capacite);
        if (prixParNuit != null) chambre.setPrixParNuit(prixParNuit);
        if (etage != null) chambre.setEtage(etage);
        chambre.setStatut(statut);
        chambre.setPhoto(photo.isEmpty() ? defaultPhotoForType(type) : photo);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("chambre", chambre);
            req.getRequestDispatcher("/WEB-INF/views/chambre-form.jsp").forward(req, resp);
            return;
        }

        boolean creation = (chambre.getId() == 0);
        chambreDao.save(chambre);
        historiqueDao.enregistrer(currentUser, creation ? "CREATION" : "MODIFICATION",
                "Chambre #" + chambre.getNumero() + " (" + chambre.getType() + ")");
        ServletUtil.setFlashSuccess(req, creation
                ? "Chambre " + chambre.getNumero() + " ajoutée avec succès."
                : "Chambre " + chambre.getNumero() + " modifiée avec succès.");
        resp.sendRedirect(req.getContextPath() + "/chambres");
    }

    private boolean isSafePhotoPath(String photo) {
        String lower = photo.toLowerCase();
        if (lower.contains("<") || lower.contains(">") || lower.contains("\"") || lower.contains("'")) {
            return false;
        }
        return lower.startsWith("http://") || lower.startsWith("https://")
                || lower.startsWith("/images/") || lower.matches("^[a-z0-9._-]+\\.(png|jpg|jpeg|webp|svg)$");
    }

    private String defaultPhotoForType(String type) {
        return switch (type) {
            case "DOUBLE" -> "/images/chambre-double.svg";
            case "SUITE" -> "/images/chambre-suite.svg";
            default -> "/images/chambre-simple.svg";
        };
    }
}
