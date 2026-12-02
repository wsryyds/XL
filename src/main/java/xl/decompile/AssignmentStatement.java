package xl.decompile;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import xl.output.OutputWriter;

public class AssignmentStatement extends Statement {
  private final ArrayList a = new ArrayList(5);
  private final ArrayList b = new ArrayList(5);
  private boolean c = true;
  private boolean d = false;
  private int e = 0;

  public AssignmentStatement() {}

  @Override
  public boolean a_() {
    return ((AssignmentTarget) this.a.get(0)).b();
  }

  public AssignmentTarget b() {
    return (AssignmentTarget) this.a.get(0);
  }

  public Expression c() {
    return (Expression) this.b.get(0);
  }

  public boolean a(LocalDeclaration declaration) {
    Iterator iterator = this.a.iterator();

    while (iterator.hasNext()) {
      AssignmentTarget target = (AssignmentTarget) iterator.next();
      if (target.a(declaration)) {
        return true;
      }
    }

    return false;
  }

  public int d() {
    return this.a.size();
  }

  public AssignmentStatement(AssignmentTarget target, Expression expression) {
    this.a.add(target);
    this.b.add(expression);
    this.c = this.c && expression.b_();
  }

  public void a(AssignmentTarget target, Expression expression) {
    this.a.add(0, target);
    this.b.add(0, expression);
    this.c = this.c && expression.b_();
  }

  public void b(AssignmentTarget target, Expression expression) {
    if (this.a.contains(target)) {
      int offset = this.a.indexOf(target);
      this.a.remove(offset);
      expression = (Expression) this.b.remove(offset);
    }

    this.a.add(target);
    this.b.add(expression);
    this.c = this.c && expression.b_();
  }

  public boolean a(List var1) {
    if (var1.size() != this.a.size()) {
      return false;
    }

    Iterator iterator = this.a.iterator();

    while (iterator.hasNext()) {
      AssignmentTarget target = (AssignmentTarget) iterator.next();
      boolean var4 = false;
      Iterator var5 = var1.iterator();

      while (true) {
        if (var5.hasNext()) {
          LocalDeclaration declaration = (LocalDeclaration) var5.next();
          if (!target.a(declaration)) {
            continue;
          }

          var4 = true;
        } else {
        }

        if (!var4) {
          return false;
        }

        break;
      }
    }

    return true;
  }

  public void a(int var1) {
    this.d = true;
    this.e = var1;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    if (this.a.isEmpty()) {
    } else {
      if (this.d) {
        writer.writeText(new String("local "));
      } else {
      }

      boolean var3 = false;
      if (this.a.size() == 1) {
        if (this.b.size() == 1) {
          if (((Expression) this.b.get(0)).c_()) {
            if (((AssignmentTarget) this.a.get(0)).a()) {
              Expression expression;
              label124:
              {
                expression = (Expression) this.b.get(0);
                if (this.d) {
                  if (this.e < expression.g()) {
                    break label124;
                  }
                } else {
                }

                var3 = true;
              }

              if (((AssignmentTarget) this.a.get(0)).c()) {
                if (expression.a(((AssignmentTarget) this.a.get(0)).d())) {
                  var3 = true;
                } else {
                }
              } else {
              }
            } else {
            }
          } else {
          }
        } else {
        }
      } else {
      }

      label94:
      if (!var3) {
        ((AssignmentTarget) this.a.get(0)).a(decompiler, writer);
        int var6 = 1;

        while (var6 < this.a.size()) {
          writer.writeText(new String(", "));
          ((AssignmentTarget) this.a.get(var6)).a(decompiler, writer);
          var6++;
        }

        if (this.d) {
          if (this.c) {
            break label94;
          }
        } else {
        }

        writer.writeText(new String(" = "));
        String var7 = this.a(decompiler);
        if (var7 != null) {
          writer.writeText(new String("_ENV."));
          writer.writeText(OutputWriter.a(var7));
        } else {
          Expression.a(decompiler, writer, this.b, false, false);
        }
      } else {
        ((Expression) this.b.get(0)).a(decompiler, writer, (AssignmentTarget) this.a.get(0));
      }

      if (this.g != null) {
        writer.writeText(new String(" -- "));
        writer.writeText(this.g);
        {
        }
      }
    }
  }

  public AssignmentTarget b(int var1) {
    return (AssignmentTarget) this.a.get(var1);
  }

  public Expression c(int var1) {
    return (Expression) this.b.get(var1);
  }

  public void d(int var1) {
    this.a.remove(var1);
    this.b.remove(var1);
    this.c = this.a.isEmpty();

    for (Expression expression : (Iterable<Expression>) (Iterable<?>) (this.b)) {
      this.c = this.c && expression.b_();
    }
  }

  private String a(Decompiler decompiler) {
    if (!this.d || this.a.size() != 1 || this.b.size() != 1) {
      return null;
    }

    if (!(this.a.get(0) instanceof LocalTarget)) {
      return null;
    }

    LocalTarget var2 = (LocalTarget) this.a.get(0);
    Expression expression = (Expression) this.b.get(0);
    String var4 = null;
    if (expression instanceof UpvalueExpression) {
      var4 = ((UpvalueExpression) expression).v();
    } else if (expression instanceof IndexExpression) {
      IndexExpression indexExpression = (IndexExpression) expression;
      if (indexExpression.t().a(decompiler) && indexExpression.v().l()) {
        var4 = indexExpression.v().m();
      }
    }

    if (var4 != null && var4.equals(var2.a.name)) {
      try {
        if (!decompiler.luaVersion().a(new String("_ENV"))) {
          return null;
        }
      } catch (Exception error) {
        return null;
      }

      return var2.a.name;
    } else {
      return null;
    }
  }
}
