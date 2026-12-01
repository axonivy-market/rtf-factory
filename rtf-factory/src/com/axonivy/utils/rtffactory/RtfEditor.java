package com.axonivy.utils.rtffactory;

import java.io.File;

import ch.ivyteam.ivy.process.program.ui.ProgramUiBuilder;

public class RtfEditor {

  public void editor(ProgramUiBuilder ui) {
    ui.scriptField(Constants.CONFIG_FILE).requireType(File.class).label("File").create();
    ui.scriptField(Constants.CONFIG_DOCUMENT).requireType(String.class).label("Expanded Doc").create();
  }

}
