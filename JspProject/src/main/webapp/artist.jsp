<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:16 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" import="hub.Artist, java.util.List" %>
<%@ include file="includes/header.jsp" %>
<%
    Artist artist = (Artist) request.getAttribute("artist");
    Artist loggedIn = (Artist) session.getAttribute("artist");
    boolean isMe = loggedIn != null && loggedIn.getId().equals(artist.getId());
%>
<h2><%= artist.getName() %></h2>
<p><%= artist.getBio() %></p>
<h3>Guidelines</h3>
<p><%= artist.getGuidelines() %></p>
<h3>Price</h3>
<p>From $<%= String.format("%.2f", artist.getPrice()) %></p>

<h3>Request a commission from <%= artist.getName() %></h3>
<p class="warn">${error}</p>
<% if (hdrUser == null) { %>
<p><a href="login.jsp">Log in</a> to request a commission.</p>
<% } else if (isMe) { %>
<p>This is your own page.</p>
<% } else { %>
<form action="hub" method="post">
    <input type="hidden" name="action" value="submitRequest">
    <input type="hidden" name="artistId" value="<%= artist.getId() %>">
    Describe what you want:<br>
    <textarea name="description" rows="4" cols="40"></textarea><br>
    <input type="submit" value="Send Request">
</form>
<% } %>

<h3>Reviews (<%= artist.getAverageRating() %>)</h3>
<%
    List<String[]> reviews = artist.getReviews();
    for (String[] r : reviews) {
%>
<p><b><%= r[0] %>/5</b> - <%= r[1] %></p>
<% } %>
<jsp:include page="includes/footer.jsp" />