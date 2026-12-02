package xl.assemble;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import xl.bytecode.ChunkParseOptions;
import xl.bytecode.Lua52ChunkWriter;
import xl.bytecode.LuaChunk;
import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaVersion;
import xl.decompile.Decompiler;
import xl.output.OutputWriter;

public class LuaSourceAssembler {
  public static List assembleSource(String var0, String var1) throws java.io.IOException {
    File file = new File(var0);
    if (file.exists() && file.isFile()) {
      ArrayList var3 = new ArrayList();
      String environmentValue = System.getenv(new String("LUAC"));
      if (environmentValue != null && !environmentValue.isEmpty()) {
        var3.add(environmentValue);
      }

      var3.add(new String("luac"));
      var3.add(new String("luac5.2"));
      var3.add(new String("luac5.3"));
      File file2 = File.createTempFile(new String("xl_assemble_"), new String(".luac"));
      file2.deleteOnExit();
      String var6 = null;
      boolean var7 = false;
      File file3 = file;
      File file4 = null;

      for (String var11 : (Iterable<String>) (Iterable<?>) (var3)) {
        try {
          ProcessBuilder processBuilder =
              new ProcessBuilder(
                  var11, new String("-o"), file2.getAbsolutePath(), file3.getAbsolutePath());
          processBuilder.redirectErrorStream(true);
          Process childProcess = processBuilder.start();
          byte[] var14 = readProcessOutput(childProcess.getInputStream());
          int var15 = childProcess.waitFor();
          if (var15 == 0) {
            var7 = true;
            var6 = null;
            break;
          }

          var6 = new String(var14, new String("UTF-8")).trim();
        } catch (Exception ignored) {
        }
      }

      if (!var7
          && var6 != null
          && a(var6)
          && BitwiseCompatibilityRewriter.a(readSourceText(file))) {
        String var23 = BitwiseCompatibilityRewriter.b(readSourceText(file));
        file4 = File.createTempFile(new String("xl_assemble_src_"), new String(".lua"));
        file4.deleteOnExit();
        FileOutputStream fileOutput = new FileOutputStream(file4);
        fileOutput.write(var23.getBytes(StandardCharsets.UTF_8));
        fileOutput.close();
        file3 = file4;

        for (String var29 : (Iterable<String>) (Iterable<?>) (var3)) {
          try {
            ProcessBuilder var31 =
                new ProcessBuilder(
                    var29, new String("-o"), file2.getAbsolutePath(), file3.getAbsolutePath());
            var31.redirectErrorStream(true);
            Process childProcess2 = var31.start();
            byte[] var16 = readProcessOutput(childProcess2.getInputStream());
            int var17 = childProcess2.waitFor();
            if (var17 == 0) {
              var7 = true;
              var6 = null;
              break;
            }

            var6 = new String(var16, new String("UTF-8")).trim();
          } catch (Exception ignored2) {
          }
        }

        if (var7) {
          System.out.println(new String("位运算中转: GGLua 原生位运算符已转换为 bit32 形态喂入标准 luac（反编译端自动折叠还原）"));
        }
      }

      if (var7) {
        LuaChunk chunk = readChunk(file2);
        file2.delete();
        if (chunk.version != LuaVersion.LUA_52) {
          throw new IllegalStateException(
              new String(
                  "luac 产物不是 Lua 5.2 (0x52) 字节码。请使用 Lua 5.2 的 luac（设置 LUAC 环境变量），当前产物版本不符。"));
        }

        byte[] var26 = Lua52ChunkWriter.b(chunk.mainPrototype);
        FileOutputStream fileOutputStream = new FileOutputStream(var1);
        fileOutputStream.write(var26);
        fileOutputStream.close();
        LuaChunk chunk2 = readChunk(new File(var1));

        int var32;
        try {
          Decompiler decompiler = new Decompiler(chunk2.mainPrototype);
          decompiler.analyze();
          ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();
          PrintStream printStream = new PrintStream(outputBytes, true, new String("UTF-8"));
          decompiler.emitSource(new OutputWriter(new AssemblyVerificationPrintSink(printStream)));
          printStream.flush();
          var32 =
              new String(outputBytes.toByteArray(), new String("UTF-8"))
                  .split(new String("\n"))
                  .length;
        } catch (Throwable error) {
          throw new IllegalStateException(
              new String("组装产物反编译校验失败: ")
                  + (error.getMessage() == null
                      ? error.getClass().getSimpleName()
                      : error.getMessage()));
        }

        ArrayList var35 = new ArrayList();
        var35.add(new String("luac 编译成功 -> GGLua 0x52 变体（size_t=4）"));
        var35.add(
            String.format(
                new String("输出: %d 字节, 函数 %d 个, 指令 %d 条 (-> %s)"),
                new File(var1).length(),
                a(chunk2.mainPrototype),
                chunk2.mainPrototype.instructions.length,
                var1));
        var35.add(new String("自校验: 重新解析 + 反编译还原成功（") + var32 + new String(" 行）"));
        return var35;
      } else if (var6 != null) {
        throw new IllegalStateException(new String("luac 编译失败（源码语法错误？）:\n") + var6);
      } else {
        throw new IllegalStateException(
            new String("找不到 luac，无法重编译。请安装 Lua 5.2 的 luac 或设置 LUAC 环境变量指向它。"));
      }
    } else {
      throw new IllegalStateException(new String("源文件不存在或无法读取: ") + var0);
    }
  }

