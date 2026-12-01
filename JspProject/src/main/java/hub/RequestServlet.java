package hub;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class RequestServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession();
        String userId = (String) session.getAttribute("userId");
        String role = (String) session.getAttribute("role");
        if (userId == null) {
            response.sendRedirect("login");
            return;
        }

        ArtistIO io = new ArtistIO(getServletContext());
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        String id = request.getParameter("id");
        Commission c = null;
        if (id != null) {
            c = io.findRequest(id);
        }
        boolean isMyArtistRequest = c != null && role.equals("artist") && c.getArtistId().equals(userId);
        boolean isMyCustomerRequest = c != null && role.equals("customer") && c.getCustomerId().equals(userId);

        if (action.equals("send")) {
            Artist a = io.findArtist(request.getParameter("artistId"));
            if (a == null) {
                throw new ServletException("There is no artist with that id.");
            }
            String description = request.getParameter("description");
            String error;
            if (!role.equals("customer")) {
                error = "Only customers can send requests.";
            } else if (description == null || description.trim().length() < 10) {
                error = "Please describe your request (at least 10 characters).";
            } else {
                error = io.addRequest(a.getId(), userId, description);
            }
            if (error != null) {
                request.setAttribute("error", error);
                request.setAttribute("artist", a);
                getServletContext().getRequestDispatcher("/artist.jsp").forward(request, response);
                return;
            }
        } else if (action.equals("cancel")) {
            if ((isMyArtistRequest || isMyCustomerRequest) && c.isOngoing()) {
                io.removeRequest(id);
            }
        } else if (action.equals("accept")) {
            if (isMyArtistRequest && c.getStatus().equals("waiting")) {
                io.setStatus(id, "accepted");
            }
        } else if (action.equals("start")) {
            if (isMyArtistRequest && c.getStatus().equals("accepted")) {
                io.setStatus(id, "in-progress");
            }
        } else if (action.equals("finish")) {
            if (isMyArtistRequest && c.getStatus().equals("in-progress")) {
                io.setStatus(id, "finished");
            }
        } else if (action.equals("list")) {
            boolean past = "past".equals(request.getParameter("view"));
            List<Commission> list = new ArrayList<>();
            for (Commission x : io.getRequests()) {
                boolean mine;
                if (role.equals("artist")) {
                    mine = x.getArtistId().equals(userId);
                } else {
                    mine = x.getCustomerId().equals(userId);
                }
                if (mine && x.isOngoing() != past) {
                    list.add(x);
                }
            }
            request.setAttribute("view", past ? "past" : "ongoing");
            request.setAttribute("list", list);
            request.setAttribute("names", io.getNames());
            getServletContext().getRequestDispatcher("/request.jsp").forward(request, response);
            return;
        } else {
            throw new ServletException("Unknown action: " + action);
        }

        response.sendRedirect("request");
    }
}