package xl.decompile;

import java.util.Set;
import xl.output.OutputWriter;

public class BinaryExpression extends Expression {
  private final String s;
  private final Expression t;
  private final Expression u;
  private final int v;

  public BinaryExpression(
      String var1, Expression expression, Expression expression2, int var4, int var5) {
    super(var4);
    this.s = var1;
    this.t = expression;
    this.u = expression2;
    this.v = var5;
  }

  @Override
  public boolean a() {
    return !this.c();
  }

  @Override
  public int b() {
    return Math.max(this.t.b(), this.u.b());
  }

  @Override
  public boolean c() {
    return this.v() || this.t.c();
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    boolean var3 = this.v();
    boolean var4 = this.w();
    if (var3) {
      writer.writeText(new String("("));
    } else {
    }

    this.t.a(decompiler, writer);
    if (var3) {
      writer.writeText(new String(")"));
    } else {
    }

    writer.writeText(new String(" "));
    writer.writeText(this.s);
    writer.writeText(new String(" "));
    if (var4) {
      writer.writeText(new String("("));
    } else {
    }

    this.u.a(decompiler, writer);
    if (!var4) {
    } else {
      writer.writeText(new String(")"));
      {
      }
    }
  }

  private boolean v() {
    return this.r > this.t.r || this.r == this.t.r && this.v == 2;
  }

  private boolean w() {
    return this.r > this.u.r || this.r == this.u.r && this.v == 1;
  }

  public String d() {
    return this.s;
  }

  public Expression e() {
    return this.t;
  }

  public Expression f() {
    return this.u;
  }

  @Override
  public void a(Set var1) {
    this.t.a(var1);
    this.u.a(var1);
  }

  @Override
  public void a(Decompiler decompiler, Set var2) {
    this.t.a(decompiler, var2);
    this.u.a(decompiler, var2);
  }
}
