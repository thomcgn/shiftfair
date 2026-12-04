# Theorie — Java-Konzepte zum Nachschlagen

Zweck: Wenn du sagst **„erklär mir X"**, ergänze ich hier einen Abschnitt zu X.
Ich ändere dabei keinen Produktionscode und keine Tests.

Zusätzlich gilt ab 2026-12-01: Sagst du **„los"**, ergänze ich hier automatisch einen
**Rückblick** — was am vorherigen Code fachlich oder testtechnisch schwach war und welche
Regel du künftig beachtest. Der Rückblick ist Teil der freigegebenen Änderung, kein
zusätzlicher Schritt.

Review-Kommentare: Auf Wunsch schreibe ich Findings als `// REVIEW [...]` direkt an die
betroffenen Zeilen der Datei. Die zugehörigen Tests werden angelegt, die Produktionslogik
bleibt aber unverändert, bis du die Korrektur freigibst.

Nach **jeder Abnahme** gilt verbindlich: zuerst die Minor-Findings beheben, dann Git-Commit
und Push auf `origin/main`, danach die GitHub-Issues aktualisieren (abgeschlossenes Ticket
auf `status:DONE`, das nächste auf `status:IN_PROGRESS`). Das gilt ab 2026-12-04 für alle
folgenden Tickets.

Jeder Eintrag hat dieselbe Form:

1. **Wann** — in welchem fachlichen Problem taucht das Konzept auf?
2. **Kernidee** — in einem Satz, ohne Fachchinesisch.
3. **Beispiel außerhalb der Gastronomie** — zum Anfassen.
4. **Bei uns im Code** — konkrete Stelle in ShiftFair.
5. **Wann nicht** — die Grenze des Konzepts.
6. **Schlagwörter** — zum gezielten Weiterlesen in der Java-Doku.

## Index

