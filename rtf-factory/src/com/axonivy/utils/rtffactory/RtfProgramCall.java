package com.axonivy.utils.rtffactory;

import java.io.File;
import java.io.IOException;

import ch.ivyteam.ivy.environment.Ivy;
import ch.ivyteam.ivy.process.program.activity.AbortableExecution;
import ch.ivyteam.ivy.process.program.activity.ProgramExecutor;
import ch.ivyteam.ivy.process.program.exec.ProgramContext;
import ch.ivyteam.ivy.process.program.ui.ProgramEditorUi;
import ch.ivyteam.ivy.process.program.ui.ProgramUiBuilder;

public class RtfProgramCall implements ProgramExecutor, ProgramEditorUi {
  @Override
  public AbortableExecution newExecution() {
    return new AbortableExecution() {
      @Override
      public void execute(ProgramContext context) {
        RtfExpander rtfExpander = new RtfExpander(context);
        try {
          File file = context.script().executeExpression(context.config().get("file"), File.class).orElse(null);
          String expandedStr = rtfExpander.expand(file);
          String assignExpression = context.config().get("document") + "=expanded;";
          context.script().variable("expanded", expandedStr)
              .executeScript(assignExpression);

        } catch (IOException ex) {
          Ivy.log().error(ex.getMessage());
        }
      }
    };
  }

  @Override
  public void editor(ProgramUiBuilder ui) {
    new RtfEditor().editor(ui);
  }
}
