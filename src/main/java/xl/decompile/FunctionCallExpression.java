package xl.decompile;

import java.util.ArrayList;
import java.util.Set;
import xl.output.OutputWriter;

public class FunctionCallExpression extends Expression {
  private final Expression s;
  private final Expression[] t;
  private final boolean u;

  public FunctionCallExpression(Expression expression, Expression[] expressions, boolean var3) {
    super(13);
    this.s = expression;
    this.t = expressions;
    this.u = var3;
  }

  @Override
  public int b() {
    int var1 = this.s.b();
    Expression[] expressions = this.t;
    int elementCount = expressions.length;
    int var4 = 0;

    while (var4 < elementCount) {
      Expression expression = expressions[var4];
      var1 = Math.max(expression.b(), var1);
      var4++;
    }

    return var1;
  }

  @Override
  public boolean r() {
    return this.u;
  }

  @Override
  public void c(Decompiler decompiler, OutputWriter writer) {
    if (!this.u) {
      writer.writeText(new String("("));
    } else {
    }

    this.a(decompiler, writer);
    if (!this.u) {
      writer.writeText(new String(")"));
    } else {
    }
  }

  private boolean v() {
    return this.s.s() && this.t.length > 0 && this.s.t() == this.t[0];
  }

  @Override
  public boolean c() {
    if (this.v()) {
      Expression expression = this.s.t();
      return expression.a() || expression.c();
    } else {
      return this.s.a() || this.s.c();
    }
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    ArrayList var3;
    label71:
    {
      var3 = new ArrayList(this.t.length);
      if (this.v()) {
        Expression expression = this.s.t();
        if (expression.a()) {
          writer.writeText(new String("("));
          expression.a(decompiler, writer);
          writer.writeText(new String(")"));
        } else {
          expression.a(decompiler, writer);
        }

        writer.writeText(new String(":"));
        writer.writeText(this.s.u());
        int var5 = 1;
        {
          while (var5 < this.t.length) {
            var3.add(this.t[var5]);
            var5++;
          }

          break label71;
        }
      } else {
        if (this.s.a()) {
          writer.writeText(new String("("));
          this.s.a(decompiler, writer);
          writer.writeText(new String(")"));
        } else {
          this.s.a(decompiler, writer);
        }

        int var7 = 0;
        {
          while (true) {
            if (var7 >= this.t.length) {
              break label71;
            }

            var3.add(this.t[var7]);
            var7++;
          }
        }
      }
    }

    writer.writeText(new String("("));
    Expression.a(decompiler, writer, var3, false, true);
    writer.writeText(new String(")"));
  }

  @Override
  public void a(Set var1) {
    this.s.a(var1);
    Expression[] expressions = this.t;
    int elementCount = expressions.length;
    int var4 = 0;

    while (var4 < elementCount) {
      Expression expression = expressions[var4];
      expression.a(var1);
      var4++;
    }
  }

  @Override
  public void a(Decompiler decompiler, Set var2) {
    this.s.a(decompiler, var2);
    Expression[] expressions = this.t;
    int elementCount = expressions.length;
    int var5 = 0;
    {
      while (true) {
        if (var5 >= elementCount) {
          return;
        }

        Expression expression = expressions[var5];
        expression.a(decompiler, var2);
        var5++;
      }
    }
  }
}
