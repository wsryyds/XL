package xl.decompile;

import xl.output.OutputWriter;

public class TableTarget extends AssignmentTarget {
  private final Expression a;
  private final Expression b;

  public TableTarget(Expression expression, Expression expression2) {
    this.a = expression;
    this.b = expression2;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    new IndexExpression(this.a, this.b).a(decompiler, writer);
  }

  @Override
  public void b(Decompiler decompiler, OutputWriter writer) {
    this.a.a(decompiler, writer);
    writer.writeText(new String(":"));
    writer.writeText(this.b.m());
  }

  @Override
  public boolean a() {
    return !this.b.l() ? false : this.a.o();
  }

  @Override
  public boolean b() {
    return this.a.a() || this.a.c();
  }
}
