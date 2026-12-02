package xl.decompile;

import java.util.ArrayList;
import java.util.Set;
import xl.output.OutputWriter;

public class ReturnStatement extends Statement {
  private Expression[] a;

  public ReturnStatement() {
    this.a = new Expression[0];
  }

  public ReturnStatement(Expression expression) {
    this.a = new Expression[1];
    this.a[0] = expression;
  }

  public ReturnStatement(Expression[] expressions) {
    this.a = expressions;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("do "));
    this.b(decompiler, writer);
    writer.writeText(new String(" end"));
  }

  @Override
  public void b(Decompiler decompiler, OutputWriter writer) {
    writer.writeText(new String("return"));
    if (this.a.length > 0) {
      writer.writeText(new String(" "));
      ArrayList var3 = new ArrayList(this.a.length);
      Expression[] expressions = this.a;
      int elementCount = expressions.length;
      int var6 = 0;

      while (var6 < elementCount) {
        Expression expression = expressions[var6];
        var3.add(expression);
        var6++;
      }

      Expression.a(decompiler, writer, var3, false, true);
    } else {
    }
  }

  @Override
  public void a(Set var1) {
    if (this.a != null) {
      Expression[] expressions = this.a;
      int elementCount = expressions.length;
      int var4 = 0;

      while (var4 < elementCount) {
        Expression expression = expressions[var4];
        expression.a(var1);
        var4++;
      }
    }
  }

  public void a(Decompiler decompiler, Set var2) {
    if (this.a != null) {
      Expression[] expressions = this.a;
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
}
