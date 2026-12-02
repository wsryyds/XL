package xl.assemble;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import xl.bytecode.ChunkParseOptions;
import xl.bytecode.Lua52ChunkWriter;
import xl.bytecode.LuaChunk;
import xl.bytecode.LuaPrototype;

public class DisassemblyReassembler {
  private static final int a = 131071;
  private static final byte[] b = new byte[] {27, 76, 117, 97};
  private static final byte[] c = new byte[] {25, -109, 13, 10, 26, 10};

  public static List reassembleDisassembly(String var0, String var1) throws java.io.IOException {
    File file = new File(var0);
    if (file.exists()) {
      if (file.isFile()) {
        DisassemblyTextParser var3 = new DisassemblyTextParser(b(var0));
        var3.a();
        LuaPrototype prototype = var3.c();
        byte[] var5 = Lua52ChunkWriter.a(prototype);
        FileOutputStream fileOutput = new FileOutputStream(var1);
        Iterator iterator = var3.k.iterator();

        while (iterator.hasNext()) {
          int var8 = (Integer) iterator.next();
          fileOutput.write(var8 & 0xFF);
        }

        fileOutput.write(var5);
        fileOutput.close();
        LuaChunk chunk = a(new File(var1));
        ArrayList var15 = new ArrayList();
        a(prototype, chunk.mainPrototype, new String("#0"), var15);
        ArrayList var9 = new ArrayList();
        int[] var10 = a(prototype);
        var9.add(
            String.format(
                new String("反汇编组装成功 -> %d 字节, 函数 %d 个, 指令 %d 条 (-> %s)"),
                new File(var1).length(),
                var10[0],
                var10[1],
                var1));
        if (var3.p > 0) {
          var9.add(new String("检测到人工修改并生效: ") + var3.p + new String(" 条指令（重编码 != 原始字节）"));
        } else {
          var9.add(new String("未检测到修改: 全部指令按原始字节保真写回"));
        }

        if (var15.isEmpty()) {
          var9.add(new String("自校验: 重新解析产物，函数数/指令数组/操作数/常量表 与拆卸内容完全一致"));
          {
            return var9;
          }
        } else {
          StringBuilder builder =
              new StringBuilder(new String("自校验失败，差异 "))
                  .append(var15.size())
                  .append(new String(" 处（前 10 条）:"));
          int var12 = 0;

          while (true) {
            if (var12 >= Math.min(10, var15.size())) {
              throw new IllegalStateException(builder.toString());
            }

            builder.append(new String("\n  ")).append((String) var15.get(var12));
            var12++;
          }
        }
      }
    } else {
    }

    throw new IllegalStateException(new String("拆卸文件不存在或无法读取: ") + var0);
  }

  private static int e(String var0, String var1) {
    int offset = var0.indexOf(var1);
    if (offset < 0) {
      throw new IllegalStateException(new String("缺少字段 ") + var1 + new String(" : ") + var0);
    }

    int length = offset + var1.length();
    int var4 = length;
    if (var4 < var0.length()) {
      if (var0.charAt(var4) == '-') {
        var4++;
      } else {
      }
    } else {
    }

    while (true) {
      if (var4 < var0.length()) {
        if (Character.isDigit(var0.charAt(var4))) {
          var4++;

          continue;
        }

        break;
      }

      break;
    }

    return Integer.parseInt(var0.substring(length, var4).trim());
  }

  private static String f(String var0, String var1) {
    int offset = var0.indexOf(var1);
    if (offset < 0) {
      throw new IllegalStateException(new String("缺少字段 ") + var1 + new String(" : ") + var0);
    }

    int length = offset + var1.length();
    int offset2 = var0.indexOf(new String(" |"), length);
    if (offset2 < 0) {
      offset2 = var0.length();
    } else {
    }

    return var0.substring(length, offset2).trim();
  }

  private static int g(String var0, String var1) {
    int offset = var0.indexOf(var1);
    if (offset < 0) {
      return 0;
    }

    int length = offset + var1.length();
    int var4 = length;
    if (var4 < var0.length()) {
      if (var0.charAt(var4) == '-') {
        var4++;
      } else {
      }
    } else {
    }

    while (true) {
      if (var4 < var0.length()) {
        if (Character.isDigit(var0.charAt(var4))) {
          var4++;

          continue;
        }

        break;
      }

      break;
    }

    return Integer.parseInt(var0.substring(length, var4));
  }

