package xl.decompile;

import xl.bytecode.LuaBoolean;

public class BooleanCondition extends BranchCondition {
  public final int h;
  public final boolean i;

  public BooleanCondition(int var1, boolean var2, int var3, int var4, int var5) {
    super(var3, var4, var5);
    this.h = var1;
    this.i = var2;
    this.g = var1;
  }

  @Override
  public BranchCondition a() {
    return new BooleanCondition(this.h, !this.i, this.a, this.c, this.b);
  }

  @Override
  public int b() {
    return this.h;
  }

  @Override
  public Expression a(RegisterState registers) {
    return new ConstantExpression(new LuaConstant(this.i ? LuaBoolean.a : LuaBoolean.b), -1);
  }

  @Override
  public void a(Expression expression) {}

  @Override
  public String toString() {
    return new String("TrueNode[invert=")
        + this.i
        + new String(";line=")
        + this.a
        + new String(";begin=")
        + this.b
        + new String(";end=")
        + this.c
        + new String("]");
  }
}
