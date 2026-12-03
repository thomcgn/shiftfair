# Fachliche Regeln und vertagte Entscheidungen

> Kein Rechtsgutachten. Arbeitsrechtliche Regeln sind im Projekt zunächst konfigurierbare
> Beispielregeln. Vor produktivem Einsatz sind aktuelle Rechtslage und betriebliche
> Vereinbarungen gesondert zu prüfen. Aus Übungswerten wird keine Compliance-Garantie abgeleitet.

## Vertagt: Trinkgeldberechtigung des Inhabers

- Vom Entwickler gemeldet am 2026-11-30, mit Verweis auf § 107 Abs. 3 GewO.
- Beobachtete Regel: Arbeitet der Inhaber **allein** in einer Schicht, ist er
  trinkgeldberechtigt. Arbeitet er **im Team** in einer Schicht, erhält er keinen Anteil.
- Modellkonsequenz: Die Berechtigung hängt vom **konkreten Einsatz / Abrechnungszeitraum**
  ab, nicht von einer dauerhaften Eigenschaft des Mitarbeiters. Ein `boolean tipEntitled`
  am Mitarbeiter kann diesen Unterschied nicht ausdrücken.
- Entscheidung: vertagt. SHF-001 bleibt bei `tipEntitled` als einfachem Wert; `OWNER` wird
  **nicht** in `Qualification` aufgenommen. Die eigentliche Regel kommt mit Snapshot und
  Regelversion in SHF-008 / SHF-010.
- Offen: genaue Auslegung von „alleine", betriebliche Vereinbarungen und rechtliche Prüfung.
