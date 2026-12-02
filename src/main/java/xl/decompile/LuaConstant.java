package xl.decompile;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import xl.bytecode.LuaBoolean;
import xl.bytecode.LuaNil;
import xl.bytecode.LuaNumber;
import xl.bytecode.LuaString;
import xl.bytecode.LuaValue;
import xl.output.OutputWriter;

public class LuaConstant {
  private static final Set a = new HashSet();
  private final int b;
  private final boolean c;
  private final LuaNumber d;
  private final String e;

  public LuaConstant(int var1) {
    this.b = 2;
    this.c = false;
    this.d = LuaNumber.a(var1);
    this.e = null;
  }

  public LuaConstant(LuaValue luaValue) {
    if (luaValue instanceof LuaNil) {
      this.b = 0;
      this.c = false;
      this.d = null;
      this.e = null;
    } else if (luaValue instanceof LuaBoolean) {
      this.b = 1;
      this.c = luaValue == LuaBoolean.a;
      this.d = null;
      this.e = null;
    } else if (luaValue instanceof LuaNumber) {
      this.b = 2;
      this.c = false;
      this.d = (LuaNumber) luaValue;
      this.e = null;
    } else {
      if (!(luaValue instanceof LuaString)) {
        throw new IllegalArgumentException(new String("非法常量类型: ") + luaValue.toString());
      }

      this.b = 3;
      this.c = false;
      this.d = null;
      this.e = ((LuaString) luaValue).b();
    }
  }

  private static String a(String var0) {
    boolean var1 = false;

    for (int index = 0; index < var0.length(); index++) {
      char character = var0.charAt(index);
      if (character > 255) {
        return null;
      }

      if (character >= 128) {
        var1 = true;
      }
    }

    if (!var1) {
      return null;
    }

    byte[] var8 = new byte[var0.length()];

    for (int var9 = 0; var9 < var0.length(); var9++) {
      var8[var9] = (byte) var0.charAt(var9);
    }

    CharsetDecoder var10 =
        StandardCharsets.UTF_8
            .newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT);

    String var4;
    try {
      var4 = var10.decode(ByteBuffer.wrap(var8)).toString();
    } catch (CharacterCodingException error) {
      return null;
    }

    for (int var5 = 0; var5 < var4.length(); var5++) {
      char character2 = var4.charAt(var5);
      if (character2 != '\t'
          && character2 != '\n'
          && character2 != '\r'
          && (character2 <= 31 || character2 == 127)) {
        return null;
      }
    }

