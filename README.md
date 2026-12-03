# ShiftFair

Lernprojekt für fachliche Java-Entwicklung: Personal, Dienstplanung, Arbeitszeiterfassung und Trinkgeldabrechnung. Die verbindliche Roadmap und der Lernvertrag stehen in [`AGENTS.md`](AGENTS.md).

## Voraussetzungen

- JDK 25 (LTS). Die `JAVA_HOME`-Variable sollte darauf zeigen.
- Internetzugriff beim ersten Build: Der Maven Wrapper lädt Maven 3.9.16 herunter.

Eine lokale Maven-Installation ist nicht nötig; `./mvnw` genügt. (Windows: `mvnw.cmd`.)

## Build und Test

```sh
./mvnw verify
```

Der Befehl kompiliert die Sources, führt die Tests aus und erstellt das Artefakt unter `target/`.

Wiederholbar benutzte Versionen sind im POM bzw. in `.mvn/wrapper/maven-wrapper.properties` festgelegt:

| Komponente | Version |
|---|---|
| Java (`maven.compiler.release`) | 25 |
| Maven (Wrapper) | 3.9.16 |
| Maven Wrapper | 3.3.4 |
| maven-compiler-plugin | 3.16.0 |
| maven-surefire-plugin | 3.6.1 |
| JUnit Jupiter | 5.14.3 (Test-Scope) |

Es gibt bewusst noch keinen fachlichen Quellcode: SHF-000 liefert nur das Build-Fundament. Fachklassen und Tests entstehen in den folgenden Tickets durch den Entwickler.
