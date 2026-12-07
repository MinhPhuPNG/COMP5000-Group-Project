<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:16 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" import="hub.Artist" %>
<%@ include file="includes/header.jsp" %>
<% Artist artist = (Artist) request.getAttribute("artist"); %>
<h2>${artist.name}</h2>
<p>${artist.bio}</p>

<div class="works">
    <% for (String file : artist.getWorks()) { %>
    <img src="artwork/<%= file %>" alt="artwork">
    <% } %>
</div>

<h3>Guidelines</h3>
<p>${artist.guidelines}</p>

<h3>Prices</h3>
<p>$<%= String.format("%.2f", artist.getMinPrice()) %> - $<%= String.format("%.2f", artist.getMaxPrice()) %></p>

<h3>Request a commission</h3>
<p class="warn">${error}</p>
<% if (hRole == null) { %>
<p><a href="login">Log in</a> to send a request.</p>
<% } else if (hRole.equals("artist")) { %>
<p>Only customers can send requests.</p>
<% } else { %>
<form action="request" method="post" onsubmit="return checkDescription(this)">
    <input type="hidden" name="action" value="send">
    <input type="hidden" name="artistId" value="${artist.id}">
    Describe what you want:<br>
    <textarea name="description" rows="4"></textarea><br>
    <input type="submit" value="Send Request">
</form>
<% } %>

<h3>Reviews (${artist.averageRating})</h3>
<% for (String[] r : artist.getReviews()) { %>
<p><b><%= r[0] %>/5</b> - <%= r[1] %></p>
<% } %>

<script>
    function checkDescription(f) {
        if (f.description.value.trim().length < 10) {
            alert("Please describe your request (at least 10 characters).");
            return false;
        }
        return true;
    }
</script>
<jsp:include page="includes/footer.jsp" />