package com.axonivy.utils.rtffactory.test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.axonivy.utils.rtffactory.Constants;
import com.axonivy.utils.rtffactory.RtfExpander;
import com.axonivy.utils.rtffactory.RtfProgramCall;

import ch.ivyteam.ivy.environment.IvyTest;
import ch.ivyteam.ivy.process.program.activity.AbortableExecution;
import ch.ivyteam.ivy.process.program.exec.ProgramConfig;
import ch.ivyteam.ivy.process.program.exec.ProgramContext;
import ch.ivyteam.ivy.process.program.script.ScriptingService;

/**
 * Tests the RTF expander and the ProgramExecutor that uses it
 */
@IvyTest
public class RtfExpanderIvyTest {

	@TempDir
	Path tempDir;

	@Test
	public void testExpandRtf() throws IOException {
		String rtfcontent = "Hallo Rtf <%=in.firstname%> <%=in.name%>  \\par<%=ivy.cms.co(\"/greeting\")%>! ";
		File template = writeTemplate(rtfcontent);
		ProgramContext context = mock(ProgramContext.class);
		ScriptingService script = mock(ScriptingService.class);
		when(context.script()).thenReturn(script);
		when(script.expandMacro(rtfcontent)).thenReturn("Hallo Rtf Carl Lewis \\parThank you for coming Carl!");

		String expanded = new RtfExpander(context).expand(template);

		assertThat(expanded).contains("Carl Lewis");
		assertThat(expanded).contains("Thank you for coming Carl!");
	}

	@Test
	public void testExpandReturnsNullForMissingFile() throws IOException {
		ProgramContext context = mock(ProgramContext.class);

		assertThat(new RtfExpander(context).expand(null)).isNull();
	}

	@Test
	public void testExecuteSetsDocumentWhenFileExists() throws IOException {
		File template = writeTemplate("Hello");
		ProgramContext context = mockContext(Optional.of(template), "in.expanded");
		ScriptingService script = context.script();
		when(script.expandMacro("Hello")).thenReturn("Hello Carl");

		execute(context);

		verify(script).variable("expanded", "Hello Carl");
		verify(script).executeScript("in.expanded=expanded;");
	}

	@Test
	public void testExecuteDoesNothingWhenFileIsMissing() {
		ProgramContext context = mockContext(Optional.empty(), "in.expanded");

		execute(context);

		verify(context.script(), never()).executeScript(anyString());
	}

	private File writeTemplate(String content) throws IOException {
		Path file = tempDir.resolve("template.rtf");
		Files.writeString(file, content);
		return file.toFile();
	}

	private static ProgramContext mockContext(Optional<File> file, String document) {
		ProgramContext context = mock(ProgramContext.class);
		ProgramConfig config = mock(ProgramConfig.class);
		ScriptingService script = mock(ScriptingService.class);
		when(context.config()).thenReturn(config);
		when(context.script()).thenReturn(script);
		when(config.get(Constants.ConfigKey.FILE.getKey())).thenReturn("file-expression");
		when(config.get(Constants.ConfigKey.RESULT.getKey())).thenReturn(document);
		when(script.executeExpression("file-expression", File.class)).thenReturn(file);
		when(script.variable(anyString(), any())).thenReturn(script);
		return context;
	}

	private static void execute(ProgramContext context) {
		AbortableExecution execution = new RtfProgramCall().newExecution();
		execution.execute(context);
	}
}
