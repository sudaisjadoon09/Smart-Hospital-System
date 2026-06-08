---
name: Java backend setup
description: Java fat JAR backend at artifacts/hospital-java; rebuild required after code changes
---

The Java backend is at `artifacts/hospital-java/`. It is a Maven project that builds to a single fat JAR via the Shade plugin.

**Rule:** After editing any `.java` file, must rebuild before restarting the workflow:
```
cd artifacts/hospital-java && mvn -q package -DskipTests
```
Then restart the `artifacts/api-server: API Server` workflow.

**Why:** The api-server workflow runs `java -jar .../target/hospital-api.jar`. The JAR is a compiled artifact — Java source changes are not picked up until rebuilt.

**How to apply:** Whenever the user or agent edits a `.java` file in `artifacts/hospital-java/src/`, always run the mvn build command before restarting the workflow.
