<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:17 PM
  To change this template use File | Settings | File Templates.
--%>
<%
    String hRole = (String) session.getAttribute("role");
    String hName = (String) session.getAttribute("name");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <base href="<%= request.getContextPath() %>/">
    <title>Commission Hub</title>
    <link rel="stylesheet" href="styles.css">
</head>
<body>
<div class="header">
    <b>Commission Hub</b>
    <a href="home">Home</a>
    <a href="overview">Artist Overview</a>
    <% if (hRole == null) { %>
    <a href="login">Login</a>
    <% } else { %>
    <a href="request">Request Hub</a>
    <% if (hRole.equals("artist")) { %>
    <a href="dashboard">Dashboard</a>
    <% } %>
    | Hi, <%= hName %> <a href="login?action=logout">Logout</a>
    <% } %>
</div>