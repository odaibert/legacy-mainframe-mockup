<%@ include file="_header.jspf" %>
<div class="card">
  <h2>MSFT Landing Pad &mdash; file I/O</h2>
  <p class="muted">The Mainframe MSFT landing pad is represented by this local directory:<br>
     <code>${root}</code></p>
  <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
  <table>
    <tr><th>File</th></tr>
    <c:forEach var="f" items="${files}"><tr><td><c:out value="${f}"/></td></tr></c:forEach>
  </table>
  <c:if test="${empty files and empty error}"><p class="muted">No files yet.</p></c:if>
</div>
<div class="card">
  <h3>Write file</h3>
  <form method="post" action="${pageContext.request.contextPath}/files">
    <p><input name="name" placeholder="filename.txt" value="msft-export.txt" required></p>
    <p><textarea name="content" rows="4">payload retrieved from the MSFT landing pad</textarea></p>
    <button type="submit">WRITE</button>
  </form>
</div>
<%@ include file="_footer.jspf" %>