    return var4;
  }

  public void a(Decompiler decompiler, OutputWriter writer, boolean var3) {
    switch (this.b) {
      case 0:
        writer.writeText(new String("nil"));
        break;
      case 1:
        writer.writeText(this.c ? new String("true") : new String("false"));
        break;
      case 2:
        writer.writeText(this.d.toString());
        break;
      case 3:
        int var4 = 0;
        int var5 = 0;
        boolean var6 = decompiler.parseOptions().a;
        boolean var7 = false;
        String var8 = this.e;
        String var9 = a(this.e);
        if (var9 != null) {
          var7 = true;
          var8 = var9;
        }

        for (int index = 0; index < var8.length(); index++) {
          char character = var8.charAt(index);
          if (character == '\n') {
            var4++;
          } else if (character <= 31 && character != '\t' || character >= 127 && !var7) {
            var5++;
          }
        }

        if (var5 != 0 || var4 <= 1 && (var4 != 1 || var8.indexOf(10) == var8.length() - 1)) {
          writer.writeText(new String("\""));

          for (int var16 = 0; var16 < var8.length(); var16++) {
            char character2 = var8.charAt(var16);
            if (character2 <= 31 || character2 >= 127 && !var7) {
              if (character2 == 7) {
                writer.writeText(new String("\\a"));
              } else if (character2 == '\b') {
                writer.writeText(new String("\\b"));
              } else if (character2 == '\f') {
                writer.writeText(new String("\\f"));
              } else if (character2 == '\n') {
                writer.writeText(new String("\\n"));
              } else if (character2 == '\r') {
                writer.writeText(new String("\\r"));
              } else if (character2 == '\t') {
                writer.writeText(new String("\\t"));
              } else if (character2 == 11) {
                writer.writeText(new String("\\v"));
              } else if (var6 && character2 > 127) {
                writer.writeByte((byte) character2);
              } else {
                String var20 = Integer.toString(character2);
                int length = var20.length();
                writer.writeText(new String("\\"));

                while (length++ < 3) {
                  writer.writeText(new String("0"));
                }

                writer.writeText(var20);
              }
            } else if (character2 == '"') {
              writer.writeText(new String("\\\""));
            } else if (character2 == '\\') {
              writer.writeText(new String("\\\\"));
            } else {
              writer.writeText(Character.toString(character2));
            }
          }

          writer.writeText(new String("\""));
        } else {
          int var15 = 0;
          char character3 = this.e.charAt(this.e.length() - 1);
          if (character3 == ']') {
            var15 = 1;
          }

          String var12 = new String("]]");

          while (this.e.indexOf(var12) >= 0) {
            var15++;
            var12 = new String("]");
            int var13 = var15;

            while (var13-- > 0) {
              var12 = var12 + new String("=");
            }

            var12 = var12 + new String("]");
          }

          if (var3) {
            writer.writeText(new String("("));
          }

          writer.writeText(new String("["));

          for (int var21 = 0; var21 < var15; var21++) {
            writer.writeText(new String("="));
          }

          writer.writeText(new String("["));
          int var22 = writer.indentWidth();
          writer.setIndentWidth(0);
          writer.newline();
          writer.writeText(var8);
          writer.writeText(new String("]"));

          for (int var14 = 0; var14 < var15; var14++) {
            writer.writeText(new String("="));
          }

          writer.writeText(new String("]"));
          if (var3) {
            writer.writeText(new String(")"));
          }

          writer.setIndentWidth(var22);
        }
        break;
      default:
        throw new IllegalStateException();
    }
  }

  public boolean a() {
    return this.b == 0;
  }

  public boolean b() {
    return this.b == 1;
  }

  public boolean c() {
    return this.b == 2;
  }

  public boolean d() {
    return this.d.a() == Math.round(this.d.a());
  }

  public int e() {
    if (!this.d()) {
      throw new IllegalStateException();
    } else {
      return (int) this.d.a();
    }
  }

  public boolean f() {
    return this.b == 3;
  }

  public boolean g() {
    if (!this.f()) {
      return false;
    }

    if (a.contains(this.e)) {
      return false;
    }

    if (this.e.length() == 0) {
      return false;
    }

    char character = this.e.charAt(0);
    label101:
    if (character != '_') {
      if (character >= 'a') {
        if (character <= 'z') {
          break label101;
        }
      } else {
      }

      if (character < 'A') {
        return false;
      }

      if (character > 'Z') {
        return false;
      }
    } else {
    }

    int var2 = 1;

    while (var2 < this.e.length()) {
      label113:
      {
        char character2 = this.e.charAt(var2);
        if (character2 >= 'a') {
          if (character2 <= 'z') {
            break label113;
          }
        } else {
        }

        if (character2 >= 'A') {
          if (character2 <= 'Z') {
            break label113;
          }
        } else {
        }

        if (character2 >= '0') {
          if (character2 <= '9') {
            break label113;
          }
        } else {
        }

        if (character2 != '_') {
          return false;
        }
      }

      var2++;
    }

    return true;
  }

  public String h() {
    if (this.b != 3) {
      throw new IllegalStateException();
    } else {
      return this.e;
    }
  }

  static {
    a.add(new String("and"));
    a.add(new String("break"));
    a.add(new String("do"));
    a.add(new String("else"));
    a.add(new String("elseif"));
    a.add(new String("end"));
    a.add(new String("false"));
    a.add(new String("for"));
    a.add(new String("function"));
    a.add(new String("if"));
    a.add(new String("in"));
    a.add(new String("local"));
    a.add(new String("nil"));
    a.add(new String("not"));
    a.add(new String("or"));
    a.add(new String("repeat"));
    a.add(new String("return"));
    a.add(new String("then"));
    a.add(new String("true"));
    a.add(new String("until"));
    a.add(new String("while"));
  }
}
