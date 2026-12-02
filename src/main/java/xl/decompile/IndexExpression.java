package xl.decompile;

import java.util.Set;
import xl.output.OutputWriter;

public class IndexExpression extends Expression {
  private final Expression s;
  private final Expression t;

  public IndexExpression(Expression expression, Expression expression2) {
    super(13);
    this.s = expression;
    this.t = expression2;
  }

  @Override
  public int b() {
    return Math.max(this.s.b(), this.t.b());
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    boolean var3 = this.s.a(decompiler) && this.t.l();
    if (!var3) {
      if (this.s.a()) {
        writer.writeText(new String("("));
        this.s.a(decompiler, writer);
        writer.writeText(new String(")"));
      } else {
        this.s.a(decompiler, writer);
      }
    }

    if (this.t.l()) {
      if (!var3) {
        writer.writeText(new String("."));
      }

      writer.writeText(this.t.m());
    } else {
      writer.writeText(new String("["));
      this.t.b(decompiler, writer);
      writer.writeText(new String("]"));
    }
  }

  @Override
  public boolean o() {
    return this.t.l() && this.s.o();
  }

  @Override
  public boolean s() {
    return this.t.l();
  }

  @Override
  public boolean c() {
    return this.s.a() || this.s.c();
  }

  @Override
  public Expression t() {
    return this.s;
  }

  public Expression v() {
    return this.t;
  }

  @Override
  public String u() {
    return this.t.m();
  }

  @Override
  public void a(Set var1) {
    this.s.a(var1);
    this.t.a(var1);
  }

  @Override
  public void a(Decompiler decompiler, Set var2) {
    if (decompiler != null) {
      if (this.s instanceof IndexExpression) {
        IndexExpression indexExpression = (IndexExpression) this.s;
        if (indexExpression.s.a(decompiler)) {
          if (indexExpression.t.l()) {
            var2.add(indexExpression.t.m());
          } else {
          }
        } else {
        }
      } else {
      }
    }

    this.s.a(decompiler, var2);
    this.t.a(decompiler, var2);
  }
}
