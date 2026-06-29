<%@ include file="_header.jspf" %>
<div class="card">
  <h2>Mail &mdash; send via Liberty mail provider &rarr; GreenMail (PSPC mailhub)</h2>
  <p class="muted">Real <code>javax.mail</code> using the Liberty mail provider. Confirm delivery with
     <code>docker logs --tail 20 legacy-mailhub</code> (GreenMail API on <code>http://localhost:8080/api</code>).</p>
  <c:if test="${sent}"><p class="ok">Message handed to the mailhub.</p></c:if>
  <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
  <form method="post" action="${pageContext.request.contextPath}/mail">
    <p><input name="to" placeholder="to@pspc.local" value="ops@pspc.local" required></p>
    <p><input name="subject" placeholder="Subject" value="Nightly batch complete" required></p>
    <p><textarea name="body" rows="4">Nightly batch finished successfully.</textarea></p>
    <button type="submit">SEND</button>
  </form>
</div>
<%@ include file="_footer.jspf" %>
