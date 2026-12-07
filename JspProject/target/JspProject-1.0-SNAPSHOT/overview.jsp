<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="includes/header.jsp" %>
<h2>Artist Overview</h2>
<p>
    <a href="overview?mode=all">All artists</a> |
    <a href="overview?mode=open">Only artists with open requests</a>
    (showing: ${mode})
</p>
${table}
<jsp:include page="includes/footer.jsp" />