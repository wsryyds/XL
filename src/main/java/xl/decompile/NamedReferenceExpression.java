package xl.decompile;

import xl.output.OutputWriter;

public class NamedReferenceExpression extends Expression {
  private final String s;

  public NamedReferenceExpression(String var1) {
    super(13);
    this.s = var1;
  }

  @Override
  public int b() {
    return -1;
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

  @Override
  public boolean a(Decompiler decompiler) {
    return decompiler.luaVersion().a(this.s);
  }
}
