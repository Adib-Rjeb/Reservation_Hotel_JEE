package com.hotel.servlets;

import com.hotel.beans.Utilisateur;
import com.hotel.dao.HistoriqueDao;
import com.hotel.dao.UtilisateurDao;
import com.hotel.util.PasswordUtil;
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
import java.util.Set;

/** F2 : gestion des utilisateurs (réservée à l'ADMIN). */
@WebServlet("/utilisateurs")
public class UtilisateurServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Set<String> ROLES_VALIDES = Set.of("ADMIN", "RECEPTIONNISTE");

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ServletUtil.consumeFlash(req);
        String action = ValidationUtil.clean(req.getParameter("action"));

        if ("new".equals(action)) {
            Utilisateur u = new Utilisateur();
            u.setRole("RECEPTIONNISTE");
            req.setAttribute("utilisateurForm", u);
            req.getRequestDispatcher("/WEB-INF/views/utilisateur-form.jsp").forward(req, resp);
            return;
        }

        if ("edit".equals(action)) {
            int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
            Utilisateur u = id > 0 ? utilisateurDao.findById(id) : null;
            if (u == null) {
                ServletUtil.setFlashError(req, "Utilisateur introuvable.");
                resp.sendRedirect(req.getContextPath() + "/utilisateurs");
                return;
            }
            req.setAttribute("utilisateurForm", u);
            req.getRequestDispatcher("/WEB-INF/views/utilisateur-form.jsp").forward(req, resp);
            return;
        }

        req.setAttribute("utilisateurs", utilisateurDao.findAll());
        req.getRequestDispatcher("/WEB-INF/views/utilisateurs.jsp").forward(req, resp);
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
        Utilisateur target = id > 0 ? utilisateurDao.findById(id) : null;
        if (target == null) {
            ServletUtil.setFlashError(req, "Utilisateur introuvable.");
        } else if (target.getId() == currentUser.getId()) {
            ServletUtil.setFlashError(req, "Vous ne pouvez pas supprimer votre propre compte connecté.");
        } else if (target.isAdmin() && utilisateurDao.countAdmins() <= 1) {
            ServletUtil.setFlashError(req, "Impossible de supprimer le dernier administrateur.");
        } else if (utilisateurDao.hasHistorique(id)) {
            ServletUtil.setFlashError(req, "Suppression impossible : cet utilisateur possède des entrées dans le journal d'historique.");
        } else {
            utilisateurDao.delete(id);
            historiqueDao.enregistrer(currentUser, "SUPPRESSION", "Utilisateur " + target.getLogin());
            ServletUtil.setFlashSuccess(req, "Utilisateur " + target.getLogin() + " supprimé.");
        }
        resp.sendRedirect(req.getContextPath() + "/utilisateurs");
    }

    private void enregistrer(HttpServletRequest req, HttpServletResponse resp, Utilisateur currentUser)
            throws ServletException, IOException {
        int id = ServletUtil.parsePositiveInt(req.getParameter("id"), 0);
        String nom = ValidationUtil.clean(req.getParameter("nom"));
        String login = ValidationUtil.clean(req.getParameter("login"));
        String motDePasse = req.getParameter("motDePasse");
        String role = ValidationUtil.clean(req.getParameter("role")).toUpperCase();

        Utilisateur existing = (id > 0) ? utilisateurDao.findById(id) : null;
        if (id > 0 && existing == null) {
            ServletUtil.setFlashError(req, "Utilisateur introuvable.");
            resp.sendRedirect(req.getContextPath() + "/utilisateurs");
            return;
        }

        List<String> erreurs = new ArrayList<>();
        if (nom.isEmpty() || nom.length() > 100) {
            erreurs.add("Le nom est obligatoire (max 100 caractères).");
        }
        if (login.isEmpty() || login.length() < 3 || login.length() > 50 || !login.matches("^[A-Za-z0-9._-]+$")) {
            erreurs.add("Le login est obligatoire (3 à 50 caractères : lettres, chiffres, ., _, -).");
        } else {
            Utilisateur parLogin = utilisateurDao.findByLogin(login);
            if (parLogin != null && parLogin.getId() != id) {
                erreurs.add("Ce login est déjà utilisé par un autre compte.");
            }
        }
        if (!ROLES_VALIDES.contains(role)) {
            erreurs.add("Le rôle doit être ADMIN ou RECEPTIONNISTE.");
        }

        boolean creation = (existing == null);
        boolean passwordProvided = motDePasse != null && !motDePasse.isEmpty();
        if (creation && (!passwordProvided || motDePasse.length() < 6)) {
            erreurs.add("Le mot de passe est obligatoire (au moins 6 caractères).");
        } else if (!creation && passwordProvided && motDePasse.length() < 6) {
            erreurs.add("Le nouveau mot de passe doit contenir au moins 6 caractères.");
        }

        if (!creation && existing.isAdmin() && !"ADMIN".equals(role) && utilisateurDao.countAdmins() <= 1) {
            erreurs.add("Impossible de retirer le rôle ADMIN au dernier administrateur.");
        }

        Utilisateur formUser = existing != null ? existing : new Utilisateur();
        formUser.setNom(nom);
        formUser.setLogin(login);
        formUser.setRole(role);

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("utilisateurForm", formUser);
            req.getRequestDispatcher("/WEB-INF/views/utilisateur-form.jsp").forward(req, resp);
            return;
        }

        if (creation || passwordProvided) {
            formUser.setMotDePasse(PasswordUtil.hash(motDePasse));
        }

        Utilisateur saved = utilisateurDao.save(formUser);
        if (saved.getId() == currentUser.getId()) {
            req.getSession(false).setAttribute("user", saved);
        }

        historiqueDao.enregistrer(currentUser, creation ? "CREATION" : "MODIFICATION",
                "Utilisateur " + saved.getLogin() + " (" + saved.getRole() + ")");
        ServletUtil.setFlashSuccess(req, creation
                ? "Utilisateur " + saved.getLogin() + " créé avec succès."
                : "Utilisateur " + saved.getLogin() + " modifié avec succès.");
        resp.sendRedirect(req.getContextPath() + "/utilisateurs");
    }
}
