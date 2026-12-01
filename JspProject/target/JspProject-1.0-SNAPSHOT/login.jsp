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
<form action="login" method="post" onsubmit="return checkLogin(this)">
    Username:<br>
    <input type="text" name="username" value="${savedUser}"><br>
    Password:<br>
    <input type="password" name="password"><br>
    <input type="checkbox" name="remember" ${empty savedUser ? "" : "checked"}> Remember me<br><br>
    <input type="submit" value="Login">
</form>

<script>
    function checkLogin(f) {
        if (f.username.value.trim() == "" || f.password.value == "") {
            alert("Please enter a username and password.");
            return false;
        }
        return true;
    }
</script>
<jsp:include page="includes/footer.jsp" />