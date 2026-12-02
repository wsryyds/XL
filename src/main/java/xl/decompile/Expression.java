package xl.decompile;

import java.util.List;
import java.util.Set;
import xl.bytecode.LuaNil;
import xl.bytecode.LuaString;
import xl.bytecode.SizeT;
import xl.output.OutputWriter;

public abstract class Expression {
  public static final int a = 1;
  public static final int b = 2;
  public static final int c = 3;
  public static final int d = 4;
  public static final int e = 5;
  public static final int f = 6;
  public static final int g = 7;
  public static final int h = 8;
  public static final int i = 9;
  public static final int j = 10;
  public static final int k = 11;
  public static final int l = 12;
  public static final int m = 13;
  public static final int n = 0;
  public static final int o = 1;
  public static final int p = 2;
  public static final Expression q = new ConstantExpression(new LuaConstant(LuaNil.a), -1);
  private static final String s = "--[[xl:GGLua位运算降级]]";
  public final int r;

  public static Expression a(Expression expression, Expression expression2) {
    if (expression.k()) {
      if (expression2.k()) {
        String var2 = expression.m() + expression2.m();
        if (var2.length() <= 256) {
          LuaString luaString =
              new LuaString(new SizeT(var2.length() + 1), var2 + new String("\u0000"));
          return new ConstantExpression(new LuaConstant(luaString), -1);
        }
      } else {
      }
    } else {
    }

    return new BinaryExpression(new String(".."), expression, expression2, 8, 2);
  }

