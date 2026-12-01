package hub;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

public class HomeServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        ArtistIO io = new ArtistIO(getServletContext());
        String page = request.getServletPath();
        String jsp;

        if (page.equals("/overview")) {
            String mode = request.getParameter("mode");
            if (!"open".equals(mode)) {
                mode = "all";
            }
            request.setAttribute("mode", mode);
            request.setAttribute("table", io.overview(mode));
            jsp = "/overview.jsp";
        } else if (page.equals("/artist")) {
            Artist a = io.findArtist(request.getParameter("id"));
            if (a == null) {
                throw new ServletException("There is no artist with that id.");
            }
            request.setAttribute("artist", a);
            jsp = "/artist.jsp";
        } else {
            request.setAttribute("thumbs", io.home());
            jsp = "/home.jsp";
        }
        getServletContext().getRequestDispatcher(jsp).forward(request, response);
    }
}