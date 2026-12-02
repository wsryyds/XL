package xl.decompile;

import xl.output.OutputWriter;

public class GotoStatement extends Statement {
  private final int a;

  public GotoStatement(int var1) {
    this.a = var1;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("goto L") + this.a);
  }
}
