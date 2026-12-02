package com.axonivy.utils.rtffactory;

import java.io.File;

import ch.ivyteam.ivy.process.program.ui.ProgramUiBuilder;

class RtfEditor {

  public void editor(ProgramUiBuilder ui) {
    ui.scriptField(Constants.ConfigKey.FILE.getKey()).requireType(File.class).label(Constants.ConfigKey.FILE.getLabel())
        .help(Constants.ConfigKey.FILE.getDescription()).create();
    ui.scriptField(Constants.ConfigKey.RESULT.getKey()).requireType(String.class).label(Constants.ConfigKey.RESULT.getLabel())
        .help(Constants.ConfigKey.RESULT.getDescription()).create();
  }

}
