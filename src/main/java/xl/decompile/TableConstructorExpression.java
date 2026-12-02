package xl.decompile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import xl.output.OutputWriter;

public class TableConstructorExpression extends Expression {
  private ArrayList s;
  private boolean t = true;
  private boolean u = true;
  private int v = 1;
  private int w;

  public TableConstructorExpression(int var1, int var2) {
    super(13);
    this.s = new ArrayList(var1 + var2);
    this.w = var1 + var2;
  }

  @Override
  public int b() {
    int var1 = -1;
    Iterator iterator = this.s.iterator();

    while (iterator.hasNext()) {
      TableEntry tableEntry = (TableEntry) iterator.next();
      var1 = Math.max(tableEntry.a.b(), var1);
      var1 = Math.max(tableEntry.b.b(), var1);
    }

    return var1;
  }

  @Override
  public void a(Decompiler decompiler, OutputWriter writer) {
    Collections.sort(this.s);
    this.v = 1;
    if (this.s.isEmpty()) {
      writer.writeText(new String("{}"));
    } else {
      boolean var3 = this.u && this.s.size() > 5 || this.t && this.s.size() > 2 || !this.t;
      if (!var3) {
        for (TableEntry tableEntry : (Iterable<TableEntry>) (Iterable<?>) (this.s)) {
          Expression expression = tableEntry.b;
          if (!expression.n()) {
            var3 = true;
            break;
          }
        }
      }

      writer.writeText(new String("{"));
      if (var3) {
        writer.newline();
        writer.indent();
      }

      this.a(decompiler, 0, writer);
      if (!((TableEntry) this.s.get(0)).b.r()) {
        for (int index = 1; index < this.s.size(); index++) {
          writer.writeText(new String(","));
          if (var3) {
            writer.newline();
          } else {
            writer.writeText(new String(" "));
          }

          this.a(decompiler, index, writer);
          if (((TableEntry) this.s.get(index)).b.r()) {
            break;
          }
        }
      }

      if (var3) {
        writer.newline();
        writer.dedent();
      }

      writer.writeText(new String("}"));
    }
  }

  private void a(Decompiler decompiler, int var2, OutputWriter writer) {
    TableEntry tableEntry = (TableEntry) this.s.get(var2);
    Expression expression = tableEntry.a;
    Expression expression2 = tableEntry.b;
    boolean var7 = tableEntry.c;
    boolean var8 = var2 + 1 >= this.s.size() || expression2.r();
    if (var7 && expression.i() && this.v == expression.j()) {
      if (var8) {
        expression2.c(decompiler, writer);
      } else {
        expression2.a(decompiler, writer);
      }

      this.v++;
    } else if (this.t && expression.l()) {
      writer.writeText(expression.m());
      writer.writeText(new String(" = "));
      expression2.a(decompiler, writer);
    } else {
      writer.writeText(new String("["));
      expression.b(decompiler, writer);
      writer.writeText(new String("] = "));
      expression2.a(decompiler, writer);
    }
  }

  @Override
  public boolean p() {
    return true;
  }

  @Override
  public boolean a() {
    return true;
  }

  @Override
  public boolean q() {
    return this.s.size() < this.w;
  }

  @Override
  public void a(TableEntry tableEntry) {
    this.s.add(tableEntry);
    this.t = this.t && (tableEntry.c || tableEntry.a.l());
    this.u = this.u && tableEntry.c;
  }

  @Override
  public boolean n() {
    return false;
  }

  @Override
  public void a(Set var1) {
    Iterator iterator = this.s.iterator();

    while (iterator.hasNext()) {
      TableEntry tableEntry = (TableEntry) iterator.next();
      tableEntry.a.a(var1);
      tableEntry.b.a(var1);
    }
  }

  @Override
  public void a(Decompiler decompiler, Set var2) {
    Iterator iterator = this.s.iterator();

    while (iterator.hasNext()) {
      TableEntry tableEntry = (TableEntry) iterator.next();
      tableEntry.a.a(decompiler, var2);
      tableEntry.b.a(decompiler, var2);
    }
  }
}
