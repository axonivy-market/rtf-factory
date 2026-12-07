# RTF Factory

Die RTF Factory ist ein einfach zu bedienendes Dokumentengenerierungstool, das Dokumentvorlagen im RTF-Format mit Prozessdaten und Ivy-Makrofunktionen erweitert. 
RTF-Dokumentvorlagen können mit MS Word erstellt werden. Verwende einfach Ivy-Makros als Platzhalter im Dokument.

Ein Prozessdatenattribut kann folgendermaßen eingefügt werden:
```
<%=in.customer.name%>
```
Inhalte aus dem CMS können mit einem Makro, das die Funktion cms.co aufruft, erweitert werden:
```
<%=ivy.cms.co("/labels/greeting")%>
```


## Demo

Die RTF Factory stellt ein Program-Interface-Element bereit, das eine Vorlage erweitert und das Ergebnis in deinen Prozessdaten speichert. Ein Script-Schritt sendet das Dokument anschließend zum Download. Du rufst dies normalerweise in einer User Task auf.
Die Dokumentvorlagen können im CMS oder im Dateisystem verwaltet werden.

![Demo-Dialog](images/DemoDialog.png)

1. Füge eine **Program Interface**-Aktivität mit der Java-Klasse `com.axonivy.utils.rtffactory.RtfProgramCall` hinzu.
   - `file`: die Vorlagendatei, z. B. `ExportFromCms.export("my-document-template", "rtf")`
   - `result`: Speicherort des erweiterten Dokuments, z. B. `in.expanded`
2. Füge danach einen **Script**-Schritt hinzu, um das Dokument zu senden:

```
import jakarta.faces.context.FacesContext;
import com.axonivy.utils.rtffactory.RtfExpander;
RtfExpander.send("customer.rtf", in.expanded, FacesContext.getCurrentInstance());
```

Das resultierende Beispieldokument

![Generated-Document](images/GeneratedDocument.png)


## Setup

1. Füge die RTF-Factory-Bibliothek (`com.axonivy.utils.rtffactory:rtf-factory`, Version 14.0.0) zu deinem Ivy-Projekt hinzu.
2. Füge dem Dialog-Datenobjekt ein String-Attribut `expanded` hinzu. Das erweiterte Dokument wird dort gespeichert.
3. Setze die Vorlage im Feld `file`. Verwende `ExportFromCms.export(...)`, um sie aus dem CMS zu laden, oder einen beliebigen Ausdruck, der eine Datei zurückgibt.

### Migration

Ab 14.0.0 sind die Methoden `RtfExpander.sendExpandedRtfFile(...)` und `RtfExpander.expand(...)` veraltet. Daher lässt sich ein Prozess, der sie noch aufruft, nicht kompilieren oder ausführen.

Die neue Implementierung teilt die Arbeit in zwei Teile auf:

- **Datei erweitern:** Ein Program-Interface-Schritt (`RtfProgramCall`) lädt die Vorlage aus dem Feld `file`, erweitert sie mit den Prozessdaten und speichert den Text im Feld `result`.
- **Datei abrufen:** Ein Script-Schritt ruft `RtfExpander.send(...)` auf, der den erweiterten Text als Download an den Browser sendet.

In deinem Prozess **füge einen Program-Interface-Schritt hinzu**
   - Öffne den Reiter **Java Bean** und setze die Java-Klasse auf `com.axonivy.utils.rtffactory.RtfProgramCall`.

![JavaBean-Tab](images/JavaBeanTab.png)

   - Öffne den Reiter **Configuration**:
     - **File:** Vorlagendatei (.rtf) zum Erweitern. Verwende ExportFromCms.export(...), um die Vorlage aus dem CMS zu erzeugen.
     - **Result:** `in.expanded`, die Variable, die das erweiterte Dokument erhält.

![Configuration-Tab](images/ConfigurationTab.png)

Zum Abrufen der Datei rufst du `RtfExpander.send(String fileName, String expandedStr, FacesContext facesContext)` auf. Die Methode sendet den erweiterten Text als Download an den Browser.