  static String a(String var0) {
    if (var0.startsWith(new String("\""))) {
      if (var0.endsWith(new String("\""))) {
        if (var0.length() >= 2) {
          var0 = var0.substring(1, var0.length() - 1);
        } else {
        }
      } else {
      }
    } else {
    }

    StringBuilder builder = new StringBuilder();
    int var2 = 0;

    while (var2 < var0.length()) {
      char character = var0.charAt(var2);
      if (character != '\\') {
        builder.append(character);
      } else {
        label116:
        {
          if (++var2 >= var0.length()) {
            throw new IllegalStateException(new String("转义序列不完整: ") + var0);
          }

          char character2 = var0.charAt(var2);
          int var5;
          int var6;
          switch (character2) {
            case '"':
              builder.append('"');

              break label116;
            case '\\':
              builder.append('\\');

              break label116;
            case 'n':
              builder.append('\n');

              break label116;
            case 'r':
              builder.append('\r');

              break label116;
            case 't':
              builder.append('\t');

              break label116;
            default:
              if (!Character.isDigit(character2)) {
                throw new IllegalStateException(new String("不支持的转义: \\") + character2);
              }

              var5 = 0;
              var6 = 0;
          }

          while (true) {
            if (var2 < var0.length()) {
              if (Character.isDigit(var0.charAt(var2))) {
                if (var6 < 3) {
                  var5 = var5 * 10 + (var0.charAt(var2) - '0');
                  var2++;
                  var6++;

                  continue;
                }

                break;
              }

              break;
            }

            break;
          }

          var2--;
          builder.append((char) var5);
        }
      }

      var2++;
    }

    return builder.toString();
  }

  private static List b(String var0) throws java.io.IOException {
    ArrayList var1 = new ArrayList();
    BufferedReader reader =
        new BufferedReader(new InputStreamReader(new FileInputStream(var0), new String("UTF-8")));

    String var3;
    while ((var3 = reader.readLine()) != null) {
      var1.add(var3);
    }

    reader.close();
    return var1;
  }

  private static LuaChunk a(File file) throws java.io.IOException {
    FileInputStream fileInput = new FileInputStream(file);
    ByteBuffer buffer = ByteBuffer.allocate((int) file.length());
    buffer.order(ByteOrder.LITTLE_ENDIAN);
    int length = (int) file.length();
    FileChannel channel = fileInput.getChannel();

    while (length > 0) {
      length -= channel.read(buffer);
    }

    fileInput.close();
    ((Buffer) buffer).rewind();
    return new LuaChunk(buffer, new ChunkParseOptions());
  }

  private static int[] a(LuaPrototype prototype) {
    int var1 = 1;
    int elementCount = prototype.instructions.length;
    LuaPrototype[] prototypes = prototype.children;
    int elementCount2 = prototypes.length;
    int var5 = 0;

    while (var5 < elementCount2) {
      LuaPrototype prototype2 = prototypes[var5];
      int[] var7 = a(prototype2);
      var1 += var7[0];
      elementCount += var7[1];
      var5++;
    }

    return new int[] {var1, elementCount};
  }

  private static void a(LuaPrototype prototype, LuaPrototype prototype2, String var2, List var3) {
    if (prototype.instructions.length != prototype2.instructions.length) {
      var3.add(
          var2
              + new String(" 指令数不一致: ")
              + prototype.instructions.length
              + new String(" vs ")
              + prototype2.instructions.length);
    } else {
      int var4 = 0;

      while (true) {
        if (var4 >= prototype.instructions.length) {
          if (prototype.constants.length != prototype2.constants.length) {
            var3.add(
                var2
                    + new String(" 常量数不一致: ")
                    + prototype.constants.length
                    + new String(" vs ")
                    + prototype2.constants.length);
          } else {
            var4 = 0;

            while (var4 < prototype.constants.length) {
              if (!String.valueOf(prototype.constants[var4])
                  .equals(String.valueOf(prototype2.constants[var4]))) {
                var3.add(
                    var2
                        + new String(" 常量 [")
                        + (var4 + 1)
                        + new String("] 不一致: ")
                        + prototype.constants[var4]
                        + new String(" vs ")
                        + prototype2.constants[var4]);
              } else {
              }

              var4++;
            }
          }

          if (prototype.children.length != prototype2.children.length) {
            var3.add(
                var2
                    + new String(" 子函数数不一致: ")
                    + prototype.children.length
                    + new String(" vs ")
                    + prototype2.children.length);
            return;
          }

          var4 = 0;
          {
            while (var4 < prototype.children.length) {
              a(
                  prototype.children[var4],
                  prototype2.children[var4],
                  var2 + new String(".") + (var4 + 1),
                  var3);
              var4++;
            }

            return;
          }
        }

        if (prototype.instructions[var4] != prototype2.instructions[var4]) {
          var3.add(
              var2
                  + new String(" 指令 #")
                  + (var4 + 1)
                  + new String(" 不一致: ")
                  + String.format(new String("0x%08X"), prototype.instructions[var4])
                  + new String(" vs ")
                  + String.format(new String("0x%08X"), prototype2.instructions[var4]));
        } else {
        }

        var4++;
      }
    }
  }

  // $VF: synthetic method
  static byte[] a() {
    return b;
  }

  // $VF: synthetic method
  static byte[] b() {
    return c;
  }

  // $VF: synthetic method
  static int b(String var0, String var1) {
    return e(var0, var1);
  }

  // $VF: synthetic method
  static String c(String var0, String var1) {
    return f(var0, var1);
  }

  // $VF: synthetic method
  static int d(String var0, String var1) {
    return g(var0, var1);
  }
}
