---
name: API server routing
description: api-server artifact dev run command needs absolute paths because it runs from the artifact dir
---

The `artifacts/api-server/.replit-artifact/artifact.toml` `[services.development] run` command executes from the `artifacts/api-server/` directory, NOT the workspace root.

**Rule:** Always use absolute paths in the dev run command:
- Correct: `PORT=8080 java -jar /home/runner/workspace/artifacts/hospital-java/target/hospital-api.jar`
- Wrong: `PORT=8080 java -jar artifacts/hospital-java/target/hospital-api.jar`

**Why:** Discovered when Python and Java paths both failed with relative paths — the workflow CWD is the artifact's own directory.

**How to apply:** Any time the dev run command references a file outside `artifacts/api-server/`, use the full absolute path starting with `/home/runner/workspace/`.
