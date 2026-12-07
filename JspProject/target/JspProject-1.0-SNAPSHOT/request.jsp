<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:16 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" import="hub.Commission, java.util.List, java.util.Map" %>
<%@ include file="includes/header.jsp" %>
<%
    List<Commission> list = (List<Commission>) request.getAttribute("list");
    Map<String, String> names = (Map<String, String>) request.getAttribute("names");
    boolean ongoing = "ongoing".equals(request.getAttribute("view"));
    boolean isArtist = "artist".equals(hRole);
%>
<h2>Request Hub</h2>
<p>
    <% if (ongoing) { %><b>Ongoing</b><% } else { %><a href="request?view=ongoing">Ongoing</a><% } %> |
    <% if (!ongoing) { %><b>Past</b><% } else { %><a href="request?view=past">Past</a><% } %>
</p>
<% if (!isArtist) { %>
<p>To make a new request, go to an artist's page from the <a href="home">home page</a>.</p>
<% } %>

<div class="scroll">
    <table>
        <tr>
            <th><%= isArtist ? "Client" : "Artist" %></th>
            <th>Description</th>
            <th>Status</th>
            <th>Actions</th>
        </tr>
        <% for (Commission c : list) {
            String other = names.get(isArtist ? c.getCustomerId() : c.getArtistId());
            String link = "request?id=" + c.getId() + "&action=";
        %>
        <tr>
            <td><%= other %></td>
            <td><%= c.getDescription() %></td>
            <td><%= c.getStatusLabel() %></td>
            <td>
                <% if (isArtist && c.getStatus().equals("waiting")) { %>
                <a href="<%= link %>accept">Accept</a>
                <% } else if (isArtist && c.getStatus().equals("accepted")) { %>
                <a href="<%= link %>start">Start work</a>
                <% } else if (isArtist && c.getStatus().equals("in-progress")) { %>
                <a href="<%= link %>finish">Mark finished</a>
                <% } %>
                <% if (c.isOngoing()) { %>
                <a href="<%= link %>cancel">Cancel</a>
                <% } %>
            </td>
        </tr>
        <% } %>
    </table>
</div>
<jsp:include page="includes/footer.jsp" />