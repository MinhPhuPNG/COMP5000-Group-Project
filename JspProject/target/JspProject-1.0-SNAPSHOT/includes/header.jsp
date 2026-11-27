<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:17 PM
  To change this template use File | Settings | File Templates.
--%>
<%
    String hdrUser = (String) session.getAttribute("user");
    Object hdrArtist = session.getAttribute("artist");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Commission Hub</title>
    <style>
        body { font-family: sans-serif; margin: 20px; }
        .header, .footer { background: #eee; padding: 10px; }
        .grid { display: flex; flex-wrap: wrap; gap: 15px; }
        .thumb { width: 160px; border: 1px solid #ccc; padding: 10px;
            text-decoration: none; color: black; text-align: center; }
        .pic { background: #8ab; color: white; font-size: 48px; height: 100px; line-height: 100px; }
        .warn { color: red; }
    </style>
</head>
<body>
<div class="header">
    <b>Commission Hub</b> |
    <a href="hub?action=home">Home</a> |
    <a href="hub?action=requestHub">Request Hub</a>
    <% if (hdrArtist != null) { %> | <a href="hub?action=dashboard">Dashboard</a> <% } %>
    <% if (hdrUser == null) { %> | <a href="login.jsp">Login</a>
    <% } else { %> | Hi, <%= hdrUser %> | <a href="hub?action=logout">Logout</a> <% } %>
</div>