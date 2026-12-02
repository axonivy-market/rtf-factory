<!--
Dear developer!     

When you create your very valuable documentation, please be aware that this Readme.md is not only published on github. This documentation is also processed automatically and published on our website. For this to work, the two headings "Demo" and "Setup" must not be changed
-->

# RTF Factory

The RTF Factory is an easy document generator that expands document templates in rft format with process data and ivy macro functions.
Rtf document templates can be created using MS Word for example. Simply use ivy macros as placeholders in the document.

A process data attribute can be inserted as follows:  
```
<%=in.customer.name%>
```
Content objects from the CMS can be expanded with a macro that calls the cms.co function  
```
<%=ivy.cms.co("/labels/greeting")%>     
```


## Migration

The methods `RtfExpander.sendExpandedRtfFile(...)` and `RtfExpander.expand(...)` were removed in 14.0.0, so a process that still calls them will not compile or run.

The new implementation splits the work into two parts:

- **Expand the file:** a Program Interface step (`RtfProgramCall`) loads the template from the `file` field, expands it with the process data, and stores the text in the `result` field.
- **Get the file:** a Script step calls `RtfExpander.send(...)`, which sends the expanded text to the browser as a download.

In your process, add a Program Interface activity
   - Open the **Java Bean** tab and set the Java class to `com.axonivy.utils.rtffactory.RtfProgramCall`.

![JavaBean-Tab](images/JavaBeanTab.png)

   - Open the **Configuration** tab:
     - **File:** Template file (.rtf) to expand, use ExportFromCms.export(...) to generate the template from CMS.
     - **Result:** `in.expanded`, the variable that receives the expanded document.

![Configuration-Tab](images/ConfigurationTab.png)


## Demo

The RTF Factory provides a Program Interface element that expands a template and stores the result in your process data. A Script step then sends the document for download. You will usually call this in a user task.
The document templates can be managed in the CMS or somewhere in the files system. 

![Demo-Dialog](images/DemoDialog.png)

1. Add a **Program Interface** activity with the Java class `com.axonivy.utils.rtffactory.RtfProgramCall`.
   - `File`: the template file, for example `ExportFromCms.export("my-document-template", "rtf")`
   - `Result`: where the expanded document is stored, for example `in.expanded`
2. Add a **Script** step after it to send the document:

```
import jakarta.faces.context.FacesContext;
import com.axonivy.utils.rtffactory.RtfExpander;
RtfExpander.send("customer.rtf", in.expanded, FacesContext.getCurrentInstance());
```

![Example-Process](images/ExampleProcess.png)

The resulting sample document

![Generated-Document](images/GeneratedDocument.png)
