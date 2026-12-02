package xl.decompile;

import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaVersion;

public class FunctionConstants {
  private LuaConstant[] c;
  private final int d;
  private final int[] e;
  private boolean[] f;
  public static final int a = 1000;
  public static final int b = 5;
  private static volatile boolean g = false;

  public static void a(boolean var0) {
    g = var0;
  }

  public FunctionConstants(LuaPrototype prototype) {
    this.c = new LuaConstant[prototype.constants.length];

    for (int index = 0; index < this.c.length; index++) {
      this.c[index] = new LuaConstant(prototype.constants[index]);
    }

    this.e = new int[this.c.length];
    this.f = new boolean[this.c.length];
    if (prototype.chunk.version == LuaVersion.LUA_50) {
      this.d = 250;
    } else {
      this.d = 256;
    }
  }

  public boolean a(int var1) {
    return var1 >= this.d;
  }

  public int b(int var1) {
    return var1 - this.d;
  }

  public String c(int var1) {
    return this.c[var1].h();
  }

  public ConstantExpression d(int var1) {
    if (var1 >= 0) {
      if (var1 < this.e.length) {
        this.e[var1]++;
      } else {
      }
    } else {
    }

    return new ConstantExpression(this.c[var1], var1);
  }

  public LuaConstant e(int var1) {
    return this.c[var1];
  }

  public int a() {
    return this.c.length;
  }

  public void b() {
    int var1 = 0;
    int var2 = 0;

    for (int index = 0; index < this.c.length; index++) {
      boolean var4 = this.c[index].f() && this.c[index].h().length() > 1000;
      if (var4) {
        var1++;
      }

      this.f[index] = var4 && this.e[index] > 5;
      if (this.f[index]) {
        var2++;
      }
    }

    if (g && var1 > 0) {
      System.err.println(
          new String("[xl:调试] 巨型常量扫描: 扫描到 ")
              + var1
              + new String(" 个候选常量(长度>")
              + 1000
              + new String(")，提升 ")
              + var2
              + new String(" 个(引用>")
              + 5
              + new String(")"));

      for (int var5 = 0; var5 < this.c.length; var5++) {
        if (this.c[var5].f() && this.c[var5].h().length() > 1000) {
          System.err.println(
              new String("[xl:调试]   k[")
                  + var5
                  + new String("] 长度=")
                  + this.c[var5].h().length()
                  + new String(", 引用=")
                  + this.e[var5]
                  + new String(" -> ")
                  + (this.f[var5] ? new String("已提升为 ") + g(var5) : new String("未提升(引用不足)")));
        }
      }
    }
  }

  public boolean f(int var1) {
    return var1 >= 0 && var1 < this.f.length && this.f[var1];
  }

  public static String g(int var0) {
    return new String("XLCONST_") + var0;
  }

  public UpvalueExpression h(int var1) {
    return new UpvalueExpression(this.c(var1), var1);
  }
}
