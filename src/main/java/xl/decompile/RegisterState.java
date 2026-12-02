package xl.decompile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RegisterState {
  public final int a;
  public final int b;
  private final LocalDeclaration[][] c;
  private final FunctionConstants d;
  private final Expression[][] e;
  private final int[][] f;
  private final boolean g;
  private boolean[] h;
  private static final int i = 0;
  private static final int j = 1;
  private static final int k = 2;
  private static final int l = 3;
  private final int[] m;
  private final Expression[] n;
  private int[] o;
  private int p;
  private boolean[] q;
  private boolean[][] r;
  private boolean[] s;
  private final List t = new ArrayList();
  private final List u = new ArrayList();

  public RegisterState(
      int var1,
      int var2,
      LocalDeclaration[] localDeclarations,
      FunctionConstants constants,
      boolean var5) {
    this.a = var1;
    this.b = var2;
    this.c = new LocalDeclaration[var1][var2 + 1];

    for (int index = 0; index < localDeclarations.length; index++) {
      LocalDeclaration declaration = localDeclarations[index];
      int var8;
      if (declaration.f >= 0) {
        var8 = declaration.f;
      } else {
        var8 = 0;

        while (this.c[var8][declaration.startPc] != null) {
          var8++;
        }
      }

      declaration.register = var8;

      for (int var9 = declaration.startPc; var9 <= declaration.endPc; var9++) {
        this.c[var8][var9] = declaration;
      }
    }

    this.e = new Expression[var1][var2 + 1];

    for (int var10 = 0; var10 < var1; var10++) {
      this.e[var10][0] = Expression.q;
    }

    this.f = new int[var1][var2 + 1];
    this.r = new boolean[var1][var2 + 1];
    this.h = new boolean[var2 + 1];
    Arrays.fill(this.h, false);
    this.m = new int[var1];
    this.n = new Expression[var1];
    this.d = constants;
    this.g = var5;
  }

  public boolean a(int var1, int var2) {
    return this.b(var1, var2) && !this.c[var1][var2].h;
  }

  public boolean b(int var1, int var2) {
    return var1 < 0 ? false : this.c[var1][var2] != null;
  }

  public boolean c(int var1, int var2) {
    LocalDeclaration declaration = this.c[var1][var2];
    return declaration != null && declaration.startPc == var2 && !declaration.h;
  }

  public List a(int var1) {
    ArrayList var2 = new ArrayList(this.a);
    int var3 = 0;

    while (true) {
      if (var3 >= this.a) {
        return var2;
      }

      if (this.c(var3, var1)) {
        var2.add(this.d(var3, var1));
      } else {
      }

      var3++;
    }
  }

  public LocalDeclaration d(int registerIndex, int instructionPc) {
    return this.c[registerIndex][instructionPc];
  }

  public void a(int[] var1) {
    this.o = var1;
  }

  public void b(int var1) {
    this.p = var1;
  }

  public void a(boolean[] var1) {
    this.q = var1;
  }

  public void c(int var1) {
    if (this.s == null) {
      this.s = new boolean[this.b + 2];
    }

    if (var1 >= 1) {
      if (var1 < this.s.length) {
        this.s[var1] = true;
      } else {
      }
    } else {
    }
  }

  public int e(int registerIndex, int instructionPc) {
    if (registerIndex >= 0) {
      if (registerIndex < this.a) {
        int var3 = Math.min(instructionPc, this.b);

        while (var3 >= 1) {
          if (this.f[registerIndex][var3] == var3) {
            return var3;
          }

          var3--;
        }

        return 0;
      }
    } else {
    }

    return 0;
  }

  private boolean e(int var1) {
    if (!this.g) {
      return false;
    }

    if (this.m[var1] == 2) {
      return true;
    }

    if (this.m[var1] != 0) {
      return false;
    }

    if (this.o != null && this.o[var1] != 1) {
      this.m[var1] = 3;
      return false;
    }

    this.m[var1] = 1;

    try {
      int var2 = 0;
      Expression expression = null;

      for (int index = 1; index <= this.b; index++) {
        if (this.f[var1][index] == index) {
          Expression expression2 = this.e[var1][index];
          if (expression2 == null) {
            this.m[var1] = 3;
            return false;
          }

          if (expression2.d_()) {
            if (expression2.k() && expression2.m().length() > 256) {
              this.m[var1] = 3;
              return false;
            }
          } else if (!(expression2 instanceof LocalVariableExpression)
              && !(expression2 instanceof NamedReferenceExpression)) {
            this.m[var1] = 3;
            return false;
          }

          var2++;
          expression = expression2;
        }
      }

      if (var2 == 0) {
        if (var1 < this.p && this.c[var1][1] != null) {
          LocalDeclaration declaration = this.c[var1][1];
          if (!declaration.h && !declaration.i && !declaration.g) {
            this.n[var1] = new LocalVariableExpression(declaration);
            this.m[var1] = 2;
            return true;
          }
        }

        return false;
      } else {
        if (var2 > 1) {
          this.m[var1] = 3;
          return false;
        }

        Expression expression3;
        if (expression instanceof LocalVariableExpression) {
          LocalDeclaration declaration2 = ((LocalVariableExpression) expression).v();
          byte var6 = -1;
          if (declaration2 != null) {
            var6 = (byte) (declaration2.f >= 0 ? declaration2.f : declaration2.register);
          }

          if (var6 < 0 || var6 >= this.a || !this.e(var6)) {
            this.m[var1] = 3;
            return false;
          }

          expression3 = this.n[var6];
        } else {
          expression3 = expression;
        }

        this.n[var1] = expression3;
        this.m[var1] = 2;
        return true;
      }
    } finally {
      if (this.m[var1] == 1) {
        this.m[var1] = 0;
      }
    }
  }

  public boolean f(int registerIndex, int instructionPc) {
    if (!this.b(registerIndex, instructionPc)) {
      return false;
    } else {
      LocalDeclaration declaration = this.c[registerIndex][instructionPc];
      if (declaration == null || declaration.h || declaration.i || declaration.g) {
        return false;
      } else {
        return this.c(registerIndex, instructionPc)
            ? false
            : this.e(registerIndex) || this.r[registerIndex][instructionPc];
      }
    }
  }

  public void a() {
    if (!this.g) {
    } else {
      int var1 = 0;

      while (true) {
        if (var1 >= this.a) {
          return;
        }

        if (!this.e(var1)) {
        } else {
          int var2 = 1;

          while (true) {
            if (var2 > this.b) {
              break;
            }

            if (this.f[var1][var2] == var2) {
              LocalDeclaration declaration = this.c[var1][var2];
              if (declaration != null) {
                if (!declaration.h) {
                  if (!declaration.i) {
                    if (!declaration.g) {
                      if (declaration.e == null) {
                        declaration.e = this.n[var1];
                      }
                    } else {
                    }
                  } else {
                  }
                } else {
                }
              }
              break;
            }

            var2++;
          }
        }

        var1++;
      }
    }
  }

  public Expression g(int registerIndex, int instructionPc) {
    if (this.b(registerIndex, instructionPc - 1)) {
      if (this.r[registerIndex][instructionPc - 1]) {
        return this.e[registerIndex][instructionPc - 1];
      }

      LocalDeclaration declaration = this.d(registerIndex, instructionPc - 1);
      if (declaration != null) {
        if (!declaration.h) {
          if (!declaration.i) {
            if (!declaration.g) {
              if (this.e(registerIndex)) {
                return this.n[registerIndex];
              }
            } else {
            }
          } else {
          }
        } else {
        }
      }

      return new LocalVariableExpression(declaration);
    } else {
      return this.e[registerIndex][instructionPc - 1];
    }
  }

  public void d(int var1) {
    this.h[var1] = true;
    int var2 = 0;
    {
      while (true) {
        if (var2 >= this.a) {
          return;
        }

        this.e[var2][var1] = this.e[var2][var1 - 1];
        this.f[var2][var1] = this.f[var2][var1 - 1];
        this.r[var2][var1] = this.r[var2][var1 - 1];
        var2++;
      }
    }
  }

  public Expression h(int registerIndex, int instructionPc) {
    return this.d.a(registerIndex)
        ? this.d.d(this.d.b(registerIndex))
        : this.g(registerIndex, instructionPc);
  }

  public Expression i(int registerIndex, int instructionPc) {
    return this.e[registerIndex][instructionPc - 1];
  }

  public int j(int registerIndex, int instructionPc) {
    return this.f[registerIndex][instructionPc];
  }

  public void a(int registerIndex, int instructionPc, Expression expression) {
    this.e[registerIndex][instructionPc] = expression;
    this.f[registerIndex][instructionPc] = instructionPc;
    this.r[registerIndex][instructionPc] =
        this.s != null && this.s[instructionPc] || this.q != null && this.q[instructionPc];
  }

  public AssignmentTarget k(int registerIndex, int instructionPc) {
    if (!this.b(registerIndex, instructionPc)) {
      throw new IllegalStateException(
          new String("寄存器 ")
              + registerIndex
              + new String(" 在第 ")
              + instructionPc
              + new String(" 行不存在声明"));
    } else {
      return new LocalTarget(this.c[registerIndex][instructionPc]);
    }
  }

  public void a(int var1, int var2, int var3) {
    LocalDeclaration declaration = this.d(var1, var2);
    if (System.getenv(new String("XL_VF_DEBUG")) != null) {
      System.err.printf(
          new String("[FLV] setInternal reg=%d [%d,%d] decl=%s@%d [%d,%d] forLoop=%b%n"),
          var1,
          var2,
          var3,
          declaration == null ? new String("null") : declaration.name,
          declaration == null ? -1 : declaration.register,
          declaration == null ? -1 : declaration.startPc,
          declaration == null ? -1 : declaration.endPc,
          declaration != null && declaration.h);
    }

    if (declaration != null
        && !declaration.h
        && declaration.endPc <= var3
        && declaration.startPc >= var2 - 4) {
      declaration.h = true;
    } else {
      if (declaration == null) {
        declaration = new LocalDeclaration(new String("_FOR_"), var2, var3);
        declaration.register = var1;
        this.a(declaration, var1, var2, var3);
        declaration.h = true;
      } else if (declaration.startPc >= var2 && declaration.endPc <= var3) {
        declaration.h = true;
      } else {
        LocalDeclaration declaration2 = new LocalDeclaration(new String("_FOR_"), var2, var3);
        declaration2.register = var1;
        declaration2.h = true;
        this.a(declaration2, var1, var2, var3);
      }
    }
  }

  public void l(int var1, int var2) {
    LocalDeclaration declaration = this.d(var1, var2);
    if (declaration != null) {
      if (!declaration.h) {
        if (declaration.endPc <= var2) {
          if (declaration.endPc > var2 - 4) {
            declaration.h = true;
          } else {
          }
        } else {
        }
      } else {
      }
    }
  }

  public void b(int var1, int var2, int var3) {
    LocalDeclaration declaration = this.d(var1, var2);
    if (declaration == null) {
      declaration = new LocalDeclaration(new String("_FORV_") + var1 + new String("_"), var2, var3);
      declaration.register = var1;
      this.a(declaration, var1, var2, var3);
      declaration.i = true;
      this.t.add(declaration);
      this.u.add(new int[] {var2, var3});
    } else {
      if (declaration.startPc >= var2) {
        if (declaration.endPc <= var3) {
          declaration.i = true;

          return;
        }
      } else {
      }

      LocalDeclaration declaration2 =
          new LocalDeclaration(new String("_FORV_") + var1 + new String("_"), var2, var3);
      declaration2.register = var1;
      declaration2.i = true;
      this.a(declaration2, var1, var2, var3);
      this.t.add(declaration2);
      this.u.add(new int[] {var2, var3});
    }
  }

  public void b() {
    int size = this.t.size();
    int var2 = 0;

    while (true) {
      if (var2 >= size) {
        this.t.clear();
        this.u.clear();
        return;
      }

      LocalDeclaration declaration = (LocalDeclaration) this.t.get(var2);
      int[] var4 = (int[]) this.u.get(var2);
      int var5 = 0;
      int var6 = 0;

      while (var6 < size) {
        if (var6 == var2) {
        } else {
          int[] var7 = (int[]) this.u.get(var6);
          if (var7[0] <= var4[0]) {
            label57:
            if (var7[1] >= var4[1]) {
              if (var7[0] >= var4[0]) {
                if (var7[1] <= var4[1]) {
                  break label57;
                }
              } else {
              }

              var5++;
            } else {
            }
          } else {
          }
        }

        var6++;
      }

      declaration.name = this.c(var5, var4[0], var4[1]);
      var2++;
    }
  }

  private String c(int var1, int var2, int var3) {
    String var4 = new String("ijklmnopqrstuvwxyza");
    int var5 = var1;

    while (true) {
      String var6 = var4.substring(var5 % var4.length(), var5 % var4.length() + 1);
      int length = var5 / var4.length();
      if (length > 0) {
        var6 = var6 + (length + 1);
      } else {
      }

      if (!this.a(var6, var2, var3)) {
        return var6;
      }

      var5++;
    }
  }

  private boolean a(String var1, int var2, int var3) {
    if (var2 < 0) {
      var2 = 0;
    } else {
    }

    if (var3 > this.b) {
      var3 = this.b;
    } else {
    }

    int var4 = 0;

    while (var4 < this.a) {
      int var5 = var2;

      while (var5 <= var3) {
        LocalDeclaration declaration = this.c[var4][var5];
        if (declaration != null) {
          if (declaration.name.equals(var1)) {
            return true;
          }
        }

        var5++;
      }

      var4++;
    }

    return false;
  }

  private void a(LocalDeclaration declaration, int var2, int var3, int var4) {
    for (int index = var3; index <= var4; index++) {
      this.c[var2][index] = declaration;
    }
  }
}
