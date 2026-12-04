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

## Events und Reservierungen bei der Bedarfsermittlung

- Ein Tag kann mehrere Events haben, sofern sich ihre Zeitintervalle nicht überlappen
  (z. B. Konzert 18–22 Uhr, Quiz 22–23 Uhr). Das Öffnungsfenster wird in Segmente zerlegt;
  jedes Segment erzeugt eigenen Bedarf.
- Prognosequellen innerhalb eines Events, priorisiert: `reservedGuests` > verkaufte Tickets
  mit No-Show-Regel > freier Eintritt/kein Event (Beispielannahme halbe Kapazität).
- Ticketzahlen, No-Show-Quoten und Reservierungen sind **Prognosen**, keine Ist-Werte. Sie
  dürfen nie in die Trinkgeldabrechnung einfließen; dort zählen freigegebene Ist-Zeiten.
- Kapazität ist ein gegebener Wert der Location, nicht aus dem Betriebstyp abgeleitet.
  Widersprüchliche Eingaben (Tickets und Reservierung, Gästezahl über Kapazität) werden
  abgelehnt, nicht still korrigiert.
