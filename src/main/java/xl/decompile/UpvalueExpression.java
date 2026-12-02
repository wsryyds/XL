package xl.decompile;

import xl.output.OutputWriter;

public class UpvalueExpression extends Expression {
  private final String s;
  private final int t;

  public UpvalueExpression(String var1, int var2) {
    super(13);
    this.s = var1;
    this.t = var2;
  }

  public String v() {
    return this.s;
  }

  @Override
  public int b() {
    return this.t;
  }

  @Override
  public boolean o() {
    return true;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(OutputWriter.a(this.s));
  }

  @Override
  public boolean n() {
    return true;
  }
}
