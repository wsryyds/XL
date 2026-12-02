package xl.cli;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import xl.assemble.DisassemblyReassembler;
import xl.assemble.LuaSourceAssembler;
import xl.bytecode.ChunkHeader;
import xl.bytecode.ChunkParseOptions;
import xl.bytecode.LuaChunk;
import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaVersion;
import xl.bytecode.UnknownOpcodeTracker;
import xl.decompile.ClosureExpression;
import xl.decompile.Decompiler;
import xl.decompile.FunctionConstants;
import xl.disassemble.Disassembler;
import xl.disassemble.InstructionIntegrityReport;
import xl.disassemble.InstructionIntegrityScanner;
import xl.output.OutputWriter;
import xl.output.ProcessingAbortedException;
import xl.patch.BytecodePatcher;

public class CliApplication {
  public static String VERSION = new String("1.0");
  public static final String BUILD_TIMESTAMP = "2026-10-07 03:30";
  private static long maxOutputLines = 5000000L;
  private static long maxOutputMegabytes = 100L;
  private static long timeoutSeconds = 300L;
  private static long nestedChunkMegabytes = 3L;
  private static final int PROTOTYPE_LINE_LIMIT = 1000000;
  private static boolean collapseRepeats = false;

  static String renameOutputWithSuffix(String outputPath, String suffix) {
    File file = new File(outputPath);
    if (!file.exists()) {
      return null;
    }

    File renamedFile = new File(outputPath + suffix);
    if (renamedFile.exists()) {
      renamedFile.delete();
    }

    return file.renameTo(renamedFile) ? renamedFile.getPath() : null;
  }

  private static void parseLimitArguments(String[] var0) {
    for (int index = 0; index < var0.length; index++) {
      if (new String("--max-output-lines").equals(var0[index]) && index + 1 < var0.length) {
        try {
          maxOutputLines = Long.parseLong(var0[++index]);
        } catch (NumberFormatException ignored) {
        }
      } else if (new String("--max-output-size").equals(var0[index]) && index + 1 < var0.length) {
        try {
          maxOutputMegabytes = Long.parseLong(var0[++index]);
        } catch (NumberFormatException ignored2) {
        }
      } else if (new String("--timeout").equals(var0[index]) && index + 1 < var0.length) {
        try {
          timeoutSeconds = Long.parseLong(var0[++index]);
        } catch (NumberFormatException ignored3) {
        }
      } else if (new String("--nested-max-size").equals(var0[index]) && index + 1 < var0.length) {
        try {
          nestedChunkMegabytes = Long.parseLong(var0[++index]);
        } catch (NumberFormatException ignored4) {
        }
      }
    }
  }

  private static void configureProcessing(boolean collapseRepeatedLines) {
    OutputWriter.configureLimits(maxOutputLines, maxOutputMegabytes, timeoutSeconds, 1000000);
    OutputWriter.setCollapseRepeats(collapseRepeatedLines);
    Decompiler.setNestedChunkLimitBytes(
        nestedChunkMegabytes <= 0L ? 0L : nestedChunkMegabytes * 1024L * 1024L);
    ClosureExpression.d();
    Decompiler.b();
  }

  private static void finishProcessingOnShutdown() {
    OutputWriter.h();
  }

