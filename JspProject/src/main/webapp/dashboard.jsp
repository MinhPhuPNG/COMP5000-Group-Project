<%--
  Created by IntelliJ IDEA.
  User: phuongnguyen
  Date: 11/25/26
  Time: 5:17 PM
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ include file="includes/header.jsp" %>
<h2>Dashboard - ${me.name}</h2>
<p class="warn">${error}</p>

<form action="dashboard" method="post" onsubmit="return checkProfile(this)">
    Bio:<br>
    <textarea name="bio" rows="3">${me.bio}</textarea><br>
    Guidelines:<br>
    <textarea name="guidelines" rows="3">${me.guidelines}</textarea><br>
    Lowest price: $<input type="text" name="minPrice" value="${me.minPrice}"><br>
    Highest price: $<input type="text" name="maxPrice" value="${me.maxPrice}"><br><br>
    <input type="submit" value="Save">
</form>
<p><a href="request">Go to my requests</a></p>

<script>
    function checkProfile(f) {
        var lo = Number(f.minPrice.value);
        var hi = Number(f.maxPrice.value);
        if (f.minPrice.value.trim() == "" || f.maxPrice.value.trim() == "" || isNaN(lo) || isNaN(hi)) {
            alert("Prices must be numbers.");
            return false;
        }
        if (lo < 0 || hi < lo) {
            alert("Prices must be 0 or more, and the highest at least the lowest.");
            return false;
        }
        return true;
    }
</script>
<jsp:include page="includes/footer.jsp" />