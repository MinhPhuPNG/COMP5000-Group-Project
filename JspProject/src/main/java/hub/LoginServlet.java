package hub;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;

public class LoginServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("logout".equals(request.getParameter("action"))) {
            request.getSession().invalidate();
            response.sendRedirect("home");
            return;
        }
        request.setAttribute("savedUser", getSavedUser(request));
        getServletContext().getRequestDispatcher("/login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            showError(request, response, "Please enter a username and password.", username);
            return;
        }
        username = username.trim();

        ArtistIO io = new ArtistIO(getServletContext());
        String id = null, role = null, name = null;
        Artist a = io.findArtistByUsername(username);
        if (a != null && a.getPassword().equals(password)) {
            id = a.getId();
            role = "artist";
            name = a.getName();
        } else {
            String[] c = io.findCustomer(username);
            if (c != null && c[1].equals(password)) {
                id = c[0];
                role = "customer";
                name = username;
            }
        }
        if (id == null) {
            showError(request, response, "Wrong username or password.", username);
            return;
        }

        HttpSession session = request.getSession();
        session.setAttribute("userId", id);
        session.setAttribute("role", role);
        session.setAttribute("name", name);

        Cookie cookie = new Cookie("rememberUser", URLEncoder.encode(username, "UTF-8"));
        cookie.setPath("/");
        if (request.getParameter("remember") != null) {
            cookie.setMaxAge(60 * 60 * 24 * 30);
        } else {
            cookie.setMaxAge(0);
        }
        response.addCookie(cookie);

        if (role.equals("artist")) {
            response.sendRedirect("dashboard");
        } else {
            response.sendRedirect("request");
        }
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           String message, String username) throws ServletException, IOException {
        request.setAttribute("error", message);
        request.setAttribute("savedUser", username);
        getServletContext().getRequestDispatcher("/login.jsp").forward(request, response);
    }

    private String getSavedUser(HttpServletRequest request) throws IOException {
        Cookie[] cookies = request.getCookies();   // null if no cookies were sent
        if (cookies != null) {
            for (Cookie c : cookies) {
                if (c.getName().equals("rememberUser")) {
                    return URLDecoder.decode(c.getValue(), "UTF-8");
                }
            }
        }
        return "";
    }
}