  public static void main(String[] args) {
    String[] inProgressOutput = new String[] {null};
    Runtime.getRuntime()
        .addShutdownHook(new Thread(new PartialOutputShutdownHook(inProgressOutput)));
    parseLimitArguments(args);

    for (String argument : args) {
      if (argument.equals(new String("--collapse-repeats"))) {
        collapseRepeats = true;
      }

      if (argument.equals(new String("--verbose"))) {
        FunctionConstants.a(true);
      }

      if (argument.equals(new String("--compat-52"))) {
        Decompiler.e = true;
      }
    }

    if (args.length == 0) {
      runInteractiveMenu();
    } else if (args.length != 1
        || !args[0].equals(new String("-h")) && !args[0].equals(new String("--help"))) {
      if (args[0].equals(new String("--patch"))) {
        String patchInputPath = null;
        String patchSpecPath = null;

        for (int index = 1; index < args.length; index++) {
          if (args[index].equals(new String("--patch-spec"))) {
            if (index + 1 < args.length) {
              patchSpecPath = args[++index];
            }
          } else if (!args[index].startsWith(new String("-")) && patchInputPath == null) {
            patchInputPath = args[index];
          }
        }

        if (patchInputPath != null && patchSpecPath != null) {
          try {
            System.out.println(
                new String("应用字节码补丁: ") + patchInputPath + new String(" <- ") + patchSpecPath);

            for (String var46 :
                (Iterable<String>)
                    (Iterable<?>) (BytecodePatcher.applyPatchSpec(patchInputPath, patchSpecPath))) {
              System.out.println(var46);
            }
          } catch (Throwable error) {
            System.err.println(
                new String("补丁失败: ")
                    + (error.getMessage() == null
                        ? error.getClass().getSimpleName()
                        : error.getMessage()));
            System.exit(1);
          }
        } else {
          System.err.println(new String("错误：--patch 需要 原文件 和 --patch-spec spec.json 两个输入。"));
          System.err.println(
              new String("用法：java -jar xl-反编译工具.jar --patch 原文件.lua --patch-spec spec.json"));
          System.exit(1);
        }
      } else if (args[0].equals(new String("--rebuild"))) {
        String disassemblyPath = null;
        String reassembledOutputPath = null;

        for (int argumentIndex = 1; argumentIndex < args.length; argumentIndex++) {
          if (args[argumentIndex].equals(new String("-o"))) {
            if (argumentIndex + 1 < args.length) {
              reassembledOutputPath = args[++argumentIndex];
            }
          } else if (!args[argumentIndex].startsWith(new String("-")) && disassemblyPath == null) {
            disassemblyPath = args[argumentIndex];
          }
        }

        if (disassemblyPath == null) {
          System.err.println(new String("错误：--rebuild 需要一个拆卸文件（--disassemble 的输出）。"));
          System.err.println(new String("用法：java -jar xl-反编译工具.jar --rebuild 拆卸文件.txt [-o 输出文件]"));
          System.exit(1);
        } else {
          if (reassembledOutputPath == null) {
            String fileName = new File(disassemblyPath).getName();
            if (fileName.endsWith(new String(".txt"))) {
              fileName = fileName.substring(0, fileName.length() - 4);
            }

            if (fileName.endsWith(new String("_disasm"))) {
              fileName = fileName.substring(0, fileName.length() - new String("_disasm").length());
            }

            String var40 = new File(disassemblyPath).getParent();
            reassembledOutputPath =
                (var40 == null ? "" : var40 + File.separator)
                    + fileName
                    + new String("_rebuilt.luac");
          }

          try {
            System.out.println(new String("反汇编组装: ") + disassemblyPath);

            for (String var45 :
                (Iterable<String>)
                    (Iterable<?>)
                        (DisassemblyReassembler.reassembleDisassembly(
                            disassemblyPath, reassembledOutputPath))) {
              System.out.println(var45);
            }
          } catch (Throwable error2) {
            System.err.println(
                new String("反汇编组装失败: ")
                    + (error2.getMessage() == null
                        ? error2.getClass().getSimpleName()
                        : error2.getMessage()));
            System.exit(1);
          }
        }
      } else if (args[0].equals(new String("--assemble"))) {
        String luaSourcePath = null;
        String assembledOutputPath = null;

        for (int var26 = 1; var26 < args.length; var26++) {
          if (args[var26].equals(new String("-o"))) {
            if (var26 + 1 < args.length) {
              assembledOutputPath = args[++var26];
            }
          } else if (!args[var26].startsWith(new String("-")) && luaSourcePath == null) {
            luaSourcePath = args[var26];
          }
        }

        if (luaSourcePath == null) {
          System.err.println(new String("错误：--assemble 需要一个 Lua 源文件。"));
          System.err.println(new String("用法：java -jar xl-反编译工具.jar --assemble 源文件.lua [-o 输出文件]"));
          System.exit(1);
        } else {
          if (assembledOutputPath == null) {
            String var27 = new File(luaSourcePath).getName();
            if (var27.endsWith(new String(".lua"))) {
              var27 = var27.substring(0, var27.length() - 4);
            }

            String var38 = new File(luaSourcePath).getParent();
            assembledOutputPath =
                (var38 == null ? "" : var38 + File.separator)
                    + var27
                    + new String("_assembled.luac");
          }

          try {
            System.out.println(new String("重编译源码: ") + luaSourcePath);

            for (String var44 :
                (Iterable<String>)
                    (Iterable<?>)
                        (LuaSourceAssembler.assembleSource(luaSourcePath, assembledOutputPath))) {
              System.out.println(var44);
            }
          } catch (Throwable error3) {
            System.err.println(
                new String("组装失败: ")
                    + (error3.getMessage() == null
                        ? error3.getClass().getSimpleName()
                        : error3.getMessage()));
            System.exit(1);
          }
        }
      } else if (args[0].equals(new String("--disassemble"))) {
        boolean hasDisassemblyInput = false;
        ArrayList disassemblyResults = new ArrayList();

        for (int var24 = 1; var24 < args.length; var24++) {
          if (args[var24].startsWith(new String("-"))) {
            if (args[var24].equals(new String("--max-output-lines"))
                || args[var24].equals(new String("--max-output-size"))
                || args[var24].equals(new String("--timeout"))
                || args[var24].equals(new String("--nested-max-size"))) {
              var24++;
            }
          } else {
            String[] disassemblyResult = disassembleFile(args[var24], collapseRepeats);
            if (disassemblyResult != null) {
              disassemblyResults.add(disassemblyResult);
            }

            hasDisassemblyInput = true;
          }
        }

        if (!hasDisassemblyInput) {
          System.err.println(new String("错误：--disassemble 需要至少一个输入文件。"));
        }

        if (disassemblyResults.size() > 1) {
          System.out.println(new String("\n========== 批量拆卸汇总（按文件） =========="));
          System.out.printf(
              new String("%-30s | %-8s | %-10s | %-24s\n"),
              new String("文件名"),
              new String("函数"),
              new String("指令"),
              new String("未知opcode"));
          System.out.println(
              new String(
                  "------------------------------------------------------------------------"));

          for (String[] disassemblySummary :
              (Iterable<String[]>) (Iterable<?>) (disassemblyResults)) {
            System.out.printf(
                new String("%-30s | %-8s | %-10s | %-24s\n"),
                disassemblySummary[0],
                disassemblySummary[1],
                disassemblySummary[2],
                disassemblySummary[3]);
          }
        }
      } else {
        String outputDirectory = null;
        boolean verbose = false;
        ArrayList inputPaths = new ArrayList();

        for (int var34 = 0; var34 < args.length; var34++) {
          String var6 = args[var34];
          if (var6.equals(new String("--output-dir"))) {
            if (var34 + 1 < args.length) {
              outputDirectory = args[++var34];
            }
          } else if (var6.equals(new String("--verbose"))) {
            verbose = true;
          } else if (var6.equals(new String("--max-output-lines"))
              || var6.equals(new String("--max-output-size"))
              || var6.equals(new String("--timeout"))
              || var6.equals(new String("--nested-max-size"))) {
            var34++;
          } else if (!var6.startsWith(new String("-"))) {
            inputPaths.add(var6);
          }
        }

        if (inputPaths.isEmpty()) {
          System.err.println(new String("错误：未提供任何待反编译的输入文件。使用 --help 查看用法。"));
          System.exit(1);
        }

        boolean isBatch = inputPaths.size() > 1;
        ArrayList decompilationResults = new ArrayList();

        for (String var8 : (Iterable<String>) (Iterable<?>) (inputPaths)) {
          String[] var9 = decompileFile(var8, outputDirectory, verbose, collapseRepeats);
          decompilationResults.add(var9);
        }

        if (isBatch) {
          System.out.println(new String("\n========== 批量反编译汇总 =========="));
          System.out.printf(
              new String("%-30s | %-12s | %-10s | %-12s | %-10s\n"),
              new String("文件名"),
              new String("输入字节"),
              new String("输出行数"),
              new String("未知opcode"),
              new String("luac语法"));
          System.out.println(
              new String(
                  "---------------------------------------------------------------------------------"));

          for (String[] decompilationSummary :
              (Iterable<String[]>) (Iterable<?>) (decompilationResults)) {
            System.out.printf(
                new String("%-30s | %-12s | %-10s | %-12s | %-10s\n"),
                decompilationSummary[0],
                decompilationSummary[1],
                decompilationSummary[2],
                decompilationSummary[3],
                decompilationSummary[4]);
          }
        }
      }
    } else {
      printUsage();
    }
  }

