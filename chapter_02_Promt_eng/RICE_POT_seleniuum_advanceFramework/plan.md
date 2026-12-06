# Java Runtime Upgrade Plan

## Project

- **Name:** RICE_POT Selenium Advanced Framework
- **Build:** Maven
- **Current Java target:** Java 11 (`maven.compiler.release=11`)
- **Target runtime:** Java 25 LTS
- **Application type:** Selenium UI test automation using TestNG

## Objective

Upgrade the project from Java 11 to Java 25 LTS, and verify that it still compiles and that its Salesforce login test scenarios behave as intended. Preserve the existing Page Object Model, test behavior, and configuration contracts. Avoid unrelated framework or dependency changes.

## Evidence and Current Baseline

The project currently contains:

- `pom.xml`: Java release 11; Selenium 4.27.0; TestNG 7.10.2; WebDriverManager 5.9.2; Maven Compiler Plugin 3.13.0; Maven Surefire Plugin 3.5.2.
- `src/main/java/com/ricepot/salesforce/pages/LoginPage.java`: login controls, explicit waits, remember-me handling, browser validation, and success/error observations.
- `src/test/java/com/ricepot/salesforce/config/BaseTest.java`: Chrome setup and teardown, HTTPS login URL validation, optional headless mode, and environment configuration.
- `src/test/java/com/ricepot/salesforce/tests/InvalidLoginTest.java`: invalid-credential and blank-credential scenarios.
- `src/test/java/com/ricepot/salesforce/tests/ValidLoginTest.java`: valid login and remember-me scenarios.

No README, CI workflow, Maven wrapper, or other Java source files were found in the project root. The test suite interacts with the external Salesforce login site and starts Chrome through WebDriverManager.

## Scope

### Included

1. Establish and record a pre-upgrade build/test baseline.
2. Verify the project and Maven build plugins run on JDK 25.
3. Change the Maven compilation release to Java 25 after compatibility checks.
4. Make only compatibility-driven plugin or dependency changes.
5. Run compilation and the available UI tests under JDK 25.
6. Document how to select JDK 25 and provide required test configuration.

### Excluded

- Rewriting tests, changing Salesforce authentication behavior, or changing the Page Object Model.
- Adding new test scenarios, browser support, CI infrastructure, or a Maven wrapper.
- Rotating, adding, or committing Salesforce credentials.
- Upgrading Selenium, TestNG, or WebDriverManager unless a verified Java 25 incompatibility requires it.

## Constraints and Assumptions

- JDK 25 is the intended target because the request is to upgrade to the latest LTS runtime.
- The target JDK and Maven installation must be available in the execution environment; the project does not currently pin either through a wrapper or toolchain file.
- Valid-login verification requires `SALESFORCE_USERNAME` and `SALESFORCE_PASSWORD` supplied through the environment, plus an account permitted to log in. Credentials must not be added to source control.
- Browser tests require network access to Salesforce, a usable Chrome installation, and WebDriverManager access to its driver sources. External login changes, MFA, CAPTCHA, or service availability can affect test results independently of Java.
- Existing invalid-credential defaults are intentionally retained unless the project owner changes the test-data policy.

## Implementation Plan

### Phase 1 — Establish the baseline

1. Record the active Java and Maven versions and confirm the project currently builds with its existing Java target.
2. Run the existing Maven test suite with the current runtime. Record which tests pass, fail, or cannot run because credentials, browser setup, network access, or Salesforce behavior are unavailable.
3. Keep baseline findings separate from upgrade regressions; do not treat an external-service failure as a Java compatibility failure.

**Exit criteria:** Current project state and environment-dependent test limitations are recorded before changes.

### Phase 2 — Prepare Java 25 build execution

1. Install or select a JDK 25 distribution and verify `java -version` and `javac -version`.
2. Configure the local build environment to use that JDK (for example, `JAVA_HOME` and `PATH`); do not change unrelated machine-wide settings as part of the project change.
3. Run Maven with JDK 25 while the project still compiles for Java 11. This isolates build-tool/runtime compatibility from source-target changes.
4. If Maven Compiler Plugin 3.13.0 or Surefire Plugin 3.5.2 fails specifically under JDK 25, identify the failing component and update only that plugin to a version that supports JDK 25. Re-run the failing build step.

**Exit criteria:** Maven can execute the existing project under JDK 25 with the current Java release target, or any necessary build-plugin compatibility issue is resolved.

### Phase 3 — Change the project compilation target

1. Change `<maven.compiler.release>` in `pom.xml` from `11` to `25`; keep the compiler plugin configuration referencing that property.
2. Compile all production and test sources with JDK 25.
3. Resolve only errors introduced by the Java 25 source/API/compiler transition. Preserve Selenium and TestNG behavior and avoid unrelated refactoring.
4. Do not upgrade library versions preemptively. If compilation or runtime evidence identifies a dependency incompatibility, update the smallest affected dependency and record the reason in the change summary.

