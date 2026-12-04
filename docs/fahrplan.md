# Fahrplan als Mermaid-Diagramm

Quelle der Knoten: `AGENTS.md` §7 (Lern-Backlog). Reihenfolge ist verbindliche Ausgangsbasis; Änderungen nur nach begründetem Review.

```mermaid
flowchart TD
    START(["Repo: nur AGENTS.md"]) --> S000

    subgraph P0["Phase 0 – Setup"]
        S000["SHF-000<br/>Projektgrundlage<br/>Maven · Wrapper · JUnit"]
    end

    subgraph P1["Phase 1 – Plain Java, In-Memory"]
        direction TB
        S001["SHF-001<br/>Mitarbeiter-Domain"] --> S002["SHF-002<br/>Personalbestand"] --> S003["SHF-003<br/>Zeitintervalle"] --> S004["SHF-004<br/>Verfügbarkeit und Bedarf"] --> S004A["SHF-004A<br/>Betrieb und Bedarfsermittlung"] --> S005["SHF-005<br/>Manuelle Schichtzuordnung"] --> S006["SHF-006<br/>Ist-Schichten und Pausen"] --> S007["SHF-007<br/>Geschäftstag und Pool"] --> S008["SHF-008<br/>Gleich- und Zeitverteilung"] --> S009["SHF-009<br/>Gewichtete Verteilung"] --> S010["SHF-010<br/>Abschluss und Korrekturen"] --> S011["SHF-011<br/>Dienstplan-Validator"] --> S012["SHF-012<br/>Greedy-Planer"] --> S013["SHF-013<br/>Backtracking"] --> S014["SHF-014<br/>Fairness und Optimierung"] --> S015["SHF-015<br/>Parallelisierung und Abbruch"] --> S016["SHF-016<br/>Import/Export"]
    end

    subgraph P2["Phase 2 – Spring Boot, PostgreSQL"]
        direction TB
        S017["SHF-017<br/>Spring-Boot-REST"] --> S018["SHF-018<br/>PostgreSQL und Flyway"] --> S019["SHF-019<br/>Nebenläufige Abrechnung"]
    end

    subgraph P3["Phase 3 – Security und Betrieb"]
        direction TB
        S020["SHF-020<br/>Auth und Autorisierung"] --> S021["SHF-021<br/>Audit und Datenschutz"] --> S022["SHF-022<br/>CI/CD und Hardening"] --> S023["SHF-023<br/>Observability und Lasttest"]
    end

    subgraph P4["Optional"]
        S024["SHF-024<br/>Oberfläche nach stabiler API"]
    end

    S000 --> S001
    S016 --> S017
    S019 --> S020
    S023 -.-> S024
    S001 -.->|"vertagt: Inhaber/Trinkgeld, Snapshot in SHF-008/010"| S010

    classDef done fill:#d4edda,stroke:#155724,color:#155724;
    classDef current fill:#fff3cd,stroke:#856404,color:#856404;
    classDef open fill:#f8f9fa,stroke:#6c757d,color:#212529;
    classDef optional fill:#e2e3e5,stroke:#383d41,color:#383d41;

    class S000,S001,S002,S003,S004,S004A done;
    class S005 current;
    class S006,S007,S008,S009,S010,S011,S012,S013,S014,S015,S016 open;
    class S017,S018,S019,S020,S021,S022,S023 open;
    class S024 optional;
```

**Legende:** grün = umgesetzt, gelb = aktuelles Ticket, grau = offen, dunkelgrau = optional. Gestrichelt = vertagte Abhängigkeit, kein Pflichtschritt.

**Hinweis zum Status:** Die Farben spiegeln den Arbeitsstand, nicht den Commit-Stand. SHF-000 und SHF-001 sind im Arbeitsverzeichnis umgesetzt, aber noch nicht committet.
