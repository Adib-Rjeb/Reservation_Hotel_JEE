package com.hotel.filters;

import com.hotel.beans.Utilisateur;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

/** F1 & F2 : protège toutes les pages par session et contrôle les rôles (ADMIN / RECEPTIONNISTE). */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> CHAMBRE_ADMIN_ACTIONS = Set.of("new", "edit", "save", "delete");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");

        String chemin = req.getRequestURI().substring(req.getContextPath().length());
        boolean publique = chemin.equals("/login")
                || chemin.startsWith("/css/")
                || chemin.startsWith("/images/");

        if (publique) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = req.getSession(false);
        Utilisateur user = session != null ? (Utilisateur) session.getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        // F2 : contrôle d'accès selon le rôle
        if (requiresAdmin(chemin, req) && !user.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean requiresAdmin(String chemin, HttpServletRequest req) {
        if (chemin.startsWith("/utilisateurs") || chemin.startsWith("/historique")) {
            return true;
        }
        if (chemin.startsWith("/chambres")) {
            if ("POST".equalsIgnoreCase(req.getMethod())) {
                return true;
            }
            String action = req.getParameter("action");
            return action != null && CHAMBRE_ADMIN_ACTIONS.contains(action);
        }
        return false;
    }
}
