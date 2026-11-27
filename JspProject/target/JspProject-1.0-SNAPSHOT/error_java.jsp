<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ include file="includes/header.jsp" %>
<h2>Something went wrong</h2>
<p class="warn"><%= exception.getMessage() %></p>
<p><a href="hub?action=home">Back to the home page</a></p>
<jsp:include page="includes/footer.jsp" />