  public static BinaryExpression b(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("+"), expression, expression2, 9, 1);
  }

  public static BinaryExpression c(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("-"), expression, expression2, 9, 1);
  }

  public static BinaryExpression d(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("*"), expression, expression2, 10, 1);
  }

  public static BinaryExpression e(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("/"), expression, expression2, 10, 1);
  }

  public static BinaryExpression f(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("%"), expression, expression2, 10, 1);
  }

  public static UnaryExpression a(Expression expression) {
    return new UnaryExpression(new String("-"), expression, 11);
  }

  public static UnaryExpression b(Expression expression) {
    return new UnaryExpression(new String("not "), expression, 11);
  }

  public static UnaryExpression c(Expression expression) {
    return new UnaryExpression(new String("#"), expression, 11);
  }

  public static BinaryExpression g(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("^"), expression, expression2, 12, 2);
  }

  public static BinaryExpression h(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("//"), expression, expression2, 10, 1);
  }

  public static Expression a(Expression expression, Expression expression2, boolean var2) {
    if (var2) {
      return new BuiltInCallExpression(
          new String("math.floor"),
          new String("--[[xl:GGLua位运算降级]]"),
          new BinaryExpression(new String("/"), expression, expression2, 10, 1));
    } else {
      return h(expression, expression2);
    }
  }

  public static Expression b(Expression expression, Expression expression2, boolean var2) {
    if (var2) {
      return new BuiltInCallExpression(
          new String("bit32.band"), new String("--[[xl:GGLua位运算降级]]"), expression, expression2);
    } else {
      return i(expression, expression2);
    }
  }

  public static Expression c(Expression expression, Expression expression2, boolean var2) {
    if (var2) {
      return new BuiltInCallExpression(
          new String("bit32.bor"), new String("--[[xl:GGLua位运算降级]]"), expression, expression2);
    } else {
      return j(expression, expression2);
    }
  }

  public static Expression d(Expression expression, Expression expression2, boolean var2) {
    if (var2) {
      return new BuiltInCallExpression(
          new String("bit32.bxor"), new String("--[[xl:GGLua位运算降级]]"), expression, expression2);
    } else {
      return k(expression, expression2);
    }
  }

  public static Expression e(Expression expression, Expression expression2, boolean var2) {
    if (var2) {
      return new BuiltInCallExpression(
          new String("bit32.lshift"), new String("--[[xl:GGLua位运算降级]]"), expression, expression2);
    } else {
      return l(expression, expression2);
    }
  }

  public static Expression f(Expression expression, Expression expression2, boolean var2) {
    if (var2) {
      return new BuiltInCallExpression(
          new String("bit32.rshift"), new String("--[[xl:GGLua位运算降级]]"), expression, expression2);
    } else {
      return m(expression, expression2);
    }
  }

  public static Expression a(Expression expression, boolean var1) {
    return var1
        ? new BuiltInCallExpression(
            new String("bit32.bnot"), new String("--[[xl:GGLua位运算降级]]"), expression)
        : d(expression);
  }

  public static BinaryExpression i(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("&"), expression, expression2, 6, 1);
  }

  public static BinaryExpression j(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("|"), expression, expression2, 4, 1);
  }

  public static BinaryExpression k(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("~"), expression, expression2, 5, 1);
  }

  public static BinaryExpression l(Expression expression, Expression expression2) {
    return new BinaryExpression(new String("<<"), expression, expression2, 7, 1);
  }

  public static BinaryExpression m(Expression expression, Expression expression2) {
    return new BinaryExpression(new String(">>"), expression, expression2, 7, 1);
  }

  public static UnaryExpression d(Expression expression) {
    return new UnaryExpression(new String("~"), expression, 11);
  }

  public static void a(
      Decompiler decompiler, OutputWriter writer, List var2, boolean var3, boolean var4) {
    int size = var2.size();
    int var6 = 1;

    for (Expression expression : (Iterable<Expression>) (Iterable<?>) (var2)) {
      boolean var9 = var6 == size;
      if (expression.r()) {
        var9 = true;
      }

      if (var9) {
        if (var4) {
          expression.c(decompiler, writer);
        } else {
          expression.a(decompiler, writer);
        }
        break;
      }

      expression.a(decompiler, writer);
      writer.writeText(new String(","));
      if (var3) {
        writer.newline();
      } else {
        writer.writeText(new String(" "));
      }

      var6++;
    }
  }

  public Expression(int var1) {
    this.r = var1;
  }

  protected static void a(
      Decompiler decompiler, OutputWriter writer, String var2, Expression expression) {
    writer.writeText(var2);
    expression.a(decompiler, writer);
  }

  protected static void a(
      Decompiler decompiler,
      OutputWriter writer,
      String var2,
      Expression expression,
      Expression expression2) {
    expression.a(decompiler, writer);
    writer.writeText(new String(" "));
    writer.writeText(var2);
    writer.writeText(new String(" "));
    expression2.a(decompiler, writer);
  }

  public abstract void a(Decompiler var1, OutputWriter var2);

  public void b(Decompiler decompiler, OutputWriter writer) {
    this.a(decompiler, writer);
  }

  public void c(Decompiler decompiler, OutputWriter writer) {
    this.a(decompiler, writer);
  }

  public abstract int b();

  public boolean c() {
    return false;
  }

  public boolean b_() {
    return false;
  }

  public boolean c_() {
    return false;
  }

  public boolean d_() {
    return false;
  }

  public boolean a() {
    return false;
  }

  public boolean a(int var1) {
    throw new IllegalStateException();
  }

  public boolean h() {
    return false;
  }

  public boolean i() {
    return false;
  }

  public int j() {
    throw new IllegalStateException();
  }

  public boolean k() {
    return false;
  }

  public boolean l() {
    return false;
  }

  public boolean o() {
    return false;
  }

  public int g() {
    throw new IllegalStateException();
  }

  public void a(Decompiler decompiler, OutputWriter writer, AssignmentTarget target) {
    throw new IllegalStateException();
  }

  public String m() {
    throw new IllegalStateException();
  }

  public boolean p() {
    return false;
  }

  public boolean q() {
    throw new IllegalStateException();
  }

  public void a(TableEntry tableEntry) {
    throw new IllegalStateException();
  }

  public boolean r() {
    return false;
  }

  public boolean s() {
    return false;
  }

  public Expression t() {
    throw new IllegalStateException();
  }

  public String u() {
    throw new IllegalStateException();
  }

  public boolean n() {
    return false;
  }

  public boolean a(Decompiler decompiler) {
    return false;
  }

  public void a(Set var1) {}

  public void a(Decompiler decompiler, Set var2) {}
}
