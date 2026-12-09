# Task 4 — Build tools

This project uses Maven to build the four modules under `builders/`. The parent
reactor builds modules in dependency order: `utils`, `services`, `admin`, `web`.
The admin module produces a JAR; the web module produces a WAR. The web module
uses the `javax.servlet` API and is compatible with a Java EE-era servlet
container such as Tomcat 9.

## Prerequisites

- JDK 8 or later
- Maven 3.6 or later

## Build

Run from the `builders` directory:

```shell
mvn clean package
```

The parent Maven build discovers and builds every child module. The main
deliverables are:

- `admin/target/admin-1.0-SNAPSHOT.jar`
- `web/target/web-1.0-SNAPSHOT.war`

Other modules produce support JARs needed by the reactor.

To build a selected module and its required modules:

```shell
mvn -pl admin -am package
mvn -pl web -am package
```

## Run tests

Run all module tests from `builders/`:

```shell
mvn test
```

To run tests and package both deliverables:

```shell
mvn clean verify
```

Maven runs the existing JUnit 4 tests in each module during `test`. The
`test` phase does not create final packaged artifacts; use `package` or
`verify` when you also need the JAR and WAR.

## Other build tools

This homework is configured for Maven only. Ant/Ivy and Gradle scripts are not
included or required.
