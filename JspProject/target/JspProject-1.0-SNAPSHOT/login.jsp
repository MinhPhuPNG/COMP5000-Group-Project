<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:16 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="includes/header.jsp" %>
<h2>Login</h2>
<p class="warn">${error}</p>
<form action="hub" method="post">
    <input type="hidden" name="action" value="login">
    Username: <input type="text" name="username"><br>
    Password: <input type="password" name="password"> (artists only)<br>
    <input type="submit" value="Login">
</form>
<jsp:include page="includes/footer.jsp" />