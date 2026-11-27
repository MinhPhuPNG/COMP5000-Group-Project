package hub;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;

public class Servlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if (action == null) action = "home";

        String xmlPath = getServletContext().getRealPath("/WEB-INF/artists.xml");
        String xsdPath = getServletContext().getRealPath("/WEB-INF/schema.xsd");
        String xslPath = getServletContext().getRealPath("/WEB-INF/artists.xsl");
        ArtistIO io = new ArtistIO(xmlPath, xsdPath);

        HttpSession session = request.getSession();
        String user = (String) session.getAttribute("user");
        Artist me = (Artist) session.getAttribute("artist");
        String url;

        switch (action) {
            case "home":
                try {
                    Transformer t = TransformerFactory.newInstance()
                            .newTransformer(new StreamSource(xslPath));
                    StringWriter out = new StringWriter();
                    t.transform(new StreamSource(xmlPath), new StreamResult(out));
                    request.setAttribute("thumbs", out.toString());
                } catch (Exception e) {
                    throw new ServletException(e);
                }
                url = "/index.jsp";
                break;

            case "artist":
                Artist a = io.findArtist(request.getParameter("id"));
                if (a == null) throw new ServletException("Unknown artist");
                request.setAttribute("artist", a);
                url = "/artist.jsp";
                break;

            case "login":
                String username = request.getParameter("username");
                String password = request.getParameter("password");
                if (username == null || username.trim().isEmpty()) {
                    request.setAttribute("error", "Please enter a username.");
                    url = "/login.jsp";
                    break;
                }
                username = username.trim();
                Artist found = io.findByUsername(username);
                if (found != null && !found.getPassword().equals(password)) {
                    request.setAttribute("error", "Wrong password.");
                    url = "/login.jsp";
                    break;
                }
                session.setAttribute("user", username);
                session.setAttribute("artist", found);   // null for customers
                response.sendRedirect(found != null ? "hub?action=dashboard" : "hub?action=requestHub");
                return;

            case "logout":
                session.invalidate();
                response.sendRedirect("hub?action=home");
                return;

            case "requestHub":
                if (user == null) { response.sendRedirect("login.jsp"); return; }
                loadHubData(request, io, user, me, request.getParameter("view"));
                url = "/request.jsp";
                break;

            case "submitRequest":
                if (user == null) { response.sendRedirect("login.jsp"); return; }
                Artist target = io.findArtist(request.getParameter("artistId"));
                if (target == null) throw new ServletException("Unknown artist");
                String err;
                if (me != null && me.getId().equals(target.getId())) {
                    err = "You can't request a commission from yourself.";
                } else {
                    err = io.addCommission(target.getId(), user, request.getParameter("description"));
                }
                if (err != null) {
                    request.setAttribute("error", err);
                    request.setAttribute("artist", target);
                    url = "/artist.jsp";
                    break;
                }
                response.sendRedirect("hub?action=requestHub");
                return;

            case "cancel":
                if (user == null) { response.sendRedirect("login.jsp"); return; }
                Commission c = io.findCommission(request.getParameter("id"));
                if (c != null && c.isOngoing() && (user.equals(c.getClient())
                        || (me != null && me.getId().equals(c.getArtistId())))) {
                    io.setStatus(c.getId(), "cancelled");
                }
                response.sendRedirect("hub?action=requestHub");
                return;

            case "accept":
                Commission ac = io.findCommission(request.getParameter("id"));
                if (me != null && ac != null && ac.getStatus().equals("pending")
                        && me.getId().equals(ac.getArtistId())) {
                    io.setStatus(ac.getId(), "accepted");
                }
                response.sendRedirect("hub?action=dashboard");
                return;

            case "complete":
                Commission cc = io.findCommission(request.getParameter("id"));
                if (me != null && cc != null && cc.getStatus().equals("accepted")
                        && me.getId().equals(cc.getArtistId())) {
                    io.setStatus(cc.getId(), "completed");
                }
                response.sendRedirect("hub?action=dashboard");
                return;

            case "dashboard":
                if (me == null) { response.sendRedirect("login.jsp"); return; }
                loadHubData(request, io, user, me, "ongoing");
                url = "/dashboard.jsp";
                break;

            case "saveProfile":
                if (me == null) { response.sendRedirect("login.jsp"); return; }
                String e2 = io.saveProfile(me.getId(), request.getParameter("bio"),
                        request.getParameter("guidelines"), request.getParameter("price"));
                if (e2 != null) {
                    request.setAttribute("error", e2);
                    loadHubData(request, io, user, me, "ongoing");
                    url = "/dashboard.jsp";
                    break;
                }
                response.sendRedirect("hub?action=dashboard");
                return;

            default:
                throw new ServletException("Unknown action: " + action);
        }
        getServletContext().getRequestDispatcher(url).forward(request, response);
    }

    // Puts what request.jsp and dashboard.jsp need into request attributes.
    // view = "ongoing" (pending/accepted) or "past" (completed/cancelled)
    private void loadHubData(HttpServletRequest request, ArtistIO io, String user,
                             Artist me, String view) {
        boolean past = "past".equals(view);
        List<Commission> outgoing = new ArrayList<>();
        List<Commission> incoming = new ArrayList<>();
        for (Commission c : io.getCommissions()) {
            if (c.isOngoing() == past) continue;   // skip the other tab's requests
            if (c.getClient().equals(user)) outgoing.add(c);
            if (me != null && c.getArtistId().equals(me.getId())) incoming.add(c);
        }
        Map<String, String> names = new HashMap<>();
        for (Artist a : io.getArtists()) names.put(a.getId(), a.getName());

        request.setAttribute("view", past ? "past" : "ongoing");
        request.setAttribute("artistNames", names);
        request.setAttribute("outgoing", outgoing);
        request.setAttribute("incoming", incoming);
        if (me != null) request.setAttribute("me", io.findArtist(me.getId())); // fresh copy
    }
}