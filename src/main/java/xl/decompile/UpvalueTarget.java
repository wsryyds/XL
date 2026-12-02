package xl.decompile;

import xl.output.OutputWriter;

public class UpvalueTarget extends AssignmentTarget {
  private final String a;

  public UpvalueTarget(String var1) {
    this.a = var1;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(OutputWriter.a(this.a));
  }

  @Override
  public void b(Decompiler decompiler, OutputWriter writer) {
    throw new IllegalStateException();
  }
}
