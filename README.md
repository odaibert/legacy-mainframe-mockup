# Legacy Mainframe Stack — Runnable Mockup

> **TL;DR** — A realistic Java 8 / WebSphere / IBM DB2 application used as the **starting point** to demonstrate [GitHub Copilot Modernization](https://aka.ms/copilot-modernization). Clone it, run it, then let Copilot migrate it to modern Java + Azure PostgreSQL — and watch every step of the transformation.

---

## About This Demo

### What is this?

This repository is a **purpose-built demo application** designed to showcase how **GitHub Copilot Modernization** can migrate a legacy enterprise Java application to a modern stack.

It faithfully reproduces the technology footprint you find in real mainframe-adjacent Java workloads:

| Legacy technology | Why it matters for modernization |
|---|---|
| **Java 8** on WebSphere Application Server (WAS) | Oldest supported JDK; needs upgrade path to Java 17/21 |
| **IBM DB2** (z/OS flavour) via static **SQLJ** | Proprietary driver + bind-time SQL — biggest migration blocker |
| **Spring 5 XML config** + JSP views | Pre-Spring Boot, annotation-light configuration |
| **WAS SIBus** JMS | Vendor-locked messaging engine |
| **javax.\*** namespace APIs | Superseded by `jakarta.*` in Java EE 9+ |

### Requirements this demo addresses

This application was built to satisfy the following requirements sent for this showcase:

1. **Real, runnable legacy codebase** — not a toy hello-world; every subsystem (DB, JMS, mail, file I/O) is exercised so Copilot has real code to analyse.
2. **IBM DB2 dependency is explicit and deep** — static SQL via SQLJ, real `com.ibm.db2:jcc` driver, `PreparedStatement` patterns that map directly to DB2 SQL syntax — giving Copilot a non-trivial migration target.
3. **Azure PostgreSQL as the migration target** — the `ibm-db2-to-azure-postgresql` Copilot Modernization task replaces the DB2 driver, rewrites the DAO layer, updates Spring datasource config, and validates the build end-to-end.
4. **Auditable migration trail** — all Copilot Modernization artefacts (plan, progress, summary) are committed to `.github/modernize/` so the full transformation is visible in the repo history.

### How to use this demo

```
1. Clone this repo
2. Run the legacy app (follow the runbook below) ← you are here
3. Open GitHub Copilot in VS Code (agent mode)
4. Ask: "migrate ibm-db2-to-azure-postgresql"
5. Watch Copilot analyse, plan, migrate, validate, and commit
6. Compare the before/after diff on the appmod/* branch
```

> The migration artefacts from a completed run are already in [`.github/modernize/`](.github/modernize/). They give you a reference for what Copilot produces.

---

## Legacy Application — Runbook

> **TL;DR** — `source ./set-env.sh` → start DB2 + GreenMail containers → `mvn clean package && mvn liberty:run` → open http://localhost:9080/

A runnable mockup of a legacy **WebSphere Application Server / Db2 z/OS / SIBus / JSP**
application. It runs on macOS (Apple Silicon) where each subsystem uses its **real
library/component** mapped to a runnable equivalent — not a generic mock.

> Scope: the **application + its satellite services** only. Deployment / DevOps
> (CI/CD, CA Harvest, `db2sqljbind` bind pipeline, production WAS/z-OS topology) is
> intentionally out of scope. Authentication (Oracle Identity Manager) is stubbed.

### Component mapping

| Production component | Runnable equivalent (real library) |
|---|---|
| WAS 9 on z/OS | **Open Liberty** (WAS-family runtime) via `liberty-maven-plugin` |
| Java 8 (Java EE) | **Azul Zulu JDK 8** (native arm64) |
| Spring 5 | `spring-webmvc` / `spring-jms` 5.3.39 |
| Legacy JSP | Liberty `jsp-2.3` + JSTL 1.2 |
| Db2 on z/OS | **IBM Db2 Community** container (x86 under emulation) |
| Db2 Universal JDBC **Type 2** | real **`com.ibm.db2:jcc`** driver, connected Type‑4 locally* |
| Static SQL via **SQLJ** | DAO with `PreparedStatement` (same SQL); see `src/main/sqlj/Account.sqlj` |
| WAS **SIBus** JMS | Open Liberty embedded messaging engine (`wasJmsServer-1.0`) |
| JMS XML / **JAXB** | `javax.jms` TextMessage + JDK 8 JAXB |
| WAS mail → PSPC mailhub | Liberty `javaMail-1.6` provider → **GreenMail** SMTP |
| Mainframe MSFT landing pad | local filesystem directory |
| Oracle Identity Manager | `OimStubFilter` (out of scope) |

\* The real db2 jcc jar supports both Type‑2 and Type‑4. Type‑2 needs the Db2 client
native libraries (Db2 Connect), which are not available on macOS/Apple Silicon, so the
mockup connects Type‑4 (pure Java) to the same Db2. The SQL and driver are identical.

### Prerequisites

> **TL;DR** — You need macOS (Apple Silicon), Docker Desktop, Java 8 (Zulu arm64), and Maven.

- macOS (tested on Apple Silicon), Docker Desktop running.
- Java 8 (Zulu, arm64) and Maven. Use the helper:

```bash
source ./set-env.sh      # sets JAVA_HOME to the Zulu 8 arm64 JDK + Docker on PATH
```

### 1. Start the satellite services

> **TL;DR** — Start the DB2 and GreenMail containers, then wait for DB2 to report `Setup has completed`.

```bash
./satellites/db2/run-db2.sh           # Db2 — first boot takes several minutes
./satellites/mailhub/run-greenmail.sh # GreenMail "PSPC mailhub"

# wait until Db2 reports ready:
docker logs -f legacy-db2 | grep -m1 'Setup has completed'
```

### 2. Build and run the application

> **TL;DR** — `mvn clean package && mvn liberty:run`, then open http://localhost:9080/

```bash
source ./set-env.sh
mvn clean package          # builds legacy.war (Java 8 bytecode)
mvn liberty:run            # downloads Open Liberty 25.0.0.6 and runs the app
```

Open **http://localhost:9080/**.

### 3. Verify each subsystem (independent)

> **TL;DR** — Hit `/db`, `/jms`, `/mail`, and `/files` in the browser to confirm each subsystem is live.

| Page | What it proves |
|---|---|
| `/db` | Reads/inserts ACCOUNTS in **real Db2** through the real db2 jcc driver |
| `/jms` | Publishes an **XML** message to the Liberty **SIBus**-lineage queue; a listener consumes and **JAXB**-unmarshals it |
| `/mail` | Sends via the Liberty **mail provider** to the GreenMail mailhub — view at http://localhost:8080 |
| `/files` | Writes/lists files in the **MSFT landing pad** directory |

Useful checks:

```bash
# Db2 rows directly:
docker exec legacy-db2 su - db2inst1 -c 'db2 connect to TESTDB >/dev/null && db2 -x "SELECT * FROM ACCOUNTS"'

# Mail delivered to the mailhub (shows the full SMTP conversation):
docker logs --tail 20 legacy-mailhub
```

> First server start in this environment is slow (~2.5 min): Open Liberty
> verifies the freshly-unpacked runtime on Apple Silicon. Subsequent requests
> are fast. Watch readiness with: `grep -a CWWKF0011I target/liberty/wlp/usr/servers/defaultServer/logs/messages.log`

### 4. Stop

> **TL;DR** — Ctrl-C Liberty, then run the two stop scripts.

```bash
# Ctrl-C the Liberty process (or: mvn liberty:stop)
./satellites/db2/stop-db2.sh
./satellites/mailhub/stop-greenmail.sh
```

### Project layout

> **TL;DR** — Source is under `src/main/java/com/example/legacy/`. DB logic lives in `db/`, migration artefacts in `.github/modernize/`.

```
pom.xml                              Maven WAR (Java 8), Open Liberty plugin
src/main/liberty/config/server.xml   Liberty features + Db2 dataSource, JMS engine,
                                     mail session, landing-pad JNDI
src/main/java/com/example/legacy/
  security/OimStubFilter.java        OIM auth stub (out of scope)
  db/        AccountDao.java         SQLJ-style static SQL over real db2 jcc
  jms/       XmlMessageProducer.java + XmlMessageListener.java + model/OrderEvent.java (JAXB)
  mail/      MailService.java        real javax.mail
  files/     LandingPadService.java  MSFT landing pad file I/O
  web/       *Controller.java        Spring MVC controllers
src/main/sqlj/Account.sqlj           original SQLJ form (documentation only)
src/main/webapp/WEB-INF/             web.xml, Spring XML config, JSP views
satellites/db2 | satellites/mailhub  container start/stop scripts
.github/modernize/                   Copilot Modernization artefacts (plan, progress, summary)
```

---

## Copilot Modernization Artefacts

> **TL;DR** — See [`.github/modernize/`](.github/modernize/) for the full migration plan, progress log, and summary generated by GitHub Copilot Modernization when running the `ibm-db2-to-azure-postgresql` task.

The `.github/modernize/` directory is automatically populated by GitHub Copilot Modernization and contains:

| Artefact | Path | Description |
|---|---|---|
| Migration plan | `.github/modernize/code-migration/ibm-db2-to-azure-postgresql-*/` | Step-by-step plan generated before any code is touched |
| Progress log | `…/progress.md` | Live task tracker updated as each file is migrated |
| Summary report | `…/summary.md` | Final report: what changed, CVEs checked, tests run |

These artefacts are committed intentionally — they are part of the demo story and let you audit exactly what Copilot did.

---

## License

This project is for demonstration purposes. See individual dependency licenses for third-party components.