  private static void runInteractiveMenu() {
    System.out.println(new String("[xl 反编译工具] 欢迎使用，QQ 群：461241583"));
    {
      while (true) {
        printMainMenu();
        String line = ConsoleInput.readLine();
        if (line == null) {
          System.out.println();
          return;
        }

        String var1 = line.trim();
        if (var1.equals(new String("1"))) {
          runInteractiveDecompile();
        } else {
          if (var1.equals(new String("2"))) {
            runInteractiveDisassemble();
          } else {
            if (var1.equals(new String("3"))) {
              runAssemblyMenu();
            } else {
              if (var1.equals(new String("4"))) {
                showAbout();
              } else {
                if (var1.equals(new String("0"))) {
                  System.out.println(new String("再见。"));
                  return;
                }

                System.out.println(new String("无效选项，请输入 0-4。"));
              }
            }
          }
        }
      }
    }
  }

  private static void runAssemblyMenu() {
    System.out.println(new String("----------------------------"));
    System.out.println(new String("  3. 组装"));
    System.out.println(new String("    3.1 反汇编组装（拆卸输出 → 字节码，推荐）"));
    System.out.println(new String("    3.2 源码重编译（Lua 源码 → 字节码）"));
    System.out.println(new String("    0. 返回"));
    System.out.println(new String("----------------------------"));

    while (true) {
      System.out.print(new String("请输入序号："));
      String line = ConsoleInput.readLine();
      if (line == null) {
        return;
      }

      line = line.trim();
      if (!line.equals(new String("3.1")) && !line.equals(new String("1"))) {
        if (!line.equals(new String("3.2")) && !line.equals(new String("2"))) {
          if (line.equals(new String("0"))) {
            return;
          }

          System.out.println(new String("无效选项，请输入 3.1 / 3.2 / 0。"));
          continue;
        }

        String var12 = promptForInputPath(new String("请输入 Lua 源文件路径："));
        if (var12 == null) {
          return;
        }

        File file = new File(var12);
        String fileName = file.getName();
        if (fileName.endsWith(new String(".lua"))) {
          fileName = fileName.substring(0, fileName.length() - 4);
        }

        String var15 = file.getParent();
        String var16 =
            (var15 == null ? "" : var15 + File.separator)
                + fileName
                + new String("_assembled.luac");

        try {
          for (String var8 :
              (Iterable<String>) (Iterable<?>) (LuaSourceAssembler.assembleSource(var12, var16))) {
            System.out.println(var8);
          }
        } catch (Throwable error) {
          System.err.println(
              new String("组装失败: ")
                  + (error.getMessage() == null
                      ? error.getClass().getSimpleName()
                      : error.getMessage()));
        }

        return;
      }

      String var1 = promptForInputPath(new String("请输入拆卸文件路径（--disassemble 的输出 .txt）："));
      if (var1 == null) {
        return;
      }

      String var2 = deriveReassembledFilename(var1);

      try {
        for (String var5 :
            (Iterable<String>)
                (Iterable<?>) (DisassemblyReassembler.reassembleDisassembly(var1, var2))) {
          System.out.println(var5);
        }
      } catch (Throwable error2) {
        System.err.println(
            new String("反汇编组装失败: ")
                + (error2.getMessage() == null
                    ? error2.getClass().getSimpleName()
                    : error2.getMessage()));
      }

      return;
    }
  }

  private static String deriveReassembledFilename(String disassemblyPath) {
    String fileName = new File(disassemblyPath).getName();
    if (fileName.endsWith(new String(".txt"))) {
      fileName = fileName.substring(0, fileName.length() - 4);
    }

    if (fileName.endsWith(new String("_disasm"))) {
      fileName = fileName.substring(0, fileName.length() - new String("_disasm").length());
    }

    String var2 = new File(disassemblyPath).getParent();
    return (var2 == null ? "" : var2 + File.separator) + fileName + new String("_rebuilt.luac");
  }

