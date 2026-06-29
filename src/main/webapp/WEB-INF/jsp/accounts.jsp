<%@ include file="_header.jspf" %>
<div class="card">
  <h2>Db2 &mdash; Accounts</h2>
  <p class="muted">Real IBM Db2 (Docker) accessed with the real db2 jcc driver. The DAO mirrors
     static SQL written in SQLJ (see <code>src/main/sqlj/Account.sqlj</code>).</p>
  <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
  <table>
    <tr><th>ID</th><th>Owner</th><th>Balance</th></tr>
    <c:forEach var="a" items="${accounts}">
      <tr><td>${a.id}</td><td><c:out value="${a.owner}"/></td><td>${a.balance}</td></tr>
    </c:forEach>
  </table>
  <c:if test="${empty accounts and empty error}">
    <p class="muted">No rows yet.</p>
  </c:if>
</div>
<div class="card">
  <h3>Insert account</h3>
  <form method="post" action="${pageContext.request.contextPath}/db">
    <p><input name="owner" placeholder="Owner" required></p>
    <p><input name="balance" placeholder="Balance e.g. 1234.56" required></p>
    <button type="submit">INSERT</button>
  </form>
</div>
<%@ include file="_footer.jspf" %>
