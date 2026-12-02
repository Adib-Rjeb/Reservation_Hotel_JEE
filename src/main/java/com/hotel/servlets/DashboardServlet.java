package com.hotel.servlets;

import com.hotel.dao.ChambreDao;
import com.hotel.dao.ClientDao;
import com.hotel.dao.ReservationDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/** F7 : tableau de bord avec indicateurs clés et dernières réservations. */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ChambreDao chambreDao = new ChambreDao();
    private final ClientDao clientDao = new ClientDao();
    private final ReservationDao reservationDao = new ReservationDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        long totalChambres = chambreDao.countTotal();
        long chambresMaintenance = chambreDao.countByStatut("MAINTENANCE");
        long chambresStatutDisponible = chambreDao.countByStatut("DISPONIBLE");
        long chambresOccupees = reservationDao.countOccupiedAvailableRooms(LocalDate.now());
        long chambresDisponibles = Math.max(0, chambresStatutDisponible - chambresOccupees);

        double tauxOccupation = totalChambres > 0
                ? Math.round((chambresOccupees * 1000.0) / totalChambres) / 10.0
                : 0.0;

        long reservationsEnCours = reservationDao.countByStatut("EN_COURS");
        long reservationsConfirmees = reservationDao.countByStatut("CONFIRMEE");
        long reservationsActives = reservationDao.countActive();
        long totalClients = clientDao.countTotal();
        BigDecimal revenuEstime = reservationDao.sumRevenuEstime();

        req.setAttribute("totalChambres", totalChambres);
        req.setAttribute("chambresDisponibles", chambresDisponibles);
        req.setAttribute("chambresOccupees", chambresOccupees);
        req.setAttribute("chambresMaintenance", chambresMaintenance);
        req.setAttribute("tauxOccupation", tauxOccupation);
        req.setAttribute("reservationsEnCours", reservationsEnCours);
        req.setAttribute("reservationsConfirmees", reservationsConfirmees);
        req.setAttribute("reservationsActives", reservationsActives);
        req.setAttribute("totalClients", totalClients);
        req.setAttribute("revenuEstime", revenuEstime);
        req.setAttribute("dernieresReservations", reservationDao.findRecent(5));

        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
