package xl.decompile;

import java.util.Set;
import xl.output.OutputWriter;

public class BuiltInCallExpression extends Expression {
  private final String s;
  private final Expression[] t;
  private final String u;

  public BuiltInCallExpression(String var1, Expression... expressions) {
    this(var1, null, expressions);
  }

  public BuiltInCallExpression(String var1, String var2, Expression... expressions) {
    super(13);
    this.s = var1;
    this.u = var2;
    this.t = expressions;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    if (this.u != null) {
      writer.writeText(this.u);
      writer.writeText(new String(" "));
    }

    writer.writeText(this.s);
    writer.writeText(new String("("));
    int var3 = 0;
    {
      while (var3 < this.t.length) {
        if (var3 > 0) {
          writer.writeText(new String(", "));
        } else {
        }

        this.t[var3].a(decompiler, writer);
        var3++;
      }

      writer.writeText(new String(")"));
    }
  }

  @Override
  public int b() {
    return -1;
  }

  @Override
  public void a(Decompiler decompiler, Set var2) {
    Expression[] expressions = this.t;
    int elementCount = expressions.length;
    int var5 = 0;

    while (var5 < elementCount) {
      Expression expression = expressions[var5];
      expression.a(decompiler, var2);
      var5++;
    }
  }
}