| Konzept | Abschnitt |
|---|---|
| Builder | [#builder](#builder) |
| Exception-Assertions | [#exception-assertions](#exception-assertions) |
| Unveränderliche Sichten | [#unveränderliche-sichten-und-defensive-copies](#unveränderliche-sichten-und-defensive-copies) |
| Rückblick: findAll-Test | [#rückblick-findall-test](#rückblick-findall-test) |
| Testdaten unterscheidbar machen | [#testdaten-unterscheidbar-machen](#testdaten-unterscheidbar-machen) |
| Momentaufnahme vs. lebendige Sicht | [#momentaufnahme-vs-lebendige-sicht](#momentaufnahme-vs-lebendige-sicht) |
| Kapselung und `final` | [#kapselung-und-final-bei-abhängigkeiten](#kapselung-und-final-bei-abhängigkeiten) |
| Rückblick: fehlende SHF-002-Fälle | [#rückblick-fehlende-shf-002-fälle](#rückblick-fehlende-shf-002-fälle) |
| Referenzleak bei veränderbaren Entitäten | [#referenzleak-bei-veränderbaren-entitäten](#referenzleak-bei-veränderbaren-entitäten) |
| Rückblick: Kopien an allen Pfaden | [#rückblick-kopien-an-allen-ausgabepfaden](#rückblick-kopien-an-allen-ausgabepfaden) |
| Rückblick: Insert vs. Update | [#rückblick-insert-vs-update](#rückblick-insert-vs-update) |
| Halboffene Grenzen | [#halboffene-grenzen-inklusiv-unten-exklusiv-oben](#halboffene-grenzen-inklusiv-unten-exklusiv-oben) |
| Ortszeit und DST | [#rückblick-ortszeit-und-dst](#rückblick-ortszeit-und-dst) |
| Bedeutung von Überlappung | [#bedeutung-von-überlappung](#bedeutung-von-überlappung) |
| Verfügbarkeit und Bedarf | [#rückblick-verfügbarkeit-und-bedarf](#rückblick-verfügbarkeit-und-bedarf) |
| Rückblick: Bedarfsermittlung | [#rückblick-bedarmsermittlung](#rückblick-bedarmsermittlung) |

---

## Builder

**Wann.** Ein Objekt soll entstehen, das viele Angaben braucht — bei uns ein Mitarbeiter mit
UUID, zwei Namen, Vertragsmodell, Qualifikationen, Stundenlohn, Vertragszeit,
Trinkgeldberechtigung und Status. Ein Konstruktor mit neun Parametern ist unübersichtlich
und fehleranfällig: `new Employee("Anna", "Müller", ..., true, false)` — welche Boolean
war nochmal welche? SonarQube meldet das als `java:S107` (höchstens 7 Parameter).

**Kernidee.** Man baut das Objekt Schritt für Schritt mit benannten Methoden und erzeugt es
erst am Ende mit `build()`. Die Zwischenstufe heißt Builder.

**Beispiel außerhalb der Gastronomie.** Ein Bäcker stellt keine Torte in einem einzigen
Handgriff her. Er sagt: Teig, dann Füllung, dann Glasur, dann „fertig". Jeder Schritt ist
benannt — man kann nicht versehentlich Glasur statt Füllung auftragen. Der Builder ist
dieses „Schritt für Schritt sagen".

**Bei uns im Code.** `src/main/java/de/shiftfair/employee/Employee.java`:

```java
Employee.builder()
    .firstName("Anna")
    .lastName("Müller")
    .employmentModel(EmploymentModel.PART_TIME)
    .qualifications(EnumSet.of(Qualification.SERVICE))
    .hourlyWage(new BigDecimal("15.00"))
    .weeklyContractTime(Duration.ofHours(20))
    .tipEntitled(true)
    .build();
```

Der echte Konstruktor ist `private` und nimmt nur den Builder entgegen. Wichtig: Die
Validierung liegt in `build()`, nicht in den einzelnen Setzern des Builders. Deshalb kann
man in Tests sauber schreiben:

```java
Employee.Builder builder = /* vollständig vorbereitet, aber ungültig */;
assertThrows(IllegalArgumentException.class, builder::build);
```

Im `assertThrows`-Lambda steht damit genau **ein** Aufruf — das verlangt `java:S5778`.

**Wann nicht.** Für kleine Objekte mit zwei oder drei Feldern ist ein Builder Overkill; ein
einfacher Konstruktor oder ein Record ist dort klarer. Ein Builder ist auch kein Ersatz für
fachliches Denken: dass `weeklyContractTime` individuell zum Mitarbeiter gehört und nicht
aus dem Vertragsmodell abgeleitet wird, bleibt eine eigene Entscheidung.

**Schlagwörter:** `Builder Pattern`, `Effective Java Item 2`, `java:S107`, `java:S5778`,
`fluent interface`, `telescoping constructor`.

---

## Exception-Assertions

**Wann.** Immer dann, wenn eine Regel eine Eingabe durch eine Ausnahme ablehnt: blanker
Name, doppelte ID, negativer Betrag, unbekanntes Objekt. Die Frage ist nicht nur „wird geworfen?", sondern
auch „wird genau das geworfen, was wir prüfen wollen?"

**Kernidee.** `assertThrows` macht das Ausbleiben der Exception zum **Testfehler**. Ein
`try/catch` mit Assertion im `catch`-Block tut das nicht: wenn nichts passiert, läuft der
Test einfach grün weiter. So ein Test ist wertlos, obwohl er im Report als Erfolg erscheint.

**Beispiel außerhalb der Gastronomie.** Du prüfst den Feueralarm. Wenn du danebenstehst
und nichts passiert, muss dir das auffallen. Ein Test, der nur sagt „falls er klingelt,
prüfe den Ton", schweigt im Ernstfall — und behauptet trotzdem, alles sei geprüft.

**Bei uns im Code.** Vorher in `EmployeeServiceTest`:

```java
try {
    employeeService.addEmployee(employee);
} catch (IllegalArgumentException e) {
    assertTrue(e.getMessage().contains("already exists"));
}
```

Nachher:

```java
IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
        () -> employeeService.addEmployee(employee));
assertTrue(exception.getMessage().contains(employee.getId().toString()));
```

Was sich ändert:

1. `assertThrows` schlägt fehl, wenn **keine** oder die **falsche** Exception fliegt.
2. Die Exception wird als Rückgabewert geliefert — man kann sie weiter prüfen.
3. Im Lambda steht genau **ein** Aufruf (`addEmployee`). Das verlangt `java:S5778`.
4. Die Assertion prüft die **ID** in der Meldung, nicht den ganzen Satz. Der Service sagt
   „already exists", das Repository „ist bereits registriert" — an einer solchen
   Textkette hängt der Test sonst an der falschen Stelle.

**Wann nicht.** Wenn „nicht gefunden" ein normales Ergebnis ist, gehört `Optional` hin,
keine Exception. Und man sollte nie gegen einen Wortlaut testen, der nicht Teil des
fachlichen Vertrags ist — die ID oder ein Fehlertyp sind stabiler als ein Satz.

**Schlagwörter:** `assertThrows`, `java:S5778`, False Positive, JUnit 5,
`fail if nothing happens`.

---

## Unveränderliche Sichten und defensive Copies

**Wann.** Eine Klasse besitzt interne Collections (Map, List, Set) und darf nicht
zulassen, dass Aufrufer sie verändern: Repositories, Bestände, Qualifikationsmengen.

**Kernidee.** Nach außen nie die lebendige Collection geben, sondern eine Kopie oder eine
unveränderliche Sicht. Und bewusst entscheiden, ob die **Elemente** selbst kopiert werden.

**Beispiel außerhalb der Gastronomie.** Du besitzt das einzige Rezeptbuch. Du gibst einem
Kollegen eine Fotokopie, nicht das gebundene Original mit Kugelschreiber. Sonst streicht er
eine Zutat durch, und dein Original ist verändert — ohne dass du es gemerkt hast.

**Bei uns im Code.** Vorher in `InMemoryEmployeeRepository`:

```java
return employees.values();
```

Das ist eine **lebendige Sicht** auf die innere Map. Wer `clear()` oder `remove()` aufruft,
verändert den Bestand direkt. Außerdem hat `HashMap` keine definierte Reihenfolge — die
Akzeptanz von SHF-002 verlangt aber eine deterministische Listenausgabe.

Nachher:

```java
return employees.values().stream()
        .sorted(Comparator.comparing(Employee::getId))
        .toList();
```

Teil für Teil:

- `.values()` liefert die Elemente der Map, ohne die Map selbst preiszugeben.
- `.stream()` erzeugt eine Verarbeitungskette; die Map bleibt unangetastet.
- `.sorted(Comparator.comparing(Employee::getId))` sortiert nach der **stabilen UUID**,
  nicht nach Hash oder Einfügereihenfolge. Das macht Ausgaben reproduzierbar.
- `.toList()` (Java 16+) erzeugt eine **unveränderliche Liste als Momentaufnahme**.
  Spätere Änderungen an der Map erscheinen nicht mehr in dieser Liste.

`EmployeeService.getAllEmployees()` wickelt das Ergebnis zusätzlich in
`Collections.unmodifiableCollection(...)` — seit `findAll()` eine unveränderliche Liste
liefert, ist das doppelter Schutz, aber harmlos.

**Wichtige Grenze.** Das schützt die **Struktur** der Sammlung, nicht die **Objekte** darin.
`Employee` hat öffentliche Setter; wer eine Referenz hält, kann den gespeicherten Mitarbeiter
weiter verändern. Die Frage „Referenzen oder Kopien nach außen?" ist deshalb eine **offene
Entwurfsentscheidung** aus Issue #1 und wird hier nicht stillschweigend beantwortet. Für
vollständige Isolation müsste jeder Employee beim Herausgeben über den Builder kopiert
werden — oder die Entität unveränderlich werden.

**Wann nicht.** Interne Collections, die nie nach außen gelangen, brauchen keinen Schutz.
Zu unterscheiden ist außerdem:

- `Collections.unmodifiableList(list)` = unveränderliche **Sicht**; spätere Änderungen an
  der ursprünglichen Liste sieht man trotzdem.
- `List.copyOf(list)` oder `Stream.toList()` = unveränderliche **Momentaufnahme**;
  spätere Änderungen sieht man nicht.

Für einen Bestand mit reproduzierbaren Ausgaben ist die Momentaufnahme die passende Wahl.

**Schlagwörter:** `defensive copy`, `Stream.toList`, `List.copyOf`,
`Collections.unmodifiableList`, `Comparator.comparing`, `snapshot`.

---

## Rückblick: findAll-Test

Dieser Abschnitt ist ein Lehrstück über **aussagekräftige Tests**. Er erklärt nicht nur,
wie der Test jetzt aussieht, sondern vor allem, warum die vorherige Fassung trotz grünem
Build wertlos war.

### 1. Lernziel

Nach diesem Abschnitt kannst du:

- beurteilen, ob ein Test die Änderung prüft, die du gerade gemacht hast;
- erklären, warum Zufallsdaten eine Reihenfolge-Behauptung unmöglich machen;
- den Unterschied zwischen einer *unveränderlichen Sicht* und einer *Momentaufnahme*
  testen;
- begründen, warum man die geänderte Klasse direkt testen muss, statt nur über eine
  Zwischenschicht.

### 2. Grundbegriff: Was bedeutet „ein Test beweist etwas"?

Ein Test ist eine **Behauptung über beobachtbares Verhalten**. Sein Wert bemisst sich
nicht daran, dass er grün ist, sondern daran, **unter welchen Bedingungen er rot wird**.

> **Merksatz 1 (der Rot-Wenn-Test):** Ein Test ist genau dann aussagekräftig, wenn es eine
> Änderung am Produktionscode gibt, die ihn rot werden lässt.

Ein Test, der sowohl vor als auch nach der Änderung grün bleibt, trägt keine Information
über diese Änderung bei. Er erhöht die Testzahl, aber nicht das Wissen.

**Beispiel aus dem Alltag.** Du hast den Ausgang einer Küche mit einem Selbstschließer
nachgerüstet. Wenn du danach nur prüfst „geht die Tür noch auf?", hast du die neue
Eigenschaft nicht geprüft. Erst der Versuch, sie **offen stehen zu lassen**, zeigt, ob der
Selbstschließer wirkt.

### 3. Ausgangslage

Geändert wurde `InMemoryEmployeeRepository.findAll()`:

| | Implementierung | Eigenschaft |
|---|---|---|
| vorher | `return employees.values();` | lebendige Sicht auf die Map, Reihenfolge zufällig |
| nachher | `...sorted(...).toList()` | unveränderliche, nach UUID sortierte Momentaufnahme |

Es gibt also **drei neue Eigenschaften**: Sortierung, Unveränderbarkeit und
Momentaufnahme. Ein Test muss mindestens eine davon behaupten.

### 4. Analyse des alten Tests

Der alte Test legte zwei Mitarbeiter mit `UUID.randomUUID()` an, rief `getAllEmployees()`
auf und prüfte `contains(...)` für beide.

| Schritt | Was der Test tat | Warum das nicht trägt |
|---|---|---|
| Arrange | zwei Mitarbeiter mit **zufälligen** IDs | Es gibt keinen festen Erwartungswert für eine Reihenfolge. |
| Act | `getAllEmployees()` | Die neue Sortierung wurde nicht sichtbar gemacht. |
| Assert | `contains(employee1)`, `contains(employee2)` | Diese Aussage gilt für die alte **und** die neue Implementierung. |

Daraus folgen drei Fehler:

1. **Zu schwache Behauptung.** `contains(...)` prüft nur „ist drin". Die Fragen „in
   welcher Reihenfolge?" und „kann man die Ausgabe verändern?" werden gar nicht gestellt.
   Würde man die Änderung zurücknehmen, bliebe der Test grün — er verletzt Merksatz 1.
2. **Zufall als Testdatum.** Eine Reihenfolge kann man nur behaupten, wenn die
   Schlüsselwerte fest und bekannt sind. Mit `UUID.randomUUID()` weiß der Test nicht, was
   er erwarten darf. Er *kann* die Sortierung gar nicht formulieren.
3. **Doppelung.** `shouldAddEmployeeSuccessfully` prüft bereits, dass ein hinzugefügter
   Mitarbeiter in der Ausgabe steht. Der neue Test wiederholte dieselbe Aussage mit zwei
   Personen und lieferte keine neue Information.

> **Merksatz 2:** Ein Test ohne eigenen Erwartungswert ist ein Kommentar mit `assertTrue`.

### 5. Der neue Test als Rechenweg

Der neue Test ist so aufgebaut, dass jede Behauptung genau eine Eigenschaft prüft.

**Schritt 1 — unterscheidbare Daten erzeugen.**

Zwei Mitarbeiter erhalten feste UUIDs, und zwar so, dass die **HashMap-Iteration** eine
andere Reihenfolge liefert als die **UUID-Sortierung**. Der erste Versuch mit `...0001`
und `...0002` scheiterte an genau diesem Punkt: beide Ordnungen waren identisch. Der
nächste Abschnitt erklärt den Fehler ausführlich.

**Schritt 2 — Sortierung behaupten.**

```
Gegeben: a = 76b20010-…  wird vor b = eb5910f1-… eingefügt
HashMap-Iteration: [a, b]
UUID-Sortierung:   [b, a]
Erwartung: Ausgabe = [b, a]  (= [earlier, later])
Geprüft mit: assertEquals(List.of(earlier, later), List.copyOf(all))
```

Wird `.sorted(...)` entfernt, liefert die Ausgabe `[a, b]` — der Test wird rot.
Damit ist Merksatz 1 erfüllt.

**Schritt 3 — Unveränderbarkeit behaupten.**

`assertThrows(UnsupportedOperationException.class, all::clear)` versucht aktiv, die
Ausgabe zu verändern. Wird `.toList()` durch die alte lebendige Sicht ersetzt, verschwindet
die Exception — der Test wird rot.

**Schritt 4 — Momentaufnahme behaupten.**

Nach dem Holen der Ausgabe wird ein dritter Mitarbeiter hinzugefügt. `assertEquals(2,
all.size())` prüft die *alte* Ausgabe erneut. Eine lebendige Sicht hätte jetzt drei
Einträge; die Momentaufnahme hat weiterhin zwei.

> **Merksatz 3:** Unveränderlichkeit hat zwei Seiten: die **Struktur** (niemand darf
> `clear()`/`add()` aufrufen) und die **Zeit** (spätere Änderungen dürfen in der alten
> Ausgabe nicht auftauchen). Beide Seiten muss man getrennt prüfen.

### 6. Warum der direkte Repository-Test nötig ist

Der Service macht mehr als die Repository:

```
getAllEmployees() = Collections.unmodifiableCollection( findAll() )
```

Betrachte zwei Welten:

| Fall | `findAll()` liefert | Service liefert | Test über den Service |
|---|---|---|---|
| A | lebendige, veränderbare Sicht | unveränderliche Hülle darum | `clear()` wirft — grün |
| B | unveränderliche Momentaufnahme | unveränderliche Hülle darum | `clear()` wirft — grün |

Beide Fälle sind über den Service **nicht unterscheidbar**. Deshalb prüft der Test
zusätzlich `employeeRepository.findAll()` direkt. Nur damit ist bewiesen, dass die
Eigenschaft in der Klasse sitzt, die wir geändert haben.

> **Merksatz 4:** Prüfe die Ebene, die du geändert hast. Eine Zwischenschicht, die dieselbe
> Garantie schon gibt, kann einen Fehler verdecken.

### 7. Rahmenbedingungen, die der Test einhält

- Jede Exception-Assertion ist ein `assertThrows` mit genau **einem** Aufruf im Lambda
  (`java:S5778`). Wird vorher noch ein Wert erzeugt, kann die falsche Methode die Exception
  werfen.
- Die Assertions stehen in `assertAll`, damit ein Fehler nicht die folgenden verdeckt.
- Es gibt keine Assertion auf einen ganzen Fehlersatz, sondern auf eine stabile ID.

### 8. Repetitionsfrage

**Frage:** Warum reicht es nicht, über `employeeService.getAllEmployees()` zu prüfen, dass
`clear()` eine `UnsupportedOperationException` wirft?

**Antwort:** Weil der Service das Ergebnis zusätzlich in `unmodifiableCollection` einpackt.
Der Test wäre auch dann grün, wenn `findAll()` gar nicht geändert worden wäre. Man muss
die Repository direkt testen, um die geänderte Ebene zu treffen (Merksatz 4).

### 9. Regeln für die Zukunft

1. Frage vor dem Schreiben: *Wird dieser Test rot, wenn ich die Änderung zurücknehme?*
2. Verwende bei Reihenfolge-Behauptungen feste Werte, die die ungeänderte Implementierung
   nachweislich **anders** sortieren lassen — fest allein reicht nicht.
3. Teste Kapselung direkt an der geänderten Klasse, nicht nur über eine Hülle.
4. Prüfe bei „unveränderlich" Struktur **und** Momentaufnahme getrennt.
5. Schreibe keinen Test nur, damit die Testzahl steigt. Jeder Test braucht eine eigene
   Behauptung.

**Schlagwörter:** `meaningful assertion`, `red-green`, `snapshot`, `fixed test data`,
`assertAll`, `java:S5778`, `test the change you made`.

---

## Testdaten unterscheidbar machen

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, warum ein Test mit „festen" Testdaten trotzdem
blind sein kann, und wie du Daten wählst, die eine geänderte Eigenschaft wirklich sichtbar
machen.

### 2. Grundbegriff: Unterscheidbarkeit

Ein Test prüft eine Eigenschaft *E* nur dann, wenn es zwei beobachtbare Ergebnisse gibt:

```
gegebene Daten D:
  Implementierung MIT    E  → Ergebnis A
  Implementierung OHNE   E  → Ergebnis B

A ≠ B  ⇒ D ist für E unterscheidbar
A = B  ⇒ der Test ist blind für E
```

Die Assertion kann noch so korrekt formuliert sein — wenn `A == B`, prüft sie nichts.
Merksatz 1 (Rot-Wenn-Test) ist damit eigentlich eine Aussage über die **Daten**, nicht nur
über die Assertion.

Zwei häufige Fehlerquellen:

- **Zufallsdaten:** Der Erwartungswert ist nicht bekannt, man *kann* keine Reihenfolge
  behaupten.
- **Ungünstige feste Daten:** Der Erwartungswert ist bekannt, aber die ungeänderte
  Implementierung liefert denselben Wert. Die Daten sind reproduzierbar, aber nicht
  unterscheidbar.

### 3. Praxisfall: `...0001` und `...0002`

Der erste Versuch verwendete die UUIDs `00000000-0000-0000-0000-000000000001` und
`...0002`. Ihre Hashcodes sind 1 und 2. `HashMap` legt sie dadurch in Bucket 1 und 2 ab;
die Iterationsreihenfolge ist bereits aufsteigend.

| Datensatz | mit `.sorted()` | ohne `.sorted()` | Unterscheidbar? |
|---|---|---|---|
| `...0001`, `...0002` | `[0001, 0002]` | `[0001, 0002]` | **nein** |
| `76b2…`, `eb59…` | `[eb59…, 76b2…]` | `[76b2…, eb59…]` | **ja** |

Beim ersten Datensatz war der Test grün, obwohl die Sortierung entfernt war — genau der
Fehler, den du gemeldet hast. Beim zweiten Datensatz wird er ohne `.sorted()` rot.

### 4. Warum die Ordnungen auseinanderfallen

Zwei unabhängige Regeln bestimmen die Reihenfolge:

- `HashMap` iteriert nach **Hash-Buckets**, nicht nach Einfügereihenfolge und nicht nach
  natürlicher Sortierung.
- `Comparator.comparing(Employee::getId)` sortiert nach `UUID.compareTo`, also nach den
  Most-Significant-Bits.

Diese beiden Ordnungen haben nichts miteinander zu tun. Man muss Daten so wählen, dass sie
nach der einen Ordnung anders sortieren als nach der anderen.

### 5. Der gewählte Datensatz

```
a = 76b20010-c318-5754-c86c-400eff88a1e3   hash = -2108770647
b = eb5910f1-26e6-bc6f-6fbd-df557096b883   hash =  -762000568

HashMap-Iteration (a zuerst eingefügt): [a, b]
UUID-Sortierung:                       [b, a]
```

Der Test fügt `a` zuerst ein und erwartet `[b, a]`. Ohne Sortierung erhält er `[a, b]` und
wird rot. Damit ist Merksatz 1 zum ersten Mal wirklich erfüllt.

> **Merksatz 5:** Ein Test braucht zwei unterscheidbare Welten. Nicht die Assertion macht
> ihn wertvoll, sondern die Daten, die zwischen diesen Welten unterscheiden.

> **Merksatz 6:** Feste Daten sind **notwendig**, aber nicht **hinreichend**. Sie müssen
> zusätzlich die falsche Implementierung sichtbar machen.

### 6. Repetitionsfrage

**Frage:** Warum reicht es nicht, irgendeine feste UUID zu nehmen, nur weil sie
reproduzierbar ist?

**Antwort:** Reproduzierbarkeit betrifft nur den Erwartungswert. Wenn die HashMap-Iteration
zufällig mit der Sortierung übereinstimmt, ist der Test auch ohne Sortierung grün. Man muss
die Ordnungen aktiv gegeneinander wählen (Merksatz 5).

### 7. Regeln für die Zukunft

1. Bei Reihenfolge-Tests zuerst prüfen: *Welche Reihenfolge liefert die ungeänderte
   Implementierung?*
2. Daten so wählen, dass diese Reihenfolge **nicht** mit der erwarteten übereinstimmt.
3. Nach dem Ändern der Daten den Test kurz gegen die alte Implementierung laufen lassen —
   er muss rot werden.
4. Feste IDs allein sind kein Beweis für Unterscheidbarkeit.

**Schlagwörter:** `distinguishing test data`, `hash bucket`, `UUID.compareTo`,
`red-green`, `fixed data`, `test the change you made`.

---

## Momentaufnahme vs. lebendige Sicht

### 1. Lernziel

Nach diesem Abschnitt kannst du den Unterschied zwischen *unveränderlicher Sicht* und
*unveränderlicher Momentaufnahme* erklären und einen Test schreiben, der genau diesen
Unterschied nachweist.

### 2. Grundbegriff: zwei Arten von „unveränderlich"

Unveränderlichkeit hat zwei voneinander unabhängige Seiten:

| Seite | Frage | Java-Beispiel |
|---|---|---|
| **Struktur** | Darf außen `add`/`clear`/`remove` aufrufen? | `Collections.unmodifiableList(...)` verhindert es |
| **Zeit** | Sieht eine alte Ausgabe spätere Änderungen der Quelle? | `List.copyOf(...)` / `Stream.toList()` verhindert es |

Eine **Sicht** zeigt den aktuellen Zustand der Quelle, ist aber gegen Mutation geschützt.
Eine **Momentaufnahme** friert den Zustand beim Erzeugen ein.

| Konstrukt | unveränderlich? | reagiert auf spätere Quelländerungen? |
|---|---|---|
| `Collections.unmodifiableList(list)` | ja | **ja** — Sicht |
| `List.copyOf(list)`, `Stream.toList()` | ja | **nein** — Momentaufnahme |

### 3. Ausgangslage: der fragliche Testblock

```java
// Momentaufnahme: spätere Änderungen erscheinen nicht mehr in der alten Ausgabe
employeeService.addEmployee(employeeWithId(
        UUID.fromString("00000000-0000-0000-0000-000000000003"), "Tom", "Kramer"));
assertEquals(2, all.size());
```

Wichtig: `all` wird **nicht neu geholt**. Es ist dieselbe Collection, die vor dem dritten
`add` erzeugt wurde.

### 4. Was dieser Block beweist

| `findAll()` Implementierung | Ausgabe beim Holen | nach drittem `add` | `all.size()` | Test |
|---|---|---|---|---|
| alt: `employees.values()` | lebendige Sicht | Map hat jetzt 3 Einträge | `3` | **rot** |
| neu: `...stream().toList()` | eingefrorene Liste | Map ändert sich, Liste nicht | `2` | **grün** |

Der dritte Mitarbeiter hat die feste ID `...0003`. Bei drei Einträgen behält die `HashMap`
ihre Kapazität von 16; die Iterationsreihenfolge der ersten beiden bleibt also unverändert
und die vorherigen Sortierungs-Assertions bleiben gültig.

### 5. Warum die Anzahl hier genügt

Die Aussage ist ein logischer Ausschluss:

- Eine lebendige Sicht **muss** nach dem dritten Einfügen 3 Einträge haben.
- Eine Momentaufnahme **muss** bei 2 bleiben.

Es gibt keinen dritten Fall. Für die Entscheidung „Sicht oder Momentaufnahme?" ist die
Anzahl daher ein vollständiger Beweis — man braucht nicht zusätzlich die Inhalte zu
vergleichen.

### 6. Schärfere Variante

Wenn man zusätzlich behaupten will, dass auch die **Inhalte** unverändert sind:

```java
assertEquals(List.of(earlier, later), List.copyOf(all));
```

Das prüft nicht nur „zwei Einträge", sondern „genau dieselben zwei Einträge in derselben
Reihenfolge". Für den reinen Sicht-vs-Snapshot-Nachweis ist es nicht nötig, aber als
zusätzliche Sicherheit sinnvoll.

> **Merksatz 7:** Struktur und Zeit brauchen **zwei getrennte Assertions**. `clear()` zu
> prüfen sagt nichts darüber aus, ob spätere Änderungen durchschlagen — und umgekehrt.

### 7. Repetitionsfrage

**Frage:** Warum ist `assertEquals(2, all.size())` nach dem dritten `add` ein Beweis für die
Momentaufnahme und nicht nur für „die Liste war am Anfang kurz"?

**Antwort:** Weil `all` vor dem dritten `add` geholt und danach nicht neu erzeugt wurde.
Wäre es eine Sicht auf die Map, müsste `size()` jetzt 3 sein. Dass es 2 ist, kann nur an
einem eingefrorenen Zustand liegen.

### 8. Regeln für die Zukunft

1. Bei „unveränderlich" immer fragen: *Struktur, Zeit oder beides?*
2. Struktur mit `assertThrows(UnsupportedOperationException.class, ...)` prüfen.
3. Zeit prüfen: Ausgabe holen, Quelle ändern, **alte** Ausgabe erneut prüfen.
4. Die alte Ausgabe dabei nicht neu holen — sonst prüft man eine neue Momentaufnahme.

**Schlagwörter:** `snapshot`, `live view`, `Stream.toList`, `List.copyOf`,
`Collections.unmodifiableList`, `assertEquals`, `immutability`.

---

## Kapselung und `final` bei Abhängigkeiten

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, warum eine Abhängigkeit in einer Klasse
`private final` sein sollte, welche Fehler damit verhindert werden und wo die Grenze des
Schutzes liegt.

### 2. Grundbegriff: Abhängigkeit und Injektion

Eine **Abhängigkeit** ist ein Objekt, das eine Klasse für ihre Arbeit braucht, aber nicht
selbst erzeugt. `EmployeeService` braucht ein `EmployeeRepository`, um Mitarbeiter zu
speichern und zu finden.

**Injektion** bedeutet: Die Abhängigkeit wird von außen übergeben, meist über den Konstruktor:

```java
public EmployeeService(EmployeeRepository employeeRepository) {
    this.employeeRepository = employeeRepository;
}
```

Das ist derselbe Gedanke wie Dependency Injection in Spring — nur ohne Framework. Der
Vorteil: Der Service ist testbar, weil man im Test eine andere Implementierung hineingeben
kann (bei uns `InMemoryEmployeeRepository`).

### 3. Ausgangslage im Code

`src/main/java/de/shiftfair/employee/EmployeeService.java`:

```java
private final EmployeeRepository employeeRepository;   // Zeile 10

public EmployeeService(EmployeeRepository employeeRepository) {  // Zeile 12
    this.employeeRepository = employeeRepository;       // Zeile 13 — einzige Zuweisung
}
```

Alle Methoden (Zeilen 16–40) nutzen genau dieses Feld. Die Invariante lautet also:
*Dieser Service arbeitet für seine gesamte Lebensdauer mit genau diesem einen Repository.*

### 4. Was `private` leistet

Wäre das Feld paketprivat oder `public`, könnte jede Klasse im selben Paket schreiben:

```java
service.employeeRepository = anderesRepository;   // oder = null
```

Folgen:

- `getEmployeeById()` würde plötzlich einen anderen Bestand befragen.
- `addEmployee()` würde in einen anderen Bestand schreiben.
- Mit `null` würde die nächste Methode mit einer `NullPointerException` abbrechen.
- Ein Test könnte das Feld zwischen zwei `assert`-Aufrufen umbiegen — das Ergebnis hinge
  von der Reihenfolge ab und wäre nicht mehr reproduzierbar.

`private` begrenzt den Zugriff auf die Klasse selbst. Nur der Konstruktor darf die
Abhängigkeit setzen. Das ist die fachliche Regel „keine Umgehung von Invarianten" in
Code gegossen.

### 5. Was `final` leistet

`final` betrifft die **Referenz**, nicht das Objekt. Nach der Konstruktion kann die Variable
nicht mehr auf ein anderes Objekt zeigen. Das garantiert:

| ohne `final` | mit `final` |
|---|---|
| Referenz kann später umgebunden werden | Referenz bleibt stabil |
| Service kann „halb initialisiert" beobachtet werden | Zustand ist bei Konstruktion vollständig |
| Austausch zur Laufzeit passiert stillschweigend | Austausch ist nur über einen neuen Service möglich |

In Kombination mit Konstruktor-Injektion entsteht ein klarer Lebenszyklus: **ein Service,
ein Repository, von Anfang bis Ende.**

### 6. Was `final` *nicht* leistet

`final` schützt nur die Referenz. Das Objekt dahinter bleibt veränderlich:

- `InMemoryEmployeeRepository` enthält eine `HashMap`, die sich bei `save` ändert.
- `Employee` enthält Setter, die den gespeicherten Mitarbeiter verändern können.

Für Nebenläufigkeit (SHF-019) reicht `final` also nicht aus — dort braucht es zusätzlich
Locking, `ConcurrentHashMap` oder Optimistic Locking. `final` bedeutet nicht „unveränderlich",
sondern nur „nicht neu zuweisbar".

### 7. Merksätze

> **Merksatz 8:** `private` schützt vor fremdem Zugriff, `final` schützt vor späterem
> Umbinden. Beides zusammen macht eine Abhängigkeit stabil und nachvollziehbar.

> **Merksatz 9:** `final` sichert die Referenz, nicht den Zustand. Wer Nebenläufigkeit
> prüfen will, muss separat nach Locking fragen.

### 8. Repetitionsfrage

**Frage:** Warum reicht `final` allein nicht? Warum braucht es auch `private`?

**Antwort:** `final` verhindert das Umbinden der Referenz — auch bei paketprivater
Sichtbarkeit. Aber es verhindert nicht, dass eine andere Klasse im selben Paket das Feld
**liest** und sich damit direkt an das Repository koppelt. `private` macht die Abhängigkeit
nach außen unsichtbar; `final` macht sie innerhalb der Klasse unveränderbar. Umgekehrt
schützt `private` ohne `final` nicht vor dem Umbinden durch eigenen Code. Erst beides
zusammen gibt die garantierte, nach außen unsichtbare Abhängigkeit.

### 9. Regeln für die Zukunft

1. Abhängigkeiten über den Konstruktor übergeben, nicht über Setter oder `new` im Feld.
2. Feld als `private final` deklarieren.
3. Keine Field-Injection (`@Autowired` auf Feld) — Konstruktor-Injektion ist testbarer.
4. Bei Nebenläufigkeit separat prüfen, ob auch der **Zustand** geschützt ist.

**Schlagwörter:** `private final`, `constructor injection`, `dependency injection`,
`immutable reference`, `encapsulation`, `thread safety`.

Praxishinweis: Mein früheres Review-Finding zu diesem Feld war veraltet — Zeile 10 war
bereits korrekt `private final`. Die Regel steht hier trotzdem, weil sie beim nächsten
Service erneut gilt.

---

## Rückblick: fehlende SHF-002-Fälle

### 1. Lernziel

Nach diesem Abschnitt kannst du aus einer Akzeptanzliste systematisch Testfälle ableiten
und erkennen, welche Fälle durch die vorhandenen Tests **nicht** abgedeckt sind.

### 2. Grundbegriff: Happy Path ist nicht die Akzeptanz

Ein Ticket enthält mehrere fachliche Regeln. Ein Test, der nur den Erfolgsfall zeigt, deckt
eine Regel ab — nicht alle. Man braucht eine **Abbildung**:

```
Akzeptanzkriterium  →  mindestens ein Test, der genau dieses Kriterium behauptet
```

Fehlt ein Kriterium in dieser Abbildung, ist es nicht erfüllt, auch wenn der Build grün ist.

### 3. Ausgangslage

SHF-002 verlangt unter anderem:

- leerer Bestand,
- unbekannte ID explizit behandeln,
- Deaktivierung erhält den Eintrag,
- aktive und inaktive Mitarbeiter unterscheidbar.

Vorhanden waren `shouldAddEmployeeSuccessfully`, `shouldRejectAddingEmployeeWithExistingId`
und `shouldFindAllEmployees`. Alle drei **beginnen mit einem `add`**. Der leere Zustand kam
nie vor; eine unbekannte ID wurde nie übergeben; Deaktivierung wurde nur auf der Entität
(`EmployeeIdentityTest`), nicht am Bestand geprüft.

| Kriterium | vorher abgedeckt? | warum nicht |
|---|---|---|
| leerer Bestand | nein | jeder Test fing mit `add` an |
| unbekannte ID | nein | es wurde nie eine nicht vorhandene ID übergeben |
| Deaktivierung im Bestand | nein | nur Entitäts-Test, kein Repository-/Service-Test |

### 4. Die vier neuen Tests

| Test | Behauptung | Prüfmittel |
|---|---|---|
| `shouldReturnEmptyForEmptyRepository` | leere Ausgabe, `findById` → `Optional.empty()` | `assertTrue(isEmpty())`, `assertEquals(Optional.empty(), ...)` |
| `shouldRejectUnknownIdOnLookup` | Service lehnt unbekannte ID ab | `assertThrows(IllegalArgumentException.class, ...)` plus ID in der Meldung |
| `shouldHandleUnknownIdOnDeactivation` | unbekannte ID → leeres `Optional`; `null` → Exception | `assertAll` mit zwei Assertions |
| `shouldKeepDeactivatedEmployeeInRepository` | Eintrag bleibt, Status `INACTIVE`, ID unverändert, Größe 1 | `assertAll` über `findById` und `getAllEmployees()` |

Bewusst gewählt:

- Die unbekannte ID ist eine **feste** UUID (`...0009`), damit der Test reproduzierbar ist.
- `getEmployeeById` **wirft**, `deactivateEmployee` **gibt ein leeres `Optional` zurück**.
  Das ist keine Inkonsistenz, sondern eine bewusste, unterschiedliche Fehlerpolitik: eine
  Abfrage nach einer Person ist eine Frage („nicht da" = normal), eine Mutation ist ein
  Befehl („nicht da" = gemeldet). Beides wird jetzt explizit behauptet.
- `null` als ID wird zusätzlich abgelehnt — das ist ein Grenzfall, der oft vergessen wird.

Alle `assertThrows`-Lambdas enthalten genau **einen** Aufruf (`java:S5778`).

### 5. Merksätze

> **Merksatz 10:** Ein grüner Build beweist nur die Fälle, die du geschrieben hast. Lies die
> Akzeptanzliste wie eine Checkliste und streiche jedes Kriterium nur mit einem Test ab.

> **Merksatz 11:** „Nicht gefunden" kann je nach Operation verschieden behandelt werden —
> `Optional.empty()` bei Fragen, Exception bei Befehlen. Entscheide bewusst und teste beide.

### 6. Repetitionsfrage

**Frage:** Warum reicht der Entitäts-Test `employeeDeactivationKeepsIdentity` nicht, um die
Akzeptanz „Deaktivierung historisiert" am Bestand zu belegen?

**Antwort:** Er prüft nur das `Employee`-Objekt, nicht das Repository. Er beweist nicht, dass
der Eintrag im Bestand **bleibt**, dass `findById` ihn weiterhin findet und dass die
Sammlung ihre Größe behält. Die Entität und der Bestand sind zwei Ebenen — beide müssen
getestet werden.

### 7. Regeln für die Zukunft

1. Vor dem Implementieren die Akzeptanzliste in Einzelsätze zerlegen.
2. Für jeden Satz fragen: *Welcher bestehende Test behauptet genau das?*
3. Leerzustand, unbekannte ID und `null` sind Pflichtfälle — nicht optional.
4. Mutationen und Abfragen getrennt testen; ihre Fehlerpolitik kann verschieden sein.
5. Jede Ebene (Entität, Repository, Service) mit eigenen Tests absichern.

**Schlagwörter:** `acceptance criteria`, `test matrix`, `happy path`, `Optional.empty`,
`null input`, `assertThrows`, `red-green`.

---

## Referenzleak bei veränderbaren Entitäten

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, warum eine unveränderliche Liste veränderbare
Objekte enthalten kann, wie ein Aufrufer dadurch den Stundenlohn eines gespeicherten
Mitarbeiters ändert und welche drei Lösungswege es dafür gibt.

### 2. Begriffsklärung: Kein „Injection"-Problem

Hier liegt **keine** SQL-Injection und **keine** Dependency-Injection-Schwäche vor. Die
Konstruktor-Injektion des Repositories in den Service ist korrekt und gewollt.

Das Problem heißt **Aliasing** (Referenzleak): Zwei Stellen im Programm halten dieselbe
Objektreferenz. Wenn eine Seite den Zustand des Objekts verändert, sieht es die andere
Seite ebenfalls — ohne dass ein Methodenaufruf am Repository dafür nötig wäre.

**Beispiel außerhalb der Gastronomie.** Du gibst einem Kollegen nicht eine Kopie des
Rezeptblatts, sondern das Blatt selbst in die Hand. Er darf es nicht beschriften — aber er
kann trotzdem mit dem Kugelschreiber eine Zutat durchstreichen. Die Regel „du darfst das
Heft nicht wegwerfen" schützt nicht vor „du darfst es nicht beschreiben".

### 3. Der konkrete Weg zum Stundenlohn

Gegeben:

```java
// InMemoryEmployeeRepository
private final Map<UUID, Employee> employees = new HashMap<>();   // enthält Referenz R auf Objekt O

public Collection<Employee> findAll() {
    return employees.values().stream().sorted(...).toList();     // Liste enthält R, nicht eine Kopie von O
}
```

Ein Aufrufer kann jetzt so vorgehen:

```java
Collection<Employee> all = employeeService.getAllEmployees();
Employee employee = all.iterator().next();
employee.setHourlyWage(new BigDecimal("999.00"));   // verändert O — und damit den Bestand
```

Oder noch direkter:

```java
Employee employee = employeeRepository.findById(id).orElseThrow();
employee.setHourlyWage(new BigDecimal("999.00"));
```

Das `Optional` enthält dieselbe Referenz `R`. `setHourlyWage` in `Employee.java:105`
validiert zwar den Wert (nicht negativ, bei aktiv positiv), aber **999.00 ist gültig** —
die Änderung wird also ohne Fehler übernommen.

### 4. Warum die bisherigen Tests trotzdem grün sind

| Schutz | was er verhindert | was er *nicht* verhindert |
|---|---|---|
| `Stream.toList()` | `all.clear()`, `all.add(...)` | `employee.setHourlyWage(...)` auf einem Element |
| `Collections.unmodifiableCollection(...)` im Service | Ersetzen der Collection | Mutation der enthaltenen Objekte |
| `assertThrows(..., all::clear)` im Test | Strukturänderung | Zustandsänderung eines Employee |

Die Aussage „die Ausgabe ist unveränderlich" bezog sich bisher auf die **Hülle**. Die
**Inhalte** sind es nicht. Genau das ist die Major-Finding der SHF-002-Abnahme.

### 5. Auswirkung

- Die Akzeptanz „Schutz gegen unbeabsichtigte externe Änderungen" ist nur halb erfüllt.
- Ein Aufrufer (z. B. später ein REST-Adapter oder ein Import) kann Stammdaten umgehen,
  ohne den Service und seine Regeln zu durchlaufen.
- SHF-010 verlangt reproduzierbare Abrechnungen. Zwar friert der Snapshot die Daten ein;
  wenn aber der **lebendige Bestand** durch solche Mutationen driftet, kann eine spätere
  Korrektur von anderen Ausgangswerten ausgehen als die ursprüngliche Abrechnung.

### 6. Lösungswege

| Weg | Idee | Vorzug | Preis |
|---|---|---|---|
| **A — Defensive Copies** (Empfehlung für Phase 1) | `findAll()` und `findById()` geben Kopien der Employees zurück | lokal, sofort testbar, Entität bleibt veränderbar | Kopie und Bestand können auseinanderlaufen; Änderungen brauchen einen expliziten `save`/Update |
| **B — Unveränderliche Entität** | keine öffentlichen Setter; Änderungen erzeugen ein neues Objekt mit gleicher UUID | Referenzen sind gefahrlos teilbar; passt zu Snapshot-Denken in SHF-010 | größerer Refactor; `deactivate()` müsste neu entwerfen; widerspricht der SHF-001-Begründung „Klasse weil mutabel" |
| **C — Setter einschränken** | Setter paketprivat, nur Repository/Service dürfen mutieren | wenig Code | „paketprivat" ist hier dieselbe Package wie Aufrufer; Schutz ist schwach, nicht vollständig |
| **D — Read-Modell / DTO** | nach außen unveränderliche Wertobjekte statt Entitäten | saubere Grenze, später auch für REST nutzbar | in Phase 1 noch kein Auslieferungskonzept — erst mit SHF-017 sinnvoll |

**Empfehlung A** für SHF-002: Eine Kopie muss **alle** Felder übernehmen — ID, Namen,
Vertragsmodell, Qualifikationen, Lohn, Vertragszeit, Trinkgeldberechtigung und Status.
Fehlt ein Feld, verliert die Kopie stillschweigend Daten. Der Builder eignet sich dafür,
weil er alle Werte benannt setzen kann.

Pseudocode der Prüfung:

```
Gegeben: Mitarbeiter mit Lohn 15.00 im Bestand
Aktion:  Kopie aus findById holen, kopie.setHourlyWage(999.00)
Erwartung: employeeRepository.findById(id).getHourlyWage() == 15.00
```

> **Merksatz 12:** `unmodifiableList` schützt den **Behälter**, nicht den **Inhalt**.
> Wer veränderbare Objekte nach außen gibt, gibt die Kontrolle über ihren Zustand ab.

> **Merksatz 13:** Bei veränderbaren Entitäten ist „unveränderliche Ausgabe" erst dann
> wahr, wenn auch die Elemente kopiert oder unveränderlich sind.

### 7. Repetitionsfrage

**Frage:** Ist das eine Injection-Schwäche, weil der Service das Repository injiziert?

**Antwort:** Nein. Die Injektion des Repositories ist korrekt und macht den Service gerade
testbar. Das Problem entsteht **nach** der Injektion: Das Repository gibt Referenzen auf
seine gespeicherten Entitäten heraus. Der Angreifer ist hier kein böser Eingabewert,
sondern ein ganz normaler Aufrufer mit einer Referenz. Fachlich heißt das Aliasing bzw.
fehlende defensive Kopien.

### 8. Regeln für die Zukunft

1. Bei jeder öffentlichen Collection-Ausgabe fragen: *Sind die Elemente auch geschützt?*
2. Entweder unveränderliche Elemente (Records/keine Setter) oder Kopien ausgeben.
3. Kopien vollständig bilden — ein vergessenes Feld ist ein stiller Datenverlust.
4. Einen Test schreiben, der ein Element mutiert und danach den Bestand prüft.
5. Den gewählten Weg dokumentieren und begründen (ADR oder PR), nicht implizit lassen.

**Schlagwörter:** `aliasing`, `defensive copy`, `mutable entity`, `reference leak`,
`unmodifiableList`, `shallow vs deep immutability`, `snapshot`.

---

## Rückblick: Kopien an allen Ausgabepfaden

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, warum eine teilweise umgesetzte defensive Kopie
nicht ausreicht, und wie du mit zwei Tests nachweist, dass **alle** Ausgabepfade geschützt
sind.

### 2. Grundbegriff: Konsistenz über Pfade

Ein Bestand hat mehrere Ausgabepfade: `findAll()`, `findById()`, `deactivateEmployee()`,
`save()`. Der Schutz ist nur dann echt, wenn **jeder** Pfad dieselbe Garantie gibt. Ein
einziger Pfad, der die gespeicherte Referenz zurückgibt, macht die übrigen Schutzmaßnahmen
wirkungslos — der Aufrufer nimmt einfach den offenen Pfad.

**Beispiel außerhalb der Gastronomie.** Ein Tresen hat vier Ausgänge. Drei haben eine
Selbstschließ-Tür, einer steht offen. Ob der Raum „abgeschlossen" ist, entscheidet der
offene Ausgang — nicht die drei guten.

### 3. Ausgangslage

| Pfad | Kopie? | Zustand vor der Korrektur |
|---|---|---|
| `findAll()` | ja | `.map(Employee::new)` |
| `findById()` | ja | `.map(Employee::new)` |
| `save()` | ja | Kopie in die Map, Kopie zurück |
| `deactivateEmployee()` | **nein** | `Optional.of(employee)` — gespeicherte Referenz |

Der Nachweis mit einem Standalone-Lauf gegen `target/classes`:

```
nach Mutation der findById-Kopie:        15.00   ✓
nach Mutation der deactivate-Rueckgabe: 999.00   ✗   (Leck)
```

Nach der Korrektur auf `Optional.of(employee).map(Employee::new)` liefern beide Pfade
`15.00`.

### 4. Warum die 31 grünen Tests nichts bewiesen

Kein einziger Test rief `setHourlyWage` auf einem zurückgegebenen Objekt auf. Die Tests
prüften Sortierung, Unveränderbarkeit der **Liste** und Momentaufnahme — aber nie die
**Elemente**. Würde man alle Kopierungen entfernen, blieben sie grün. Damit war Merksatz 1
(Rot-Wenn-Test) verletzt: Die Implementierung war richtig, aber ungeprüft.

### 5. Die zwei neuen Tests

| Test | Aktion | Erwartung |
|---|---|---|
| `shouldNotChangeStoredEmployeeWhenFoundCopyIsMutated` | Kopie aus `findById`, `setHourlyWage(999.00)` | gespeicherter Lohn bleibt `15.00` |
| `shouldNotChangeStoredEmployeeWhenDeactivatedCopyIsMutated` | Kopie aus `deactivateEmployee`, `setHourlyWage(999.00)` | Lohn bleibt `15.00`, Status ist `INACTIVE` |

Der zweite Test behauptet zusätzlich, dass die Deaktivierung *im Bestand* wirkt, obwohl
nach außen eine Kopie geht. Das verhindert den umgekehrten Fehler: eine Kopie zurückgeben,
aber vergessen, die Entität vorher zu mutieren.

### 6. Rot-Grün-Nachweis

Ich habe die beiden `.map(Employee::new)`-Aufrufe vorübergehend entfernt:

```
Tests run: 33, Failures: 2
shouldNotChangeStoredEmployeeWhenFoundCopyIsMutated:
    expected: <15.00> but was: <999.00>
shouldNotChangeStoredEmployeeWhenDeactivatedCopyIsMutated: ... FAILURE
BUILD FAILURE
```

Nach Wiederherstellung:

```
Tests run: 33, Failures: 0
BUILD SUCCESS
```

Damit sind die Tests genau auf die Änderung geeicht — sie sind nicht nur grün, sondern
würden bei Rücknahme rot.

> **Merksatz 14:** Der Schutz ist so stark wie sein **schwächster Ausgabepfad**. Ein
> unkopierter Pfad genügt, um alle anderen zu entwerten.

> **Merksatz 15:** Eine korrekte Implementierung ohne Test ist ein glücklicher Zufall.
> Erst der Rot-Grün-Nachweis macht sie zu gesichertem Wissen.

### 7. Repetitionsfrage

**Frage:** Warum reicht ein Test für `findById` nicht, obwohl `save` und `findAll` dieselbe
Kopierlogik verwenden?

**Antwort:** Weil jeder Pfad eine eigene Codezeile mit eigener Kopierentscheidung ist. Ein
Test für `findById` würde die fehlende Kopie in `deactivateEmployee` nie sehen — genau das
ist hier passiert. Jeder Pfad braucht seine eigene Behauptung.

### 8. Regeln für die Zukunft

1. Alle öffentlichen Ausgabepfade auflisten, bevor man „abgesichert" sagt.
2. Für jeden Pfad einen Test schreiben, der ein zurückgegebenes Objekt mutiert.
3. Die Mutation mit einem gültigen Wert durchführen — ein ungültiger Wert würde von der
   Validierung abgefangen und nichts beweisen.
4. Nach dem Hinzufügen der Tests die Kopierung kurz entfernen: Die Tests **müssen** rot
   werden.
5. Nach dem Nachweis den Originalzustand wiederherstellen und erneut grün laufen lassen.

**Schlagwörter:** `defensive copy`, `output paths`, `red-green proof`, `aliasing`,
`mutable entity`, `assertAll`, `reference leak`.

---

## Rückblick: Insert vs. Update

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, warum „Hinzufügen" und „Ändern" zwei eigene
Operationen mit unterschiedlichen Vorbedingungen sind, und warum ein geänderter Mitarbeiter
nicht einfach erneut an `addEmployee()` gegeben werden darf.

### 2. Grundbegriff: Zwei Befehle, zwei Vorbedingungen

| Operation | Vorbedingung | Bei Verletzung |
|---|---|---|
| **Insert** (`add`) | ID darf **nicht** vorhanden sein | „bereits vorhanden" |
| **Update** | ID **muss** vorhanden sein | „nicht gefunden" |

Beides sind Befehle mit klarer Erwartung an den Zustand. Wer sie vermischt, verliert die
Möglichkeit, Fehler präzise zu melden. Das Stichwort **Idempotenz** ist hier noch nicht das
Thema — das kommt in SHF-019 bei nebenläufigen Abrechnungen.

**Beispiel außerhalb der Gastronomie.** Ein neuer Mitarbeiter bekommt einen Personalausweis
ausgestellt (insert). Geht er zum Schalter und sagt „Ich möchte meinen Ausweis ändern", darf
der Schalter nicht sagen „Den gibt es schon" — er muss den vorhandenen Ausweis nehmen und
korrigieren (update). Derselbe Schalter, aber zwei verschiedene Vorgänge.

### 3. Ausgangslage und der auslösende Fehler

Vor der Erweiterung gab es nur `addEmployee()`. Wer einen Mitarbeiter ändern wollte, nahm
eine Kopie aus `findById()`, setzte den neuen Lohn und gab sie an `addEmployee()`. Die Antwort
war: **„Employee with id ... already exists."**

Der Grund lag in zwei Ebenen:

- `EmployeeService.java:36–39` prüft `findById(id).isPresent()` und lehnt ab.
- `InMemoryEmployeeRepository.save(...)` lehnt eine vorhandene UUID zusätzlich ab.

Gleichzeitig gab es **keinen Update-Pfad**. Da `findById()` Kopien liefert, bewirkte
`kopie.setHourlyWage(...)` gar keine Persistenz. Die einzige dauerhafte Mutation war
`deactivateEmployee`.

### 4. Zwei Designwege

| Weg | Idee | Vorzug | Preis |
|---|---|---|---|
| **A — eigene Update-Operation** (gewählt) | `update(...)` im Repository, `updateEmployee(...)` im Service; `save` bleibt insert-only | klare Vorbedingungen, eigene Fehlermeldungen, Repository-Invariante bleibt | eine Methode mehr |
| **B — `save` als Upsert** | vorhandene ID wird überschrieben | weniger Code | Duplikatprüfung wandert komplett in den Service; `add` und `update` sind nicht mehr unterscheidbar |

Gewählt wurde **A**, weil die Fehlermeldung fachlich wichtig ist: „bereits vorhanden" und
„nicht gefunden" sind verschiedene Fehler mit verschiedenen Ursachen.

### 5. Die neue Kette

```
Service.updateEmployee(employee)
  ├─ null → IllegalArgumentException
  └─ Repository.update(employee)
       ├─ ID unbekannt → Optional.empty()  → Service: IllegalArgumentException „not found"
       └─ ID bekannt   → Kopie in die Map, Kopie des gespeicherten Zustands zurück
```

Wichtig sind die **zwei Kopien** auch hier:

- Die Eingabe wird kopiert, bevor sie in die Map kommt — spätere Mutationen des übergebenen
  Objekts treffen den Bestand nicht.
- Die Rückgabe ist eine Kopie des gespeicherten Objekts — Mutationen am Ergebnis treffen den
  Bestand nicht.

Der Test `shouldIsolateStoredEmployeeFromUpdateCopies` mutiert danach **sowohl** die Eingabe
als auch die Rückgabe und prüft, dass der gespeicherte Lohn unverändert bei 99.00 bleibt.

### 6. Neue Tests

| Test | Behauptung |
|---|---|
| `shouldUpdateExistingEmployee` | gespeicherter Lohn wird 99.00, Rückgabe trägt denselben Lohn und dieselbe UUID |
| `shouldRejectInvalidUpdateInput` | unbekannte ID → Exception + `Optional.empty()` am Repository; `null` → Exception |
| `shouldIsolateStoredEmployeeFromUpdateCopies` | Mutation von Eingabe und Rückgabe nach dem Update lässt den Bestand unverändert |

`./mvnw clean verify`: **36 Tests, 0 Fehler, BUILD SUCCESS**.

### 7. Merksätze

> **Merksatz 16:** Insert und Update sind zwei Befehle mit **entgegengesetzten**
> Vorbedingungen. Wer sie in eine Methode presst, kann Fehler nicht mehr präzise melden.

> **Merksatz 17:** Ein Update kopiert in **beide** Richtungen: die Eingabe hinein, den
> gespeicherten Zustand heraus. Sonst kann eine Seite den Bestand stumm verändern.

### 8. Repetitionsfrage

**Frage:** Warum kann `updateEmployee` nicht einfach `save` aufrufen?

**Antwort:** Weil `save` eine vorhandene UUID ausdrücklich ablehnt — genau die Prüfung, die
`addEmployee` braucht. Um `save` für Updates zu benutzen, müsste man es zum Upsert machen und
die Duplikatprüfung vollständig in den Service verlagern. Dann wären beide Operationen nicht
mehr fachlich unterscheidbar (Merksatz 16).

### 9. Regeln für die Zukunft

1. Für jede mutierende Operation die Vorbedingung explizit benennen: „neu" oder „vorhanden".
2. Unbekannte ID immer explizit behandeln — nie stillschweigend anlegen oder ignorieren.
3. Update-Eingabe und Update-Rückgabe kopieren.
4. Fehlermeldungen fachlich halten: „bereits vorhanden" ≠ „nicht gefunden".
5. Bei REST später: POST → insert, PUT → update, passende Statuscodes 201/404.

**Schlagwörter:** `insert vs update`, `upsert`, `precondition`, `defensive copy`,
`Optional.empty`, `explicit error`, `idempotency`.

---

## Halboffene Grenzen: inklusiv unten, exklusiv oben

### 1. Lernziel

Nach diesem Abschnitt kannst du die Regel `[start, end)` sicher anwenden und die beiden
klassischen Fehler erklären: eine geschlossene Überlappungsformel und eine doppelt
negierte Membership-Prüfung.

### 2. Grundbegriff

Ein halboffenen Intervall `[start, end)` enthält:

- den `start` — die untere Grenze ist **inklusiv**;
- aber **nicht** den `end` — die obere Grenze ist **exklusiv**.

In Worten:

```
x ∈ [start, end)  ⇔  x >= start  UND  x < end
```

**Beispiel außerhalb der Gastronomie.** Ein Fahrplan sagt „Schicht von 10:00 bis 12:00".
Um 12:00 geht die Person bereits; die nächste beginnt um 12:00. Beide gleichzeitig am
Arbeitsplatz wären eine Doppelbesetzung — genau deshalb zählt 12:00 nicht mehr zur ersten
Schicht.

### 3. Die zwei Fehler im konkreten Code

**Fehler 1 — `overlaps()` war geschlossen.**

Die alte Formel war:

```
end >= other.start  UND  start <= other.end
```

Bei `[10,12)` und `[12,13)` ist `end == other.start` → die Formel meldet Überlappung.
Die korrekte halboffene Regel lautet:

```
start < other.end  UND  other.start < end
```

Nur **streng** kleiner — Gleichheit bedeutet bloßes Angrenzen.

**Fehler 2 — `contains()` hatte zwei `!isBefore`.**

Die fehlerhafte Bedingung war `instant >= start && instant >= end`. Für `[10,12)` ist damit
nur `>= 12` enthalten — genau umgekehrt. Die korrekte Bedingung ist:

```
instant >= start  UND  instant < end
```

Merke: Die untere Grenze wird mit `!isBefore(start)` geprüft, die obere mit
`isBefore(end)` — **ohne** Ausrufungszeichen. Wer beide negiert, erhält „ab dem Ende".

### 4. Nachweis

Die vier zuvor roten Tests sind jetzt grün:

| Test | vorher | jetzt |
|---|---|---|
| `adjacentIntervalsDoNotOverlap` | `false` erwartet, `true` geliefert | grün |
| `startIsIncluded` | `true` erwartet, `false` geliefert | grün |
| `middleIsIncluded` | `true` erwartet, `false` geliefert | grün |
| `endIsExcluded` | `false` erwartet, `true` geliefert | grün |

`./mvnw clean verify`: **51 Tests, 0 Failures, 2 Skipped, BUILD SUCCESS**. Die zwei
Skipped sind die DST-Platzhalter — ein eigenes, noch offenes Thema.

> **Merksatz 18:** In `[start, end)` ist die untere Grenze drin und die obere draußen.
> Jede Formel, die `<= end` oder `end >= ...` benutzt, ist für halboffene Intervalle falsch.

> **Merksatz 19:** Zwei `<` prüfen, ob sie sich **berühren**; ein `<` und ein `>=` prüfen,
> ob ein Punkt **drin** ist. Verwechsle die beiden Fragen nicht.

### 5. Repetitionsfrage

**Frage:** Warum überlappen `[10:00, 12:00)` und `[12:00, 13:00)` nicht, obwohl sie sich
bei 12:00 „berühren"?

**Antwort:** Weil 12:00 nicht mehr im ersten Intervall liegt. Das erste endet *exklusiv*
um 12:00, das zweite beginnt *inklusiv* um 12:00 — es gibt keinen gemeinsamen Zeitpunkt
(Merksatz 18).

### 6. Regeln für die Zukunft

1. Bei jeder neuen Intervallmethode zuerst hinschreiben: `[start, end)`.
2. Oben nie `<=` oder `!isBefore`, unten nie `<` verwenden.
3. Überlappung mit zwei **strikten** `<` prüfen.
4. Für Angrenzung einen eigenen Test haben — dieser Fall ist der häufigste Fehler.
5. `contains(end)` immer explizit testen; er ist der Grenzfall, der am leichtesten
   übersehen wird.

**Schlagwörter:** `half-open interval`, `inclusive lower bound`, `exclusive upper bound`,
`overlap`, `contains`, `Instant`, `boundary test`.

---

## Rückblick: Ortszeit und DST

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, warum die Umrechnung von Ortszeit nach `Instant`
eine eigene, validierende Schicht braucht, und wie Lücken und doppelte Zeiten explizit
behandelt werden.

### 2. Grundbegriff: Drei Fälle pro lokaler Zeit

`ZoneRules.getValidOffsets(localDateTime)` liefert für eine lokale Zeit in einer Zone genau
eine von drei Mengen:

| Anzahl Offset | Bedeutung | Verhalten im Projekt |
|---|---|---|
| 0 | **Sommerzeitlücke** — die Uhrzeit existiert nicht | ablehnen |
| 1 | eindeutige Zeit | Offset übernehmen |
| 2 | **doppelte Zeit** — die Uhrzeit kommt zweimal vor | explizite Auflösung verlangen |

**Beispiel außerhalb der Gastronomie.** Bei der Uhrumstellung gibt es eine Minute, die es
nicht gibt, und eine Stunde, die zweimal kommt. Wer „einfach weiterzählt", landet entweder
in der falschen Minute oder bucht die Schicht einmal zu oft.

### 3. Warum der Record nur `Instant` speichert

`Instant` ist eindeutig und ideal für Dauer und Vergleich. Aber: Sobald man eine lokale Zeit
in einen `Instant` umgerechnet hat, ist die Information „diese Zeit war doppelt" **weg**.
Deshalb gehört die Prüfung **vor** den Record.

Die Struktur ist jetzt:

```
LocalDateTime + ZoneId + Auflösungsregel
        ↓  validieren und auflösen
Instant start / Instant end
        ↓
TimeInterval (unveränderlicher Record)
```

Das Record selbst bleibt schlank; die Erzeugungsfunktion `of(...)` trägt die fachliche
Verantwortung für DST.

### 4. Die drei Auflösungsregeln

`AmbiguousResolution` ist ein Enum mit drei Werten:

- `REJECT` — doppelte Zeit wird abgelehnt (die strengste und oft richtige Wahl).
- `EARLIER` — der Offset **vor** der Umstellung wird gewählt.
- `LATER` — der Offset **nach** der Umstellung wird gewählt.

Lücken werden **immer** abgelehnt — es gibt keinen vernünftigen „früher/später"-Offset für
eine Zeit, die nicht existiert.

### 5. Konkrete Fälle

| Eingabe | Zone | Ergebnis |
|---|---|---|
| `2026-03-29T02:30` | Europe/Berlin | Ablehnung — existiert nicht |
| `2026-10-25T02:30`, `REJECT` | Europe/Berlin | Ablehnung — doppelt |
| `2026-10-25T02:30`, `EARLIER` | Europe/Berlin | `2026-10-25T00:30Z` (+02:00) |
| `2026-10-25T02:30`, `LATER` | Europe/Berlin | `2026-10-25T01:30Z` (+01:00) |
| `2026-12-07T10:00` | Europe/Berlin | `2026-12-07T09:00Z` (+01:00), Dauer 2 h |

Die beiden aufgelösten Instants sind eine Stunde auseinander — genau der Unterschied, der
bei einer doppelten Ortszeit existiert.

### 6. Nachweis

Die vier DST-Tests sind aktiv und grün; `./mvnw clean verify` → **53 Tests, 0 Failures,
0 Skipped, BUILD SUCCESS**. Es gibt keine übersprungenen Tests mehr.

> **Merksatz 20:** `Instant` ist eindeutig, aber „dummen" — er weiß nicht, ob seine lokale
> Quelle doppelt oder nicht existent war. Validiere **vor** der Umrechnung.

> **Merksatz 21:** `ZonedDateTime.of(...)` verschiebt Lücken stillschweigend nach vorn und
> wählt bei doppelten Zeiten den früheren Offset. Das ist genau das, was der Vertrag
> verbietet: keine stillschweigende Interpretation.

### 7. Repetitionsfrage

**Frage:** Warum reicht `ZonedDateTime.of(2026, 3, 29, 2, 30, 0, 0, BERLIN)` nicht?

**Antwort:** Weil diese Methode die nicht existente Zeit automatisch auf 03:30 verschiebt.
Der Aufrufer merkt nicht, dass seine Eingabe ungültig war. Wir wollen dagegen eine
explizite Ablehnung — deshalb `getValidOffsets(...)` und eigenes Prüfen (Merksatz 21).

### 8. Regeln für die Zukunft

1. Lokale Zeiten nie direkt in `Instant` umrechnen, ohne `getValidOffsets` zu prüfen.
2. Lücken immer ablehnen; doppelte Zeiten nur mit expliziter Regel auflösen.
3. Auflösung im Methodennamen oder Enum sichtbar machen — nie ein verstecktes Default.
4. Datum und Zone immer explizit angeben; „irgendwo 02:30" gibt es nicht.
5. Die gewählte Regel mit den konkreten Instant-Werten testen, nicht nur „es gibt keine
   Exception".

**Schlagwörter:** `ZoneRules`, `getValidOffsets`, `DST gap`, `ambiguous time`,
`ZonedDateTime`, `Instant`, `explicit resolution`.

---

## Bedeutung von Überlappung

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, warum dieselbe Überlappungsaussage in einem Fall
ein Fehler und im anderen Fall die gewünschte Besetzung ist — und woran man das entscheidet.

### 2. Grundbegriff: Prädikat versus Regel

`TimeInterval.overlaps(...)` beantwortet nur eine Frage:

> Haben diese beiden Zeitmengen mindestens einen gemeinsamen Zeitpunkt?

Das ist ein **Prädikat**, kein Verbot. Ob das Ergebnis „ja" gut oder schlecht ist, entscheidet
die **fachliche Beziehung** zwischen den beiden Dingen, die man vergleicht.

**Beispiel außerhalb der Gastronomie.** Drei Kellner stehen gleichzeitig im Service — das
ist die Besetzung. Drei Kellner stehen gleichzeitig an demselben Platz — das ist ein Fehler.
Die Uhrzeiten sind identisch; der Unterschied liegt darin, ob die Personen verschiedene
Arbeitsplätze haben.

### 3. Die entscheidende Frage

Vor jeder Verwendung von `overlaps()` steht die Frage:

> Welche beiden Dinge vergleiche ich — und schließen sie sich gegenseitig aus?

| Vergleichspaar | „ja, überlappt" bedeutet | Konsequenz |
|---|---|---|
| zwei Einsätze **derselben Person** | gleichzeitig zwei Rollen | Konflikt, ablehnen |
| Einsatz vs. **Verfügbarkeit** derselben Person | Einsatz außerhalb der Verfügbarkeit | ablehnen |
| zwei **Pausen** derselben Ist-Schicht | Zeit wird zweimal subtrahiert | ablehnen |
| Einsätze **verschiedener Personen** | zwei Leute zur gleichen Zeit | **erwünscht**, zählt als Besetzung |
| Einsätze vs. **Schichtbedarf** | Bedarf wird erfüllt | Anzahl zählen, nicht „überlappt" prüfen |

### 4. Warum 1-n Personen die Prüfung nicht überflüssig macht

Der Schichtbedarf nennt eine **Anzahl pro Rolle**: „18:00–22:00, 3 × SERVICE". Drei
Mitarbeiter mit demselben Intervall sind genau diese drei. Die Intervalle überlappen
sich — und das ist korrekt.

Gleichzeitig gilt: Anna darf nicht *zusätzlich* `[20:00, 22:00)` als BAR übernehmen. Bei
ihr wäre die Überlappung ein Konflikt, weil eine Person nicht zwei Einsätze gleichzeitig
besetzen kann. Mehrere Qualifikationen machen aus ihr nicht zwei Personen.

Die Regel lautet also nicht „Intervalle dürfen sich nicht überlappen", sondern:

> **Pro Person** dürfen sich Einsätze nicht überlappen. **Über Personen hinweg** ist
> Überlappung die normale Besetzung.

### 5. Pausen als Sonderfall

Eine Pause `[20:00, 20:30)` liegt zwangsläufig **innerhalb** der Schicht `[18:00, 22:00)`.
Diese Überlappung ist gewollt — die Pause wird einmal vom Brutto abgezogen. Überlappen
sich dagegen **zwei Pausen**, würde dieselbe Zeit doppelt subtrahiert. Auch hier entscheidet
das Paar, nicht das Prädikat.

### 6. Wo das im Projekt hinführt

| Ticket | Verwendung |
|---|---|
| SHF-003 | das Prädikat selbst: korrekte halboffene Mathematik |
| SHF-005 | Qualifikation + Überlappung **pro Person** prüfen |
| SHF-006 | Pausen innerhalb der Schicht, Pausen untereinander nicht überlappend |
| SHF-011 | Validator sammelt alle Konflikte nachvollziehbar |

> **Merksatz 22:** Überlappung ist ein **Werkzeug**, kein Verbot. Erst die Frage „welche
> beiden Dinge vergleiche ich?" entscheidet, ob „ja" ein Fehler oder die Besetzung ist.

> **Merksatz 23:** Die Prüfung gilt **pro Person**. Über verschiedene Personen hinweg ist
> eine Überlappung die erwartete Abdeckung des Bedarfs.

### 7. Repetitionsfrage

**Frage:** Warum darf der Validator nicht einfach alle überlappenden Einsätze des Tages ablehnen?

**Antwort:** Weil er dann die Besetzung selbst ablehnen würde. Drei Service-Kräfte in
derselben Schicht überlappen zeitlich, sind aber drei verschiedene Personen und erfüllen
den Bedarf. Ablehnen darf man nur Überlappungen innerhalb **einer** Person oder zwischen
einer Person und ihrer Verfügbarkeit (Merksatz 23).

### 8. Regeln für die Zukunft

1. Vor jedem `overlaps()`-Aufruf das Paar benennen.
2. Bei Einsätzen immer die Person mit in den Vergleich nehmen.
3. Bedarf über **Anzahl** prüfen, nicht über Überlappung.
4. Pausen gegen die Schicht und gegen andere Pausen getrennt behandeln.
5. Einen Test „zwei Personen, gleiche Zeit → gültig" schreiben, damit die Regel nicht
   versehentlich global angewendet wird.

**Schlagwörter:** `overlap predicate`, `same person`, `coverage`, `headcount`,
`break validation`, `specification`, `validator`.

---

## Rückblick: Verfügbarkeit und Bedarf

### 1. Lernziel

Nach diesem Abschnitt kannst du gespeicherte Fakten von abgeleiteten Sichten trennen,
„Anzahl pro Rolle" typsicher abbilden und den `TimeInterval` aus SHF-003 wiederverwenden,
ohne die Intervall-Logik zu duplizieren.

### 2. Grundbegriff: Fakt versus Sicht

| | gespeichert | abgeleitet |
|---|---|---|
| Verfügbarkeit eines Mitarbeiters | ja | — |
| Bedarf für Rolle + Zeitraum | ja | — |
| „Mitarbeiter, die Service können" | nein | Filter: aktiv + qualifiziert + verfügbar |
| „Schichten, auf die sich jemand eintragen kann" | nein | Filter: Bedarf ∩ Verfügbarkeit |

Wer eine abgeleitete Sicht zusätzlich speichert, erzeugt einen **zweiten Datenbestand**, der
veralten kann. Das verletzt DRY und führt zu widersprüchlichen Antworten, sobald sich
Verfügbarkeit oder Bedarf ändern.

**Beispiel außerhalb der Gastronomie.** Die Speisekarte ist der Fakt. Die Liste „was Tom
heute essen kann" ist eine Sicht — man errechnet sie aus Karte und Allergien. Wer diese
Liste abspeichert und die Karte ändert, hat morgen eine falsche Liste.

### 3. Die gewählte Struktur

```
de.shiftfair.planning
  Availability          = employeeId + TimeInterval
  ShiftDemand           = TimeInterval + Qualification + requiredCount
  AvailabilityRegistry  = Map<UUID, List<Availability>>
  DemandRegistry        = List<ShiftDemand> + Abfragen
```

- `Availability` und `ShiftDemand` sind **Records** — unveränderliche Werte ohne Identität.
- Die Register sind die **zustandsbehafteten** In-memory-Behälter (Phase 1, keine DB).
- `TimeInterval` wird unverändert übernommen — keine zweite Dauer- oder DST-Logik.

### 4. „Anzahl pro Rolle" ohne Magic Indices

Ein `int[]` oder eine Liste mit „Index 0 = SERVICE" ist fragil: Reihenfolge wird zur
Bedeutung. Die robuste Form ist eine Zuordnung mit der **Rolle als Schlüssel**:

```
SERVICE → 3
BAR     → 1
KÜCHE   → 2
```

`EnumMap` ist genau dafür da: geschlossene Schlüsselmenge, typsicher, kein String-Parsen.
`countsAt(instant)` summiert alle Bedarfe, deren Intervall den Zeitpunkt enthält, und gibt
eine **unveränderliche** Map zurück. Fehlt eine Rolle, ist sie nicht vorhanden — das
bedeutet „kein Bedarf", nicht „Anzahl 0".

### 5. Überlappende Verfügbarkeiten

Für dieselbe Person werden überlappende Fenster **abgelehnt**, nicht zusammengeführt.
Zusammenführen wäre eine *stillschweigende Korrektur*: Der Aufrufer glaubt, zwei Fenster
übergeben zu haben, und bekommt eines zurück. Ablehnen macht den Konflikt sichtbar.

Bei **verschiedenen** Personen ist dieselbe Zeit erlaubt — das ist Besetzung, kein Konflikt
(Merksatz 23).

### 6. Fehler im eigenen Test — lehrreich

Der erste Test `multipleWindowsAreSorted` legte `[11,13)` und `[10,12)` an. Diese Fenster
überlappen sich — das Register hat korrekt abgelehnt, und der Test ist mit einem
`IllegalArgumentException` fehlgeschlagen. Korrekt ist `[10,12)` und `[12,13)`: angrenzend,
nicht überlappend.

> **Merksatz 24:** Auch Testdaten müssen die Invariante erfüllen, die der Test prüfen will.
> Ein roter Test ist nicht immer ein Produktionsfehler — manchmal ist das fixture falsch.

### 7. Zeitangaben

Die Frühschicht ist nicht „immer 18–24" als Identität, sondern ein **Wert** `[18:00,
00:00 des Folgetags)`. „24 Uhr" wird als expliziter Zeitpunkt am nächsten Tag mit Datum
geschrieben — nie als Zahl 24 (Merksatz 18).

> **Merksatz 25:** Wiederverwende den **Typ** `TimeInterval`, nicht einen an einen Schichtnamen
> gebundenen Wert. Der Name „Früh" ist ein Label, kein Zeitpunkt.

### 8. Regeln für die Zukunft

1. Speichere Fakten, leite Sichten ab — pflege niemals beides.
2. Rolle als Schlüssel, nie als Listenposition.
3. Leere Abfrage = „kein Bedarf", nicht „0".
4. Überlappung pro Person ablehnen, über Personen hinweg zulassen.
5. `TimeInterval` für alles Zeitliche wiederverwenden; Datum an beiden Enden explizit.

**Schlagwörter:** `derived view`, `EnumMap`, `availability`, `demand`, `headcount`,
`defensive copy`, `TimeInterval`, `DRY`.

---

## Rückblick: Bedarfsermittlung

### 1. Lernziel

Nach diesem Abschnitt kannst du erklären, wie aus Location, Öffnungszeiten, Betriebstagen
und optionalem Ticketverkauf ein `ShiftDemand` entsteht — und warum diese Kette eine
Prognose bleibt, die niemals in die Abrechnung darf.

### 2. Grundbegriff: Fakt, Prognose, Ableitung

| Ebene | Beispiel | Charakter |
|---|---|---|
| **Fakt** | Kapazität 120, Küche vorhanden, Öffnungszeiten | dauerhaft gegeben |
| **Tages-Tatsache** | am 7.12. ist Konzert, 120 Tickets verkauft | gebunden an ein Datum |
| **Prognose** | 108 erwartete Gäste nach 10 % No-Show | Schätzung, kein Ist |
| **Ableitung** | SERVICE 4, KÜCHE 2 für das Intervall | Ergebnis einer Regel |

**Beispiel außerhalb der Gastronomie.** Ein Veranstalter verkauft 120 Tickets. Die Feuerwehr
rechnet mit einer No-Show-Quote und plant Deshalb weniger Personal. Ob tatsächlich 120 oder
80 Leute kamen, weiß man erst nach dem Abend — und genau diese Ungewissheit ist der Grund,
warum Prognose und Abrechnung getrennt bleiben.

### 3. Zwei Korrekturen am ursprünglichen Entwurf

**Kapazität kommt nicht aus dem Betriebstyp.** „Restaurant = 80 Plätze" wäre eine
willkürliche Regel. Der Typ bestimmt den **Rollenmix** (KÜCHE ja/nein, BAR-Anteil), die
Kapazität ist ein eigenes, gegebenes Feld der Location.

**„Konzert heute" gehört nicht an die Location.** Die Location hat `liveMusicPossible` als
dauerhaftes Merkmal. Ob an einem konkreten Datum ein Event stattfindet, ist eine
**Tages-Tatsache** mit eigenem Datum, eigenen Ticketzahlen und eigenem Eintrittsmodus. Würde
man das auf die Location schreiben, überschriebe man bei jedem Event den vorherigen Wert.

### 4. Die Ableitungskette

```
Location (Typ, Kapazität, Küche, Zone)
  + Öffnungszeiten (Wochentag, Start, Ende)
  + Betriebstage (explizite Daten)
  + optional Event (Datum, Tickets, freier Eintritt)
        ↓  AttendanceForecast (No-Show-Regel)
        ↓  StaffingPolicy (Rollenmix-Regel)
ShiftDemand (Intervall, Rolle, Anzahl)
```

Beide Regeln sind **Interfaces** und damit austauschbar. `NoShowForecast(10)` liefert aus
120 Tickets 108 Gäste; `SimpleStaffingPolicy` daraus SERVICE 4 und KÜCHE 2. Bei 0 % No-Show
wären es KÜCHE 3 — die Regel wirkt sichtbar.

### 5. Explizite Fehlerbehandlung

- Mehr verkaufte Tickets als Plätze → **Ablehnung**, nicht still auf Kapazität kappen.
- Freier Eintritt mit Ticketzahl > 0 → Ablehnung (widersprüchliche Eingabe).
- Öffnungszeit in der Sommerzeitlücke → Ablehnung durch `TimeInterval.of`.
- Kein Öffnungsfenster am Tag → leerer Bedarf, kein Fehler.
- Zwei Events an einem Datum → Ablehnung; sonst wäre die Auswahl zufällig.

### 6. Nachweis

`./mvnw clean verify` → **86 Tests, 0 Failures, 0 Skipped, BUILD SUCCESS**. Neue Testklassen:
`LocationTest`, `OpeningHoursTest`, `EventTest`, `NoShowForecastTest`, `DemandDerivationTest`.

> **Merksatz 26:** Kapazität ist ein **gegebener** Wert, der Betriebstyp ein **beeinflussender**
> Wert. Aus dem Typ eine Platzzahl abzuleiten wäre eine versteckte Beispielregel.

> **Merksatz 27:** Eine Prognose ist ein Planungsinput, kein Abrechnungsinput. Ticketzahlen
> und No-Show-Quoten dürfen nie die Trinkgeldverteilung bestimmen — dort zählen
> freigegebene Ist-Zeiten.

### 7. Repetitionsfrage

**Frage:** Warum gehört `ticketsSold` nicht in die `Location`, sondern in ein `Event` mit Datum?

**Antwort:** Weil die Location dauerhaft ist und Tickets pro Veranstaltung wechseln. Würde man
sie auf der Location speichern, überschriebe das nächste Konzert den vorherigen Wert, und
vergangene Planungen wären nicht mehr reproduzierbar (Merksatz 26 sinngemäß).

### 8. Regeln für die Zukunft

1. Gegebene Werte, Tages-Tatsachen, Prognosen und Ableitungen getrennt modellieren.
2. Kapazität nie aus dem Betriebstyp erraten.
3. Event-Daten immer an ein Datum binden.
4. Widersprüchliche Eingaben ablehnen statt korrigieren.
5. Bedarfsregeln als austauschbare Strategien halten und die Regelversion dokumentieren.

**Schlagwörter:** `venue type`, `capacity`, `opening hours`, `event`, `attendance forecast`,
`no-show`, `staffing policy`, `derived demand`.