  private static LuaChunk readChunk(File file) throws java.io.IOException {
    FileInputStream fileInput = new FileInputStream(file);
    ByteBuffer buffer = ByteBuffer.allocate((int) file.length());
    buffer.order(ByteOrder.LITTLE_ENDIAN);
    int length = (int) file.length();
    FileChannel channel = fileInput.getChannel();
    {
      while (true) {
        if (length <= 0) {
          fileInput.close();
          ((Buffer) buffer).rewind();
          return new LuaChunk(buffer, new ChunkParseOptions());
        }

        length -= channel.read(buffer);
      }
    }
  }

  private static String readSourceText(File file) throws java.io.IOException {
    byte[] var1;
    FileInputStream fileInput;
    int var3;
    label33:
    {
      var1 = new byte[(int) file.length()];
      fileInput = new FileInputStream(file);
      var3 = 0;
      {
        while (true) {
          if (var3 >= var1.length) {
            break label33;
          }

          int var4 = fileInput.read(var1, var3, var1.length - var3);
          if (var4 < 0) {
            break label33;
          }

          var3 += var4;
        }
      }
    }

    fileInput.close();
    return new String(var1, 0, var3, StandardCharsets.UTF_8);
  }

  private static boolean a(String var0) {
    String[] var1 =
        new String[] {
          new String("'~'"),
          new String("'&'"),
          new String("'|'"),
          new String("'<<'"),
          new String("'>>'"),
          new String("'//'")
        };
    int elementCount = var1.length;
    int var3 = 0;

    while (var3 < elementCount) {
      String var4 = var1[var3];
      if (var0.contains(var4)) {
        return true;
      }

      var3++;
    }

    return false;
  }

  private static int a(LuaPrototype prototype) {
    int var1 = 1;
    LuaPrototype[] prototypes = prototype.children;
    int elementCount = prototypes.length;
    int var4 = 0;

    while (var4 < elementCount) {
      LuaPrototype prototype2 = prototypes[var4];
      var1 += a(prototype2);
      var4++;
    }

    return var1;
  }

  private static byte[] readProcessOutput(InputStream inputStream) throws java.io.IOException {
    ByteArrayOutputStream stream = new ByteArrayOutputStream();
    byte[] var2 = new byte[4096];

    int var3;
    while ((var3 = inputStream.read(var2)) > 0) {
      stream.write(var2, 0, var3);
    }

    inputStream.close();
    return stream.toByteArray();
  }
}
