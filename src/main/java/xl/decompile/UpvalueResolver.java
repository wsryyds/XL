package xl.decompile;

import xl.bytecode.LuaPrototype;
import xl.bytecode.UpvalueInfo;

public class UpvalueResolver {
  private final UpvalueInfo[] a;
  private final LocalDeclaration[] b;

  public UpvalueResolver(LuaPrototype prototype, LocalDeclaration[] localDeclarations, int var3) {
    this.a = prototype.upvalues;
    this.b = new LocalDeclaration[prototype.upvalues.length];
    boolean var4 =
        System.getenv(new String("XL_VF_DEBUG")) != null && prototype.upvalues.length > 0;
    StringBuilder builder =
        var4
            ? new StringBuilder(
                new String("[UPS] n=") + prototype.upvalues.length + new String(" line=") + var3)
            : null;

    for (int index = 0; index < this.a.length; index++) {
      UpvalueInfo upvalue = this.a[index];
      if (upvalue.name == null || upvalue.name.isEmpty()) {
        if (!upvalue.inStack) {
          UpvalueInfo[] upvalues = prototype.parent.upvalues;
          if (upvalue.index >= 0 && upvalue.index < upvalues.length) {
            upvalue.name = upvalues[upvalue.index].name;
          }
        } else {
          if (localDeclarations != null) {
            for (LocalDeclaration declaration : localDeclarations) {
              int var12 = declaration.f >= 0 ? declaration.f : declaration.register;
              if (var12 == upvalue.index
                  && var3 >= declaration.startPc
                  && var3 < declaration.endPc) {
                upvalue.name = declaration.name;
                this.b[index] = declaration;
                break;
              }
            }
          }

          if (var4 && (upvalue.name == null || upvalue.name.isEmpty())) {
            builder
                .append(new String(" MISS(idx="))
                .append(upvalue.index)
                .append(new String(",nDecls="))
                .append(localDeclarations == null ? -1 : localDeclarations.length)
                .append(new String(")"));
          }
        }
      }
    }

    if (var4 && builder.indexOf(new String("MISS")) >= 0) {
      System.err.println(builder);
    }
  }

  public String a(int var1) {
    if (var1 < this.a.length) {
      if (this.a[var1].name != null) {
        if (!this.a[var1].name.isEmpty()) {
          return this.a[var1].name;
        }
      }
    } else {
    }

    return new String("_UPVALUE") + var1 + new String("_");
  }

  public Expression b(int var1) {
    if (var1 >= 0) {
      if (var1 < this.b.length) {
        if (this.b[var1] != null) {
          Expression expression = this.b[var1].e;
          if (expression != null) {
            return expression;
          }
        }
      } else {
      }
    } else {
    }

    return new NamedReferenceExpression(this.a(var1));
  }
}
