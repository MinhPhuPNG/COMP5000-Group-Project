<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:17 PM
  To change this template use File | Settings | File Templates.
--%>
<h3>Ongoing Requests</h3>
<table border="1" cellpadding="4">
    <tr><th>Client</th><th>Description</th><th>Status</th><th></th></tr>
    <% for (Commission c : incoming) { %>
    <tr>
        <td><%= c.getClient() %></td>
        <td><%= c.getDescription() %></td>
        <td><%= c.getStatus() %></td>
        <td>
            <% if (c.getStatus().equals("pending")) { %>
            <a href="hub?action=accept&id=<%= c.getId() %>">Accept</a> |
            <% } %>
            <% if (c.getStatus().equals("accepted")) { %>
            <a href="hub?action=complete&id=<%= c.getId() %>">Mark complete</a> |
            <% } %>
            <a href="hub?action=cancel&id=<%= c.getId() %>">Cancel</a>
        </td>
    </tr>
    <% } %>
</table>
<p><a href="hub?action=requestHub&view=past">See past requests</a></p>