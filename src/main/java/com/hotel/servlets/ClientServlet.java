package com.hotel.servlets;

import com.hotel.beans.Client;
import com.hotel.beans.Utilisateur;
import com.hotel.dao.ClientDao;
import com.hotel.dao.HistoriqueDao;
import com.hotel.util.ServletUtil;
import com.hotel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** F3, F4, F5, O4 : gestion CRUD et recherche des clients. */
@WebServlet("/clients")
public class ClientServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ClientDao clientDao = new ClientDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        String action = ValidationUtil.clean(req.getParameter("action"));

        if ("new".equals(action)) {
            req.setAttribute("client", new Client());
            req.getRequestDispatcher("/WEB-INF/views/client-form.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action)) {
            int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
            Client client = id > 0 ? clientDao.findById(id) : null;
            if (client == null) {
                ServletUtil.setFlashError(req, "Client introuvable.");
                resp.sendRedirect(req.getContextPath() + "/clients");
                return;
            }
            req.setAttribute("client", client);
            req.getRequestDispatcher("/WEB-INF/views/client-form.jsp").forward(req, resp);
            return;
        }

        String keyword = ValidationUtil.clean(req.getParameter("keyword"));
        String sortBy = ValidationUtil.clean(req.getParameter("sortBy"));
        if (sortBy.isEmpty()) sortBy = "nom";
        String sortDir = "desc".equalsIgnoreCase(req.getParameter("sortDir")) ? "desc" : "asc";

        req.setAttribute("clients", clientDao.findAll(keyword, sortBy, sortDir));
        req.setAttribute("keyword", keyword);
        req.setAttribute("sortBy", sortBy);
        req.setAttribute("sortDir", sortDir);
        req.getRequestDispatcher("/WEB-INF/views/clients.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur currentUser = ServletUtil.getCurrentUser(req);
        String action = ValidationUtil.clean(req.getParameter("action"));

        if ("delete".equals(action)) {
            supprimer(req, resp, currentUser);
            return;
        }

        enregistrer(req, resp, currentUser);
    }

    private void supprimer(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser) throws IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        Client client = id > 0 ? clientDao.findById(id) : null;
        if (client == null) {
            ServletUtil.setFlashError(req, "Client introuvable.");
        } else if (clientDao.hasActiveReservations(id)) {
            ServletUtil.setFlashError(req, "Suppression impossible : " + client.getNomComplet()
                    + " possède au moins une réservation active.");
        } else if (clientDao.hasAnyReservations(id)) {
            ServletUtil.setFlashError(req, "Suppression impossible : " + client.getNomComplet()
                    + " possède des réservations enregistrées dans l'historique.");
        } else {
            clientDao.delete(id);
            historiqueDao.enregistrer(currentUser, "SUPPRESSION",
                    "Client " + client.getNomComplet() + " (" + client.getCin() + ")");
            ServletUtil.setFlashSuccess(req, "Client " + client.getNomComplet() + " supprimé.");
        }
        resp.sendRedirect(req.getContextPath() + "/clients");
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser)
            throws ServletException, IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        String nom = ValidationUtil.clean(req.getParameter("nom"));
        String prenom = ValidationUtil.clean(req.getParameter("prenom"));
        String email = ValidationUtil.clean(req.getParameter("email"));
        String telephone = ValidationUtil.clean(req.getParameter("telephone"));
        String cin = ValidationUtil.clean(req.getParameter("cin")).toUpperCase();

        List<String> erreurs = new ArrayList<>();
        if (nom.isEmpty() || nom.length() > 80) {
            erreurs.add("Le nom est obligatoire (max 80 caractères).");
        }
        if (prenom.isEmpty() || prenom.length() > 80) {
            erreurs.add("Le prénom est obligatoire (max 80 caractères).");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            erreurs.add("L'adresse e-mail est obligatoire et doit être valide.");
        }
        if (!ValidationUtil.isValidTelephone(telephone)) {
            erreurs.add("Le numéro de téléphone est obligatoire et doit contenir entre 8 et 15 chiffres.");
        }
        if (!ValidationUtil.isValidCin(cin)) {
            erreurs.add("Le numéro CIN / passeport est obligatoire (4 à 20 caractères alphanumériques).");
        } else {
            Client existant = clientDao.findByCin(cin);
            if (existant != null && existant.getId() != id) {
                erreurs.add("Un autre client possède déjà ce numéro CIN / passeport.");
            }
        }

        Client client = (id > 0) ? clientDao.findById(id) : new Client();
        if (id > 0 && client == null) {
            ServletUtil.setFlashError(req, "Client introuvable.");
            resp.sendRedirect(req.getContextPath() + "/clients");
            return;
        }

        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(email);
        client.setTelephone(telephone);
        client.setCin(cin);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("client", client);
            req.getRequestDispatcher("/WEB-INF/views/client-form.jsp").forward(req, resp);
            return;
        }

        boolean creation = (client.getId() == 0);
        clientDao.save(client);
        historiqueDao.enregistrer(currentUser, creation ? "CREATION" : "MODIFICATION",
                "Client " + client.getNomComplet() + " (" + client.getCin() + ")");
        ServletUtil.setFlashSuccess(req, creation
                ? "Client " + client.getNomComplet() + " ajouté avec succès."
                : "Client " + client.getNomComplet() + " modifié avec succès.");
        resp.sendRedirect(req.getContextPath() + "/clients");
    }
}
