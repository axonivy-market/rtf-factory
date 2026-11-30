package com.axonivy.utils.rtffactory;

import java.io.File;

import ch.ivyteam.ivy.process.program.ui.ProgramUiBuilder;

public class RtfEditor {

  public void editor(ProgramUiBuilder ui) {
    ui.scriptField("file").requireType(File.class).label("File").create();
    ui.scriptField("in").requireType(Object.class).label("Data").create();  
  }

}