  private static String promptForInputPath(String prompt) {
    while (true) {
      System.out.print(prompt);
      String line = ConsoleInput.readLine();
      if (line == null) {
        return null;
      }

      line = line.trim();
      if (line.isEmpty()) {
      } else {
        File file = new File(line);
        if (file.exists()) {
          if (file.isFile()) {
            return line;
          }
        } else {
        }

        System.out.println(new String("错误：文件不存在或无法读取: ") + line + new String("，请重新输入。"));
      }
    }
  }

  private static void printMainMenu() {
    System.out.println(new String("============================"));
    System.out.println(new String("  xl 反编译工具 v") + VERSION);
    System.out.println(new String("============================"));
    System.out.println(new String("  QQ 群：461241583"));
    System.out.println(new String("============================"));
    System.out.println(new String("  1. 反编译（字节码 → Lua 源码）"));
    System.out.println(new String("  2. 拆卸（字节码 → 指令级伪代码）"));
    System.out.println(new String("  3. 组装（3.1 反汇编组装 / 3.2 源码重编译）"));
    System.out.println(new String("  4. 关于"));
    System.out.println(new String("  0. 退出"));
    System.out.println(new String("============================"));
    System.out.print(new String("请输入序号："));
  }

  private static void showAbout() {
    System.out.println(new String("============================"));
    System.out.println(new String("  xl 反编译工具"));
    System.out.println(new String("============================"));
    System.out.println(new String("  作者：xl"));
    System.out.println(new String("  QQ 群：461241583"));
    System.out.println(new String("  构建时间：2026-10-07 03:30"));
    System.out.println(new String("  版本：v") + VERSION);
    System.out.println(new String("  简介：支持标准 Lua 5.0–5.3 与 GGLua 0x52 变体的反编译工具，含反编译、拆卸、组装三模式。"));
    System.out.println(new String("============================"));
    System.out.print(new String("输入任意键返回主菜单："));
    ConsoleInput.readLine();
  }

  private static Boolean promptYesNo(String prompt) {
    while (true) {
      System.out.print(prompt);
      String line = ConsoleInput.readLine();
      if (line == null) {
        return null;
      }

      line = line.trim();
      if (line.isEmpty()) {
        return Boolean.FALSE;
      }

      String var2 = line.toLowerCase(Locale.ROOT);
      if (!var2.equals(new String("y"))) {
        if (!var2.equals(new String("yes"))) {
          if (!var2.equals(new String("n"))) {
            if (!var2.equals(new String("no"))) {
              System.out.println(new String("请输入 y 或 n。"));

              continue;
            }
          } else {
          }

          return Boolean.FALSE;
        }
      } else {
      }

      return Boolean.TRUE;
    }
  }

  private static void runInteractiveDecompile() {
    System.out.println(new String("============================"));
    System.out.println(new String("  反编译（字节码 → Lua 源码）"));
    System.out.println(new String("============================"));
    Boolean var0 = promptYesNo(new String("  是否启用重复折叠？(y/n)："));
    if (var0 != null) {
      while (true) {
        System.out.print(new String("  请输入文件路径："));
        String line = ConsoleInput.readLine();
        if (line == null) {
          return;
        }

        line = line.trim();
        if (line.isEmpty()) {
        } else {
          File file = new File(line);
          if (file.exists()) {
            if (file.isFile()) {
              decompileFile(line, null, false, var0);
              return;
            }
          } else {
          }

          System.out.println(new String("错误：文件不存在或无法读取: ") + line + new String("，请重新输入。"));
        }
      }
    }
  }

  private static void runInteractiveDisassemble() {
    System.out.println(new String("============================"));
    System.out.println(new String("  拆卸（字节码 → 指令级伪代码）"));
    System.out.println(new String("============================"));
    Boolean var0 = promptYesNo(new String("  是否启用重复折叠？(y/n)："));
    if (var0 != null) {
      while (true) {
        System.out.print(new String("  请输入文件路径："));
        String line = ConsoleInput.readLine();
        if (line == null) {
          return;
        }

        line = line.trim();
        if (line.isEmpty()) {
        } else {
          File file = new File(line);
          if (file.exists()) {
            if (file.isFile()) {
              disassembleFile(line, var0);
              return;
            }
          } else {
          }

          System.out.println(new String("错误：文件不存在或无法读取: ") + line + new String("，请重新输入。"));
        }
      }
    }
  }

