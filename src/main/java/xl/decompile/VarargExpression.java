package xl.decompile;

import xl.output.OutputWriter;

public class VarargExpression extends Expression {
  private final int s;
  private final boolean t;

  public VarargExpression(int var1, boolean var2) {
    super(13);
    this.s = var1;
    this.t = var2;
  }

  @Override
  public int b() {
    return -1;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(this.t ? new String("...") : new String("(...)"));
  }

  @Override
  public void c(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(this.t ? new String("...") : new String("(...)"));
  }

  @Override
  public boolean r() {
    return this.t;
  }
}
