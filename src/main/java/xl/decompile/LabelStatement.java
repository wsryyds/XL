package xl.decompile;

import xl.output.OutputWriter;

public class LabelStatement extends Statement {
  private final int a;

  public LabelStatement(int var1) {
    this.a = var1;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("::L") + this.a + new String("::"));
  }
}