  private static String[] disassembleFile(String inputPath, boolean collapseRepeatedLines) {
    File file = new File(inputPath);
    if (file.exists() && file.isFile()) {
      String parentDirectory = file.getParent();
      String baseName = file.getName();
      if (baseName.endsWith(new String(".lua")) || baseName.endsWith(new String(".luac"))) {
        baseName = baseName.substring(0, baseName.lastIndexOf(46));
      }

      String outputPath =
          (parentDirectory == null ? "" : parentDirectory + File.separator)
              + baseName
              + new String("_disasm.txt");
      PrintStream printStream = null;
      String var7 = null;
      boolean var8 = false;
      InstructionIntegrityReport integrityReport = null;

      try {
        configureProcessing(collapseRepeatedLines);
        UnknownOpcodeTracker.instance().clear();
        ChunkParseOptions parseOptions = new ChunkParseOptions();
        LuaPrototype prototype = readMainPrototype(inputPath, parseOptions);
        Disassembler disassembler = new Disassembler(prototype);
        InstructionIntegrityReport integrityReport2 = InstructionIntegrityScanner.scan(prototype);
        integrityReport = integrityReport2;
        PrintStream printStream2 =
            printStream =
                new PrintStream(new FileOutputStream(outputPath), true, new String("UTF-8"));
        printStream2.println(new String("--XL拆卸工具1.0"));
        printStream2.println(new String("--QQ群461241583"));
        printStream2.println();
        printStream2.println(new String("--拆卸格式: 2"));
        printStream2.println(describeChunkHeader(prototype));

        try {
          int[] var15 = inspectChunkPrefix(inputPath);
          if (var15[0] > 0) {
            StringBuilder builder = new StringBuilder();

            for (int index = 0; index < var15[0]; index++) {
              builder.append(String.format(new String("%02X "), var15[index + 1]));
            }

            printStream2.println(new String("--头部偏移: ") + var15[0]);
            printStream2.println(new String("--前缀: ") + builder.toString().trim());
          }
        } catch (Throwable ignored) {
        }

        OutputWriter writer = new OutputWriter(new DisassemblyPrintSink(printStream2));
        disassembler.disassemble(writer, integrityReport2);
        writer.flushPendingText();
        printStream.flush();
      } catch (ProcessingAbortedException error) {
        var7 = error.reason;
        var8 = new String("用户中断").equals(error.reason);
      } catch (Throwable error2) {
        finishProcessingOnShutdown();
        if (printStream != null) {
          printStream.flush();
          printStream.close();
        }

        System.err.println(
            new String("[") + file.getName() + new String("] 拆卸失败: ") + diagnosticMessage(error2));
        return null;
      }

      finishProcessingOnShutdown();
      if (printStream != null) {
        printStream.flush();
        printStream.close();
      }

      if (var7 != null) {
        String var23 =
            renameOutputWithSuffix(
                outputPath, var8 ? new String(".partial") : new String(".truncated"));
        OutputWriter.a(
            var23 != null ? var23 : outputPath, var8 ? new String("已中断") : new String("已截断"));
        if (var8) {
          System.out.println(
              new String("[") + file.getName() + new String("] 拆卸已中断（q）。已输出部分保留在: ") + var23);
        } else {
          System.out.println(
              new String("[")
                  + file.getName()
                  + new String("] 拆卸输出超过限制，已截断。可能的原因：控制流还原死循环或样本构造极端。请把样本反馈给开发者。"));
          System.out.println(new String("  原因: ") + var7);
          System.out.println(new String("  已输出部分保留在: ") + var23);
        }

        return new String[] {
          file.getName(),
          new String("N/A"),
          new String("N/A"),
          new String("N/A"),
          String.valueOf(var23)
        };
      } else {
        OutputWriter.a(outputPath, new String("完成"));

        try {
          int[] var22 =
              countPrototypesAndInstructions(readMainPrototype(inputPath, new ChunkParseOptions()));
          String var24 = formatUnknownOpcodes();
          String var25 = "";
          if (integrityReport != null && integrityReport.hasSuspiciousInstructions()) {
            var25 =
                new String(", 疑似加密指令 ")
                    + integrityReport.suspiciousInstructionCount
                    + new String("/")
                    + integrityReport.instructionCount
                    + new String(" 条(已标注 [加密?])");
          }

          System.out.printf(
              new String("[%s] 拆卸完成: 函数 %d 个, 指令 %d 条%s, 未知opcode: %s (-> %s)\n"),
              file.getName(),
              var22[0],
              var22[1],
              var25,
              var24,
              outputPath);
          return new String[] {
            file.getName(), String.valueOf(var22[0]), String.valueOf(var22[1]), var24, outputPath
          };
        } catch (Throwable ignored2) {
          System.out.printf(new String("[%s] 拆卸完成 (-> %s)\n"), file.getName(), outputPath);
          return new String[] {
            file.getName(), new String("N/A"), new String("N/A"), new String("N/A"), outputPath
          };
        }
      }
    } else {
      System.err.println(new String("错误：文件不存在或无法读取: ") + inputPath);
      return null;
    }
  }

  private static String describeChunkHeader(LuaPrototype prototype) {
    ChunkHeader header = prototype.chunk.header;
    byte var2 = 0;
    if (prototype.chunk.version == LuaVersion.LUA_52) {
      var2 = 82;
    } else if (prototype.chunk.version == LuaVersion.LUA_51) {
      var2 = 81;
    } else if (prototype.chunk.version == LuaVersion.LUA_50) {
      var2 = 80;
    } else if (prototype.chunk.version == LuaVersion.LUA_53) {
      var2 = 83;
    }

    StringBuilder builder = new StringBuilder();
    byte[] var4 = new byte[] {25, -109, 13, 10, 26, 10};

    for (byte var8 : var4) {
      builder.append(String.format(new String("%02X "), var8));
    }

    return new String("--头部: 版本=0x")
        + String.format(new String("%02X"), Integer.valueOf(var2))
        + new String(" 格式=")
        + header.a
        + new String(" 小端=1 整数=")
        + prototype.chunk.integerReader.a
        + new String(" size_t=")
        + prototype.chunk.sizeTReader.a
        + new String(" 指令=")
        + 4
        + new String(" 数字=")
        + header.numberReader.a
        + new String(" 整型数字=")
        + (header.numberReader.b ? 1 : 0)
        + new String(" 尾=")
        + builder.toString().trim();
  }

