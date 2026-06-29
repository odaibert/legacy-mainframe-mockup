<%@ include file="_header.jspf" %>
<div class="card">
  <h2>JMS + JAXB &mdash; publish XML to the SIBus queue</h2>
  <p class="muted">Spring JMS publishes onto the Open Liberty embedded messaging engine
     (WAS SIBus lineage). The payload is marshalled to XML with JAXB; the listener
     consumes it and unmarshals it back.</p>
  <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
  <form method="post" action="${pageContext.request.contextPath}/jms">
    <p><input name="orderId" placeholder="Order ID" value="ORD-1001" required></p>
    <p><input name="customer" placeholder="Customer" value="ACME Corp" required></p>
    <p><input name="amount" placeholder="Amount" value="250.00" required></p>
    <button type="submit">PUBLISH XML MESSAGE</button>
  </form>
  <c:if test="${not empty sentXml}">
    <h4>Sent XML payload</h4>
    <pre><c:out value="${sentXml}"/></pre>
  </c:if>
</div>
<div class="card">
  <h3>Consumed messages <span class="muted">(reload after publishing &mdash; consumption is asynchronous)</span></h3>
  <c:choose>
    <c:when test="${empty received}"><p class="muted">None consumed yet.</p></c:when>
    <c:otherwise>
      <ul>
        <c:forEach var="r" items="${received}"><li><c:out value="${r}"/></li></c:forEach>
      </ul>
    </c:otherwise>
  </c:choose>
</div>
<%@ include file="_footer.jspf" %>