**Exit criteria:** A clean Maven compile succeeds using JDK 25 and the Java 25 release target.

### Phase 4 — Verify test behavior on Java 25

1. Run the complete Maven test suite under JDK 25 with the required browser and network available.
2. Verify all four existing scenarios:
   - valid credentials navigate away from the Salesforce login page;
   - invalid credentials display a non-empty login error;
   - blank credentials are rejected by browser validation;
   - remember-me can be selected and cleared.
3. Run the valid-login test only when the required environment variables are securely configured.
4. If a UI test fails, classify it as a Java/build regression only after checking test output, browser/driver setup, credentials, and Salesforce availability against the baseline.

**Exit criteria:** Existing scenarios pass under Java 25, or any remaining environment-dependent failures are explained and shown not to be caused by the runtime change.

### Phase 5 — Document and finalize

1. Add concise project usage documentation for the required JDK 25, Maven invocation, Chrome/WebDriver prerequisites, optional `HEADLESS=true`, and required valid-login environment variables. Do not include secret values.
2. Verify the final `pom.xml` has Java release 25 and no incidental dependency/plugin changes.
3. Perform a clean validation run and review the final diff for scope and accidental credential exposure.

**Exit criteria:** A new developer can determine the required Java runtime and run the test suite without relying on undocumented local state.

## Task Breakdown and Dependencies

| ID | Task | Depends on | Completion evidence |
|---|---|---|---|
| T001 | Capture Java/Maven versions and baseline Maven build/test results | — | Baseline result and environment limitations recorded |
| T002 | Select JDK 25 and run the current Java 11-target build on it | T001 | Maven executes on JDK 25; compatibility failures identified |
| T003 | Update only build plugins proven incompatible with JDK 25, if needed | T002 | Build plugins execute successfully on JDK 25 |
| T004 | Set `maven.compiler.release` to 25 in `pom.xml` | T002, T003 | Maven configuration targets Java 25 |
| T005 | Compile project sources and address Java 25-specific compile failures | T004 | Clean compile succeeds with JDK 25 |
| T006 | Update dependencies only if Java 25 incompatibility is demonstrated | T005 | Any required update has a recorded compatibility justification |
| T007 | Run and assess the existing Salesforce login scenarios under JDK 25 | T005, T006 | Test results cover all runnable scenarios |
| T008 | Document JDK 25 setup and safe test configuration | T007 | Usage documentation explains runtime and environment prerequisites |
| T009 | Run final clean verification and review scope/secrets | T008 | Final build/test evidence and change review complete |

## Validation Commands

Run from the project root in a shell configured to use JDK 25:

```powershell
java -version
javac -version
mvn -version
mvn clean compile
mvn clean test
```

For the valid-login scenario, provide `SALESFORCE_USERNAME` and `SALESFORCE_PASSWORD` through the process environment before running `mvn clean test`. Do not put credentials in the POM, test sources, documentation, or command history. The `HEADLESS` environment variable may be set to `true` for headless Chrome runs.

## Acceptance Criteria

- Maven reports JDK 25 as the runtime used for the build.
- The POM configures compilation with Java release 25.
- `mvn clean compile` succeeds without unrelated source changes.
- The existing TestNG scenarios pass under JDK 25 when their external prerequisites are available; any blocked scenarios have a specific, evidenced environmental cause.
- Existing Selenium behavior, test names, and configuration variable names remain unchanged.
- Any plugin or dependency version changes are limited to verified compatibility needs.
- No credentials or other secrets are introduced into tracked files.
- The project documents the JDK 25 and UI-test prerequisites.

## Risks and Mitigations

| Risk | Mitigation |
|---|---|
| Maven or a plugin does not support execution on JDK 25 | Validate execution with the existing target first; update only the incompatible build plugin. |
| Java 25 compilation exposes source or dependency incompatibility | Change the release target only after build runtime validation; use compiler/test output to constrain fixes. |
| Salesforce blocks automated or test-account login | Compare against the baseline and report service/MFA/CAPTCHA limitations separately from runtime regressions. |
| Valid-login credentials are missing or unsafe to expose | Supply them through environment variables; skip or mark that scenario blocked if unavailable. |
| Browser/driver or network setup prevents UI tests | Record prerequisites and distinguish infrastructure failures from Java failures. |

## Rollback

If Java 25 compilation or runtime validation reveals unresolved regressions, revert only the Java-release and compatibility changes made for this upgrade, restoring `maven.compiler.release` to 11 and any changed plugin/dependency versions to their recorded baseline. Preserve unrelated user changes. Do not claim the upgrade complete until the acceptance criteria are met.