  private static int[] inspectChunkPrefix(String inputPath) throws java.io.IOException {
    RandomAccessFile randomAccessFile = new RandomAccessFile(inputPath, new String("r"));
    int var2 = (int) Math.min(randomAccessFile.length(), 4096L);
    byte[] var3 = new byte[var2];
    randomAccessFile.readFully(var3);
    randomAccessFile.close();
    int var4 = 0;

    while (var4 <= var2 - 4) {
      if (var3[var4] == 27) {
        if (var3[var4 + 1] == 76) {
          if (var3[var4 + 2] == 117) {
            if (var3[var4 + 3] == 97) {
              int[] var5 = new int[var4 + 1];
              var5[0] = var4;
              int var6 = 0;

              while (var6 < var4) {
                var5[var6 + 1] = var3[var6] & 255;
                var6++;
              }

              return var5;
            }
          } else {
          }
        } else {
        }
      } else {
      }

      var4++;
    }

    return new int[] {0};
  }

  private static String diagnosticMessage(Throwable failure) {
    String message = failure.getMessage();
    if (message != null) {
      if (!message.isEmpty()) {
        return message;
      }
    }

    message = failure.getClass().getSimpleName() + new String("（文件不是有效的 Lua 字节码或已损坏）");

    return message;
  }

  private static String formatUnknownOpcodes() {
    UnknownOpcodeTracker var0 = UnknownOpcodeTracker.instance();
    int var1 = var0.distinctCount();
    if (var1 == 0) {
      return new String("0");
    }

    StringBuilder builder = new StringBuilder();
    builder.append(var1).append(new String(" 种("));
    List var3 = var0.sortedOpcodeNumbers();
    int var4 = 0;
    {
      while (true) {
        if (var4 >= var3.size()) {
          builder.append(new String(")"));
          return builder.toString();
        }

        if (var4 > 0) {
          builder.append(new String(","));
        } else {
        }

        builder.append(var3.get(var4));
        var4++;
      }
    }
  }

  private static int[] countPrototypesAndInstructions(LuaPrototype prototype) {
    int var1 = 1;
    int elementCount = prototype.instructions.length;
    LuaPrototype[] prototypes = prototype.children;
    int elementCount2 = prototypes.length;
    int var5 = 0;

    while (var5 < elementCount2) {
      LuaPrototype prototype2 = prototypes[var5];
      int[] var7 = countPrototypesAndInstructions(prototype2);
      var1 += var7[0];
      elementCount += var7[1];
      var5++;
    }

    return new int[] {var1, elementCount};
  }

