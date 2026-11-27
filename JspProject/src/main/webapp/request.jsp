<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:16 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" import="hub.*, java.util.List, java.util.Map" %>
<%@ include file="includes/header.jsp" %>
<%
    List<Commission> outgoing = (List<Commission>) request.getAttribute("outgoing");
    List<Commission> incoming = (List<Commission>) request.getAttribute("incoming");
    Map<String, String> names = (Map<String, String>) request.getAttribute("artistNames");
    String view = (String) request.getAttribute("view");
    boolean ongoing = view.equals("ongoing");
%>
<h2>Request Hub</h2>
<p>
    <% if (ongoing) { %><b>Ongoing</b><% } else { %><a href="hub?action=requestHub&view=ongoing">Ongoing</a><% } %>
    |
    <% if (!ongoing) { %><b>Past</b><% } else { %><a href="hub?action=requestHub&view=past">Past</a><% } %>
</p>
<p>To make a new request, open an artist's page from the <a href="hub?action=home">home page</a>.</p>

<h3>My Outgoing Requests (<%= view %>)</h3>
<table border="1" cellpadding="4">
    <tr><th>Artist</th><th>Description</th><th>Status</th><th></th></tr>
    <% for (Commission c : outgoing) { %>
    <tr>
        <td><a href="hub?action=artist&id=<%= c.getArtistId() %>"><%= names.get(c.getArtistId()) %></a></td>
        <td><%= c.getDescription() %></td>
        <td><%= c.getStatus() %></td>
        <td><% if (c.isOngoing()) { %>
            <a href="hub?action=cancel&id=<%= c.getId() %>">Cancel</a><% } %></td>
    </tr>
    <% } %>
</table>

<% if (session.getAttribute("artist") != null) { %>
<h3>Requests To Me (<%= view %>)</h3>
<table border="1" cellpadding="4">
    <tr><th>Client</th><th>Description</th><th>Status</th><th></th></tr>
    <% for (Commission c : incoming) { %>
    <tr>
        <td><%= c.getClient() %></td>
        <td><%= c.getDescription() %></td>
        <td><%= c.getStatus() %></td>
        <td><% if (c.isOngoing()) { %>
            <a href="hub?action=cancel&id=<%= c.getId() %>">Cancel</a><% } %></td>
    </tr>
    <% } %>
</table>
<% } %>
<jsp:include page="includes/footer.jsp" />