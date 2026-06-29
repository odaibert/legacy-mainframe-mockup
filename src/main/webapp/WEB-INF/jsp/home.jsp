<%@ include file="_header.jspf" %>
<div class="card">
  <h2>Runnable legacy stack mockup</h2>
  <p class="muted">Authenticated as <code>${pageContext.request.remoteUser}</code>
     &mdash; Oracle Identity Manager is stubbed (out of scope).</p>
  <p>Each page below exercises one subsystem using its <strong>real</strong> library/component:</p>
  <table>
    <tr><th>Subsystem</th><th>Real component used</th></tr>
    <tr><td>Db2 (SQLJ DAO)</td><td>IBM Db2 in Docker + real db2 jcc driver (Type-4); DAO mirrors SQLJ static SQL</td></tr>
    <tr><td>JMS + JAXB</td><td>Open Liberty embedded messaging engine (WAS SIBus lineage) + JDK JAXB</td></tr>
    <tr><td>Mail</td><td>Liberty javaMail provider &rarr; GreenMail (PSPC mailhub)</td></tr>
    <tr><td>Landing Pad</td><td>Local filesystem directory (Mainframe MSFT landing pad)</td></tr>
  </table>
  <p class="muted">Runtime: Spring 5 on Open Liberty (WAS-family), Java 8 (Zulu, arm64), legacy JSP UI.</p>
</div>
<%@ include file="_footer.jspf" %>
