package xl.decompile;

public class TableEntry implements Comparable {
  public final Expression a;
  public final Expression b;
  public final boolean c;
  public final int d;

  public TableEntry(Expression expression, Expression expression2, boolean var3, int var4) {
    this.a = expression;
    this.b = expression2;
    this.c = var3;
    this.d = var4;
  }

  public int a(TableEntry tableEntry) {
    return Integer.valueOf(this.d).compareTo(tableEntry.d);
  }

  // $VF: synthetic method
  @Override
  public int compareTo(Object var1) {
    return this.a((TableEntry) var1);
  }
}
