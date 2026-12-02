package com.hotel.servlets;

import com.hotel.beans.Utilisateur;
import com.hotel.dao.HistoriqueDao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** F1 : déconnexion (invalide la session puis retourne à la page de connexion). */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            Utilisateur user = (Utilisateur) session.getAttribute("user");
            if (user != null) {
                historiqueDao.enregistrer(user, "DECONNEXION", "Déconnexion de " + user.getLogin());
            }
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