  private static String[] decompileFile(
      String inputPath, String outputDirectory, boolean verbose, boolean collapseRepeatedLines) {
    File file = new File(inputPath);
    if (file.exists() && file.isFile()) {
      long inputSizeBytes = file.length();
      String outputPath;
      if (outputDirectory != null) {
        File file2 = new File(outputDirectory);
        if (!file2.exists()) {
          file2.mkdirs();
        }

        String baseName = file.getName();
        if (baseName.endsWith(new String(".lua")) || baseName.endsWith(new String(".luac"))) {
          baseName = baseName.substring(0, baseName.lastIndexOf(46));
        }

        outputPath = new File(file2, baseName + new String("_decompiled.lua")).getAbsolutePath();
      } else {
        String var23 = file.getParent();
        String fileName = file.getName();
        if (fileName.endsWith(new String(".lua")) || fileName.endsWith(new String(".luac"))) {
          fileName = fileName.substring(0, fileName.lastIndexOf(46));
        }

        outputPath =
            (var23 == null ? "" : var23 + File.separator)
                + fileName
                + new String("_decompiled.lua");
      }

      int var24 = 0;
      new String("未验证");
      PrintStream printStream = null;
      String var11 = null;
      boolean var12 = false;
      boolean var13 = false;
      InstructionIntegrityReport integrityReport = null;

      try {
        configureProcessing(collapseRepeatedLines);
        UnknownOpcodeTracker.instance().clear();
        ChunkParseOptions parseOptions = new ChunkParseOptions();
        LuaPrototype prototype = readMainPrototype(inputPath, parseOptions);
        integrityReport = InstructionIntegrityScanner.scan(prototype);
        if (integrityReport.hasSuspiciousInstructions()) {
          var13 = true;
          PrintStream printStream2 =
              printStream =
                  new PrintStream(new FileOutputStream(outputPath), true, new String("UTF-8"));
          printStream2.println(new String("--XL反编译工具1.0"));
          printStream2.println(new String("--QQ群461241583"));
          printStream2.println();
          OutputWriter writer = new OutputWriter(new DiagnosticPrintSink(printStream2));
          new Disassembler(prototype).disassemble(writer, integrityReport);
          writer.flushPendingText();
          printStream.flush();
        } else {
          Decompiler decompiler = new Decompiler(prototype);
          decompiler.analyze();
          PrintStream printStream3 =
              printStream = new PrintStream(new FileOutputStream(outputPath));
          printStream3.println(new String("--XL反编译工具1.0"));
          printStream3.println(new String("--QQ群461241583"));
          printStream3.println();
          OutputWriter writer2 = new OutputWriter(new DecompiledSourcePrintSink(printStream3));
          decompiler.emitSource(writer2);
          writer2.flushPendingText();
          printStream.flush();
        }
      } catch (ProcessingAbortedException error) {
        var11 = error.reason;
        var12 = new String("用户中断").equals(error.reason);
      } catch (Throwable error2) {
        finishProcessingOnShutdown();
        if (printStream != null) {
          printStream.flush();
          printStream.close();
        }

        System.err.println(
            new String("[") + file.getName() + new String("] 反编译失败: ") + diagnosticMessage(error2));
        if (verbose) {
          error2.printStackTrace();
        }

        return new String[] {
          file.getName(),
          String.valueOf(inputSizeBytes),
          new String("0"),
          new String("N/A"),
          new String("失败(") + error2.getClass().getSimpleName() + new String(")")
        };
      }

      finishProcessingOnShutdown();
      if (printStream != null) {
        printStream.flush();
        printStream.close();
      }

      if (var11 != null) {
        String var29 =
            renameOutputWithSuffix(
                outputPath, var12 ? new String(".partial") : new String(".truncated"));
        OutputWriter.a(
            var29 != null ? var29 : outputPath, var12 ? new String("已中断") : new String("已截断"));
        if (var12) {
          System.out.println(
              new String("[") + file.getName() + new String("] 已中断（q）。已输出部分保留在: ") + var29);
        } else {
          System.out.println(
              new String("[")
                  + file.getName()
                  + new String("] 输出超过限制，已截断。可能的原因：控制流还原死循环或样本构造极端。请把样本反馈给开发者。"));
          System.out.println(new String("  原因: ") + var11);
          System.out.println(new String("  已输出部分保留在: ") + var29);
        }

        long var30 = OutputWriter.emittedLines();
        return new String[] {
          file.getName(),
          String.valueOf(inputSizeBytes),
          String.valueOf(var30),
          new String("N/A"),
          var12 ? new String("已中断") : new String("已截断")
        };
      } else {
        if (var13 && integrityReport != null) {
          OutputWriter.a(outputPath, new String("完成"));
          System.out.println(
              new String("[")
                  + file.getName()
                  + new String("] 疑似加密样本: ")
                  + integrityReport.suspiciousInstructionCount
                  + new String("/")
                  + integrityReport.instructionCount
                  + new String(" 条指令无法验证完整性（涉及 ")
                  + integrityReport.affectedPrototypeCount
                  + new String("/")
                  + integrityReport.prototypeCount
                  + new String(" 个函数）"));
          System.out.println(new String("  已降级为指令级伪代码（工具不做解密），加密指令以 ; [加密?] 标注: ") + outputPath);
          return new String[] {
            file.getName(),
            String.valueOf(inputSizeBytes),
            String.valueOf(OutputWriter.emittedLines()),
            new String("N/A"),
            new String("疑似加密")
          };
        }

        OutputWriter.a(outputPath, new String("完成"));

        try {
          var24 = countOutputLines(outputPath);
          String var28 = formatUnknownOpcodes();
          String var27 = checkLuaSyntax(outputPath);
          System.out.printf(
              new String("[%s] 输入: %d 字节, 输出: %d 行 (-> %s), 未知opcode: %s, luac验证: %s\n"),
              file.getName(),
              inputSizeBytes,
              var24,
              outputPath,
              var28,
              var27);
          return new String[] {
            file.getName(), String.valueOf(inputSizeBytes), String.valueOf(var24), var28, var27
          };
        } catch (Throwable error3) {
          System.err.println(
              new String("[")
                  + file.getName()
                  + new String("] 反编译失败: ")
                  + diagnosticMessage(error3));
          return new String[] {
            file.getName(),
            String.valueOf(inputSizeBytes),
            new String("0"),
            new String("N/A"),
            new String("失败(") + error3.getClass().getSimpleName() + new String(")")
          };
        }
      }
    } else {
      System.err.println(new String("错误：文件不存在或无法读取: ") + inputPath);
      return new String[] {
        file.getName(), new String("0"), new String("0"), new String("N/A"), new String("失败(不存在)")
      };
    }
  }

  private static int countOutputLines(String outputPath) {
    try {
      BufferedReader reader = new BufferedReader(new FileReader(outputPath));

      int var3;
      try {
        int var2 = 0;

        while (reader.readLine() != null) {
          var2++;
        }

        var3 = var2;
      } catch (Throwable error) {
        try {
          reader.close();
        } catch (Throwable error2) {
          error.addSuppressed(error2);
        }

        throw error;
      }

      reader.close();
      return var3;
    } catch (Exception var6) {
      return 0;
    }
  }

  private static String checkLuaSyntax(String sourcePath) {
    ArrayList compilerCandidates = new ArrayList();
    String environmentValue = System.getenv(new String("LUAC"));
    if (environmentValue != null && !environmentValue.isEmpty()) {
      compilerCandidates.add(environmentValue);
    }

    compilerCandidates.add(new String("luac"));
    compilerCandidates.add(new String("luac5.2"));
    compilerCandidates.add(new String("luac5.3"));

    for (String var4 : (Iterable<String>) (Iterable<?>) (compilerCandidates)) {
      try {
        ProcessBuilder processBuilder = new ProcessBuilder(var4, new String("-p"), sourcePath);
        processBuilder.redirectErrorStream(false);
        Process childProcess = processBuilder.start();
        InputStream inputStream = childProcess.getErrorStream();
        byte[] var8 = new byte[4096];
        int var9 = inputStream.read(var8);
        String var10 = var9 > 0 ? new String(var8, 0, var9, StandardCharsets.UTF_8) : "";
        int var11 = childProcess.waitFor();
        if (var11 == 0) {
          return new String("通过");
        }

        for (String var15 :
            new String[] {
              new String("'~'"),
              new String("'&'"),
              new String("'|'"),
              new String("'<<'"),
              new String("'>>'"),
              new String("'//'")
            }) {
          if (var10.contains(var15)) {
            return new String("跳过(GGLua位运算语法)");
          }
        }

        return new String("未通过");
      } catch (Exception ignored) {
      }
    }

    return new String("跳过(无luac)");
  }

