<%@ page contentType="text/html;charset=UTF-8" %>
<% if (request.getAttribute("thumbs") == null) { response.sendRedirect("hub?action=home"); return; } %>
<%@ include file="includes/header.jsp" %>
<h2>Featured Artists</h2>
<%= request.getAttribute("thumbs") %>
<jsp:include page="includes/footer.jsp" />