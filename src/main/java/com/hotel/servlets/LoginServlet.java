package com.hotel.servlets;

import com.hotel.beans.Utilisateur;
import com.hotel.dao.HistoriqueDao;
import com.hotel.dao.UtilisateurDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** F1 : connexion. GET = affiche le formulaire, POST = traite l'authentification. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String COOKIE_LAST_LOGIN = "lastLogin";

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }
        // O1 : rappel du dernier login via cookie
        req.setAttribute("lastLogin", lireCookie(req, COOKIE_LAST_LOGIN));
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String login = req.getParameter("login");
        String motDePasse = req.getParameter("motDePasse");

        // F5 : champs obligatoires
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            reafficher(req, resp, login, "Le login et le mot de passe sont obligatoires.");
            return;
        }

        Utilisateur user = utilisateurDao.authentifier(login, motDePasse);
        if (user == null) {
            reafficher(req, resp, login, "Login ou mot de passe incorrect.");
            return;
        }

        // Protection contre la fixation de session
        HttpSession ancienne = req.getSession(false);
        if (ancienne != null) ancienne.invalidate();
        HttpSession session = req.getSession(true);
        session.setAttribute("user", user);

        // O1 : mémoriser le dernier login (30 jours)
        Cookie c = new Cookie(COOKIE_LAST_LOGIN, user.getLogin());
        c.setMaxAge(60 * 60 * 24 * 30);
        c.setHttpOnly(true);
        c.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
        resp.addCookie(c);

        // O6 : journalisation de la connexion
        historiqueDao.enregistrer(user, "CONNEXION", "Connexion de " + user.getLogin() + " (" + user.getRole() + ")");

        resp.sendRedirect(req.getContextPath() + "/dashboard");
    }

    private void reafficher(HttpServletRequest req, HttpServletResponse resp, String login, String erreur)
            throws ServletException, IOException {
        req.setAttribute("erreur", erreur);
        req.setAttribute("lastLogin", login != null ? login : lireCookie(req, COOKIE_LAST_LOGIN));
        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);
    }

    private String lireCookie(HttpServletRequest req, String nom) {
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (nom.equals(c.getName())) return c.getValue();
            }
        }
        return "";
    }
}
