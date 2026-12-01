package com.axonivy.utils.rtffactory;

import static com.axonivy.utils.rtffactory.Constants.ATTACHMENT_AND_FILENAME;
import static com.axonivy.utils.rtffactory.Constants.CONTENT_DISPOSITION;
import static com.axonivy.utils.rtffactory.Constants.CONTENT_TYPE;
import static com.axonivy.utils.rtffactory.Constants.TXT_AND_RTF_TYPE;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

import ch.ivyteam.ivy.environment.Ivy;
import ch.ivyteam.ivy.process.program.exec.ProgramContext;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletResponse;

public class RtfExpander {

	private final ProgramContext context;

	public RtfExpander(ProgramContext context) {
		this.context = context;
	}

	// send rtf file as response to the web browser
	public void sendExpandedRtfFile(java.io.File file, Object in)
			throws IOException {
		if (file == null) {
			Ivy.log().error("Rtf template file is null");
			return;
		}

		String str = new String(Files.readAllBytes(file.toPath()));
		String expandedStr = expand(str, in);

		// program is executed in a dedicated thread, no access to FacesContext ....
		// unless we map in our own terms unto a shared object: here I just us the
		// dataclass for that sake.
		FacesContext facesContext = context.script().executeExpression("in.fc", FacesContext.class)
				.orElseThrow();

		// nice solution: would be to map from the Agent editor input fields.
		// however, doesn't work since while executing theses inputs we're already too
		// late.
		// the faces context is no longer accessible.
		// context.script()
		// .executeExpression(context.config().get("faces"), FacesContext.class)
		// .orElseThrow();
		HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
		response.reset();
		response.setHeader(CONTENT_TYPE, TXT_AND_RTF_TYPE);
		response.addHeader(CONTENT_DISPOSITION, ATTACHMENT_AND_FILENAME.concat(file.getName()));
		response.setContentLength(expandedStr.length());
		OutputStream responseOutputStream = response.getOutputStream();
		responseOutputStream.write(expandedStr.getBytes());
		responseOutputStream.flush();
		responseOutputStream.close();
		facesContext.responseComplete();
	}

	private String expand(String template, Object in) {
		return context.script()
				// .variable("in", in)
				.expandMacro(template);
	}

	// public static String expand(String text, Object in) throws
	// IvyScriptParserException, IvyScriptException {
	// var request = Ivy.request();
	// if (request == null) {
	// throw new NullPointerException("Request is null.");
	// }
	// IEmbeddedScriptExpander macroExpander =
	// EmbeddedScriptExpanderFactory.createExpander();
	// IIvyScriptContext context = request.getContext(null);
	// IIvyScriptEngine engine = request.getScriptEngine();
	// IIvyClass<?> data = engine.getClassRepository().getIvyClassOf(in);
	// context.declareVariable("in", data);
	// context.setObject(IvyScriptProcessVariables.IN.getVariableName(), in);

	// return macroExpander.expandEmbeddedScripts(text, context, engine, 50);
	// }
}
