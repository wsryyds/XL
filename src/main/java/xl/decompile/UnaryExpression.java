package xl.decompile;

import java.util.Set;
import xl.output.OutputWriter;

public class UnaryExpression extends Expression {
  private final String s;
  private final Expression t;

  public UnaryExpression(String var1, Expression expression, int var3) {
    super(var3);
    this.s = var1;
    this.t = expression;
  }

  @Override
  public boolean a() {
    return true;
  }

  @Override
  public int b() {
    return this.t.b();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(this.s);
    if (this.r > this.t.r) {
      writer.writeText(new String("("));
    } else {
    }

    this.t.a(decompiler, writer);
    if (this.r > this.t.r) {
      writer.writeText(new String(")"));
    } else {
    }
  }

  @Override
  public void a(Set var1) {
    this.t.a(var1);
  }

  @Override
  public void a(Decompiler decompiler, Set var2) {
    this.t.a(decompiler, var2);
  }
}