  private static void printUsage() {
    System.out.println(
        new String("xl 反编译工具 (全自动版 v")
            + VERSION
            + new String(", 构建 ")
            + new String("2026-10-07 03:30")
            + new String(")"));
    System.out.println(new String("QQ 群：461241583"));
    System.out.println(new String("投喂即反编译：自动识别版本、自动适配头部、自动补全扩展指令、直接输出源码。\n"));
    System.out.println(new String("用法："));
    System.out.println(new String("  java -jar xl-反编译工具.jar                          # 进入交互菜单"));
    System.out.println(new String("  java -jar xl-反编译工具.jar <文件1.lua> [文件2.lua ...] [选项]   # 反编译"));
    System.out.println(
        new String("  java -jar xl-反编译工具.jar --disassemble <文件.lua> ...        # 拆卸（指令级伪代码）"));
    System.out.println(
        new String("  java -jar xl-反编译工具.jar --patch <字节码> --patch-spec spec.json  # 字节码补丁"));
    System.out.println(
        new String("  java -jar xl-反编译工具.jar --rebuild <拆卸文件.txt> [-o 输出]  # 反汇编组装（拆卸的逆操作）"));
    System.out.println(
        new String(
            "  java -jar xl-反编译工具.jar --assemble <源码.lua> [-o 输出]     # 源码重编译为 GGLua 字节码\n"));
    System.out.println(new String("选项："));
    System.out.println(
        new String("  --output-dir <目录>   指定输出源码的目录（默认在输入文件同目录下生成 <名>_decompiled.lua）"));
    System.out.println(new String("  --patch-spec <文件>   指定 --patch 的补丁规格 JSON"));
    System.out.println(
        new String("  -o <文件>             指定 --assemble 的输出文件（默认 <名>_assembled.luac）"));
    System.out.println(
        new String("  --max-output-lines N  输出行数上限（默认 5000000，0 = 无限制；超限保留 .truncated）"));
    System.out.println(new String("  --max-output-size N   输出大小上限 MB（默认 100，0 = 无限制）"));
    System.out.println(
        new String("  --nested-max-size N   内嵌字节码展开阈值 MB（默认 3，0 = 不限制；超过则保留原串并加注释，不递归反编译）"));
    System.out.println(new String("  --timeout N           处理超时秒数（默认 300，0 = 无限制）"));
    System.out.println(
        new String("  --collapse-repeats    折叠重复输出：连续相同语句(>=10 行)或两行交替(>=5 对)折叠为 for 循环（默认关闭）"));
    System.out.println(
        new String("  --compat-52           位运算降级：输出 bit32.*/math.floor 调用以兼容标准 Lua 5.2（默认关闭；"));
    System.out.println(
        new String(
            "                        默认输出 GGLua 原生位运算符 ~ & | << >> //，仅 GGLua 环境可执行，且为 64"
                + " 位无语义损失）"));
    System.out.println(new String("  （内置保护：单函数原型输出上限默认 1000000 行——实测正常大函数可输出超 10 万行，10 万会误伤；"));
    System.out.println(new String("    触发后跳过该原型剩余输出并打印提示行，正常样本不受影响）"));
    System.out.println(new String("  --verbose             显示详细执行与调试日志"));
    System.out.println(new String("  -h, --help            显示本帮助信息\n"));
    System.out.println(new String("支持版本："));
    System.out.println(new String("  Lua 5.0, Lua 5.1, Lua 5.2 (内置 5.3 位运算扩展 40..46), Lua 5.3"));
  }

  private static LuaPrototype readMainPrototype(String inputPath, ChunkParseOptions parseOptions)
      throws java.io.IOException {
    ByteBuffer buffer;
    label40:
    {
      RandomAccessFile chunkFile = new RandomAccessFile(inputPath, new String("r"));
      buffer = ByteBuffer.allocate((int) chunkFile.length());
      buffer.order(ByteOrder.LITTLE_ENDIAN);
      int length = (int) chunkFile.length();
      FileChannel channel = chunkFile.getChannel();
      {
        while (length > 0) {
          length -= channel.read(buffer);
        }

        ((Buffer) buffer).rewind();
        int signatureOffset = locateLuaSignature(buffer);
        if (signatureOffset <= 0) {
          break label40;
        }

        ((Buffer) buffer).position(signatureOffset);
        {
          break label40;
        }
      }
    }

    LuaChunk chunk = new LuaChunk(buffer, parseOptions);
    return chunk.mainPrototype;
  }

  private static int locateLuaSignature(ByteBuffer buffer) {
    byte[] luaSignature = new byte[] {27, 76, 117, 97};
    int scanLimit = Math.min(buffer.remaining(), 4096);
    int offset = 0;

    while (offset <= scanLimit - 4) {
      if (buffer.get(offset) == luaSignature[0]) {
        if (buffer.get(offset + 1) == luaSignature[1]) {
          if (buffer.get(offset + 2) == luaSignature[2]) {
            if (buffer.get(offset + 3) == luaSignature[3]) {
              return offset;
            }
          } else {
          }
        } else {
        }
      } else {
      }

      offset++;
    }

    return 0;
  }
}
