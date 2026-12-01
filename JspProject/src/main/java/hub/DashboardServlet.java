package hub;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class DashboardServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = getArtistId(request);
        if (id == null) {
            response.sendRedirect("login");
            return;
        }
        show(request, response, id);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String id = getArtistId(request);
        if (id == null) {
            response.sendRedirect("login");
            return;
        }

        String bio = request.getParameter("bio");
        String guidelines = request.getParameter("guidelines");
        String min = request.getParameter("minPrice");
        String max = request.getParameter("maxPrice");

        String error = null;
        try {
            double lo = Double.parseDouble(min.trim());
            double hi = Double.parseDouble(max.trim());
            if (lo < 0 || hi < lo) {
                error = "Prices must be 0 or more, and the highest at least the lowest.";
            }
        } catch (Exception e) {
            error = "Prices must be numbers.";
        }

        if (error == null) {
            error = new ArtistIO(getServletContext()).saveProfile(id, bio, guidelines, min, max);
        }
        if (error != null) {
            request.setAttribute("error", error);
            show(request, response, id);
            return;
        }
        response.sendRedirect("dashboard");
    }

    private String getArtistId(HttpServletRequest request) {
        if ("artist".equals(request.getSession().getAttribute("role"))) {
            return (String) request.getSession().getAttribute("userId");
        }
        return null;
    }

    private void show(HttpServletRequest request, HttpServletResponse response, String id)
            throws ServletException, IOException {
        request.setAttribute("me", new ArtistIO(getServletContext()).findArtist(id));
        getServletContext().getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}