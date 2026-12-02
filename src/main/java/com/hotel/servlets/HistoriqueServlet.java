package com.hotel.servlets;

import com.hotel.dao.HistoriqueDao;
import com.hotel.util.ServletUtil;
import com.hotel.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/** O6 : consultation du journal des opérations (réservé à l'ADMIN). */
@WebServlet("/historique")
public class HistoriqueServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 15;

    private final HistoriqueDao historiqueDao = new HistoriqueDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String actionFilter = ValidationUtil.clean(req.getParameter("actionFilter"));
        int page = ServletUtil.parsePositiveInt(req.getParameter("page"), 1);

        long totalItems = historiqueDao.countAll(actionFilter);
        int totalPages = ServletUtil.computeTotalPages(totalItems, PAGE_SIZE);
        if (page > totalPages) page = totalPages;

        req.setAttribute("historiques", historiqueDao.findAll(actionFilter, page, PAGE_SIZE));
        req.setAttribute("actionFilter", actionFilter);
        req.setAttribute("currentPage", page);
        req.setAttribute("totalPages", totalPages);
        req.setAttribute("totalItems", totalItems);
        req.getRequestDispatcher("/WEB-INF/views/historique.jsp").forward(req, resp);
    }
}
