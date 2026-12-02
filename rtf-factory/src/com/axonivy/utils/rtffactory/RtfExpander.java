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
	public String expand(java.io.File file) throws IOException {
		if (file == null) {
			Ivy.log().error("Rtf template file is null");
			return null;
		}

		String template = new String(Files.readAllBytes(file.toPath()));
		return context.script().expandMacro(template);
	}

	public static void send(String fileName, String expandedStr, FacesContext facesContext)
			throws IOException {
		if (expandedStr == null) {
			Ivy.log().error("Expanded rtf content is null, nothing to send");
			return;
		}
		byte[] content = expandedStr.getBytes();
		HttpServletResponse response = (HttpServletResponse) facesContext.getExternalContext().getResponse();
		response.reset();
		response.setHeader(CONTENT_TYPE, TXT_AND_RTF_TYPE);
		response.addHeader(CONTENT_DISPOSITION, ATTACHMENT_AND_FILENAME.concat(fileName));
		response.setContentLength(content.length);
		OutputStream responseOutputStream = response.getOutputStream();
		responseOutputStream.write(content);
		responseOutputStream.flush();
		responseOutputStream.close();
		facesContext.responseComplete();
	}

}
