package xl.patch;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import xl.bytecode.ChunkInteger;
import xl.bytecode.ChunkParseOptions;
import xl.bytecode.LocalVariableInfo;
import xl.bytecode.Lua52ChunkWriter;
import xl.bytecode.LuaBoolean;
import xl.bytecode.LuaChunk;
import xl.bytecode.LuaNil;
import xl.bytecode.LuaNumber;
import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaString;
import xl.bytecode.LuaValue;
import xl.bytecode.Opcode;
import xl.bytecode.OpcodeTable;
import xl.bytecode.ParsedList;
import xl.bytecode.SizeT;
import xl.decompile.Decompiler;
import xl.output.OutputWriter;

public class BytecodePatcher {
  public static List applyPatchSpec(String var0, String var1) throws java.io.IOException {
    File file = new File(var0);
    if (file.exists() && file.isFile()) {
      File file2 = new File(var1);
      if (file2.exists() && file2.isFile()) {
        String var4 = new String(Files.readAllBytes(file2.toPath()), new String("UTF-8"));

        Object var5;
        try {
          var5 = JsonReader.parse(var4);
        } catch (JsonParseException error) {
          throw new BytecodePatchException(new String("spec.json 解析失败: ") + error.getMessage());
        }

        if (!(var5 instanceof Map)) {
          throw new BytecodePatchException(new String("spec.json 顶层必须是对象 {\"patches\": [...]}"));
        }

        Object var6 = ((Map) var5).get(new String("patches"));
        if (!(var6 instanceof List)) {
          throw new BytecodePatchException(new String("spec.json 缺少 patches 数组"));
        }

        List var7 = (List) var6;
        if (var7.isEmpty()) {
          throw new BytecodePatchException(new String("spec.json 的 patches 数组为空"));
        }

        LuaChunk chunk = a(file);
        List var9 = a(chunk.mainPrototype);
        ArrayList var10 = new ArrayList();
        int var11 = 0;

        for (Object var13 : var7) {
          var11++;
          if (!(var13 instanceof Map)) {
            throw new BytecodePatchException(new String("第 ") + var11 + new String(" 个补丁必须是对象"));
          }

          Map var14 = (Map) var13;
          var10.add(a(var11, var14, var9, chunk));
        }

        byte[] var19 = Lua52ChunkWriter.a(chunk.mainPrototype);
        String parentDirectory = file.getParent();
        String fileName = file.getName();
        if (fileName.endsWith(new String(".lua")) || fileName.endsWith(new String(".luac"))) {
          fileName = fileName.substring(0, fileName.lastIndexOf(46));
        }

        String var15 =
            (parentDirectory == null ? "" : parentDirectory + File.separator)
                + fileName
                + new String("_patched.lua");
        FileOutputStream fileOutput = new FileOutputStream(var15);
        fileOutput.write(var19);
        fileOutput.close();
        return a(new File(var15), var10);
      } else {
        throw new BytecodePatchException(new String("补丁规格文件不存在或无法读取: ") + var1);
      }
    } else {
      throw new BytecodePatchException(new String("输入文件不存在或无法读取: ") + var0);
    }
  }

  private static LuaChunk a(File file) throws java.io.IOException {
    RandomAccessFile randomAccessFile = new RandomAccessFile(file, new String("r"));
    ByteBuffer buffer = ByteBuffer.allocate((int) randomAccessFile.length());
    buffer.order(ByteOrder.LITTLE_ENDIAN);
    int length = (int) randomAccessFile.length();
    FileChannel channel = randomAccessFile.getChannel();

    while (length > 0) {
      length -= channel.read(buffer);
    }

    randomAccessFile.close();
    ((Buffer) buffer).rewind();

    try {
      return new LuaChunk(buffer, new ChunkParseOptions());
    } catch (RuntimeException error) {
      throw new BytecodePatchException(
          new String("字节码解析失败: ")
              + (error.getMessage() == null
                  ? error.getClass().getSimpleName()
                  : error.getMessage()));
    }
  }

  private static List a(LuaPrototype prototype) {
    ArrayList var1 = new ArrayList();
    a(prototype, var1);
    return var1;
  }

  private static void a(LuaPrototype prototype, List var1) {
    var1.add(prototype);
    LuaPrototype[] prototypes = prototype.children;
    int elementCount = prototypes.length;
    int var4 = 0;

    while (var4 < elementCount) {
      LuaPrototype prototype2 = prototypes[var4];
      a(prototype2, var1);
      var4++;
    }
  }

  private static LuaPrototype a(int var0, Map var1, List var2) {
    Object var3 = var1.get(new String("proto"));
    if (!(var3 instanceof Long)) {
      throw new BytecodePatchException(new String("第 ") + var0 + new String(" 个补丁缺少数字字段 proto"));
    }

    int var4 = (int) ((Long) var3).longValue();
    if (var4 >= 0) {
      if (var4 < var2.size()) {
        return (LuaPrototype) var2.get(var4);
      }
    } else {
    }

    throw new BytecodePatchException(
        new String("第 ")
            + var0
            + new String(" 个补丁: proto 索引越界: ")
            + var4
            + new String("（有效范围 0-")
            + (var2.size() - 1)
            + new String("）"));
  }

  private static int a(int var0, Map var1, LuaPrototype prototype) {
    Object var3 = var1.get(new String("pc"));
    if (!(var3 instanceof Long)) {
      throw new BytecodePatchException(new String("第 ") + var0 + new String(" 个补丁缺少数字字段 pc"));
    }

    int var4 = (int) ((Long) var3).longValue();
    if (var4 >= 1) {
      if (var4 <= prototype.instructions.length) {
        return var4;
      }
    } else {
    }

    throw new BytecodePatchException(
        new String("第 ")
            + var0
            + new String(" 个补丁: pc 越界: ")
            + var4
            + new String("（该原型共 ")
            + prototype.instructions.length
            + new String(" 条指令，有效范围 1-")
            + prototype.instructions.length
            + new String("）"));
  }

  private static AppliedPatch a(int var0, Map var1, List var2, LuaChunk chunk) {
    Object var4 = var1.get(new String("type"));
    if (!(var4 instanceof String)) {
      throw new BytecodePatchException(new String("第 ") + var0 + new String(" 个补丁缺少字符串字段 type"));
    }

    String var5 = (String) var4;
    LuaPrototype prototype = a(var0, var1, var2);
    String var7 = var5;
    byte var8 = -1;
    switch (var7.hashCode()) {
      case -1010638002:
        if (var7.equals(new String("opcode"))) {
          var8 = 2;
        } else {
        }
        break;
      case -567811164:
        if (var7.equals(new String("constant"))) {
          var8 = 0;
        } else {
        }
        break;
      case -536029898:
        if (var7.equals(new String("proto_clear"))) {
          var8 = 3;
        } else {
        }
        break;
      case 301526158:
        if (var7.equals(new String("instruction"))) {
          var8 = 1;
        } else {
        }
        break;
      default:
    }

    switch (var8) {
      case 0:
        return a(var0, var1, prototype, var2);
      case 1:
        return b(var0, var1, prototype, var2);
      case 2:
        return a(var0, var1, prototype, var2, chunk);
      case 3:
        return a(var0, prototype, var2, chunk);
      default:
        throw new BytecodePatchException(
            new String("第 ")
                + var0
                + new String(" 个补丁: 不支持的 type: ")
                + var5
                + new String("（支持 constant / instruction / opcode / proto_clear）"));
    }
  }

  private static AppliedPatch a(int var0, Map var1, LuaPrototype prototype, List var3) {
    Object var4 = var1.get(new String("index"));
    if (!(var4 instanceof Long)) {
      throw new BytecodePatchException(new String("第 ") + var0 + new String(" 个补丁缺少数字字段 index"));
    }

    int var5 = (int) ((Long) var4).longValue();
    if (var5 >= 1 && var5 <= prototype.constants.length) {
      if (!var1.containsKey(new String("old"))) {
        throw new BytecodePatchException(
            new String("第 ") + var0 + new String(" 个补丁: 常量补丁缺少 old 字段"));
      }

      if (!var1.containsKey(new String("new"))) {
        throw new BytecodePatchException(
            new String("第 ") + var0 + new String(" 个补丁: 常量补丁缺少 new 字段"));
      }

      LuaValue luaValue = prototype.constants[var5 - 1];
      Object var7 = var1.get(new String("old"));
      if (var7 instanceof String) {
        if (!(luaValue instanceof LuaString) || !((LuaString) luaValue).b().equals(var7)) {
          throw new BytecodePatchException(
              new String("第 ")
                  + var0
                  + new String(" 个补丁: 常量 #")
                  + var5
                  + new String(" 与 old 不符: 期望字符串 \"")
                  + var7
                  + new String("\"，实际 ")
                  + a(luaValue));
        }
      } else if (var7 instanceof Boolean) {
        if (!(luaValue instanceof LuaBoolean) || !luaValue.toString().equals(var7.toString())) {
          throw new BytecodePatchException(
              new String("第 ")
                  + var0
                  + new String(" 个补丁: 常量 #")
                  + var5
                  + new String(" 与 old 不符: 期望布尔 ")
                  + var7
                  + new String("，实际 ")
                  + a(luaValue));
        }
      } else if (var7 instanceof Number) {
        if (!(luaValue instanceof LuaNumber)
            || Double.compare(
                    luaValue instanceof LuaNumber ? ((LuaNumber) luaValue).a() : 0.0,
                    ((Number) var7).doubleValue())
                != 0) {
          throw new BytecodePatchException(
              new String("第 ")
                  + var0
                  + new String(" 个补丁: 常量 #")
                  + var5
                  + new String(" 与 old 不符: 期望数字 ")
                  + var7
                  + new String("，实际 ")
                  + a(luaValue));
        }
      } else {
        if (var7 != null) {
          throw new BytecodePatchException(
              new String("第 ")
                  + var0
                  + new String(" 个补丁: old 字段类型不支持: ")
                  + var7.getClass().getSimpleName());
        }

        if (!(luaValue instanceof LuaNil)) {
          throw new BytecodePatchException(
              new String("第 ")
                  + var0
                  + new String(" 个补丁: 常量 #")
                  + var5
                  + new String(" 与 old 不符: 期望 nil，实际 ")
                  + a(luaValue));
        }
      }

      Object var8 = var1.get(new String("new"));
      LuaValue luaValue2;
      String var10;
      if (var8 instanceof String) {
        String var11 = (String) var8;
        luaValue2 = new LuaString(new SizeT(var11.length() + 1), var11 + new String("\u0000"));
        var10 = new String("\"") + var11 + new String("\"");
      } else if (var8 instanceof Double) {
        luaValue2 = LuaNumber.a((Double) var8);
        var10 = var8.toString();
      } else if (var8 instanceof Long) {
        long var13 = (Long) var8;
        if (var13 <= 2147483647L && var13 >= -2147483648L) {
          luaValue2 = LuaNumber.a((int) var13);
        } else {
          luaValue2 = LuaNumber.a(var13);
        }

        var10 = var8.toString();
      } else if (var8 instanceof Boolean) {
        luaValue2 = (Boolean) var8 ? LuaBoolean.a : LuaBoolean.b;
        var10 = var8.toString();
      } else {
        if (var8 != null) {
          throw new BytecodePatchException(
              new String("第 ")
                  + var0
                  + new String(" 个补丁: new 字段类型不支持: ")
                  + var8.getClass().getSimpleName());
        }

        luaValue2 = LuaNil.a;
        var10 = new String("nil");
      }

      prototype.constants[var5 - 1] = luaValue2;
      String var14 =
          new String("常量 原型#")
              + var3.indexOf(prototype)
              + new String(" [")
              + var5
              + new String("] -> ")
              + var10;
      return new AppliedPatch(
          var14,
          var3.indexOf(prototype),
          prototype,
          0,
          var5,
          luaValue2,
          -1,
          -1,
          var8 instanceof String ? (LuaString) luaValue2 : null);
    } else {
      throw new BytecodePatchException(
          new String("第 ")
              + var0
              + new String(" 个补丁: 常量索引越界: ")
              + var5
              + new String("（原型 #")
              + var3.indexOf(prototype)
              + new String(" 共 ")
              + prototype.constants.length
              + new String(" 个常量，有效范围 1-")
              + prototype.constants.length
              + new String("）"));
    }
  }

  private static AppliedPatch b(int var0, Map var1, LuaPrototype prototype, List var3) {
    int var4 = a(var0, var1, prototype);
    Object var5 = var1.get(new String("field"));
    Object var6 = var1.get(new String("new"));
    if (!(var5 instanceof String)) {
      throw new BytecodePatchException(
          new String("第 ") + var0 + new String(" 个补丁: 缺少字符串字段 field（A/B/C/Bx/sBx）"));
    }

    if (!(var6 instanceof Long)) {
      throw new BytecodePatchException(new String("第 ") + var0 + new String(" 个补丁: 缺少数字字段 new"));
    }

    String var7;
    int var8;
    int var10;
    label105:
    {
      var7 = (String) var5;
      var8 = (int) ((Long) var6).longValue();
      int var9 = prototype.instructions[var4 - 1];
      String var11 = var7;
      byte var12 = -1;
      switch (var11.hashCode()) {
        case 65:
          if (var11.equals(new String("A"))) {
            var12 = 0;
          } else {
          }
          break;
        case 66:
          if (var11.equals(new String("B"))) {
            var12 = 1;
          } else {
          }
          break;
        case 67:
          if (var11.equals(new String("C"))) {
            var12 = 2;
          } else {
          }
          break;
        case 2166:
          if (var11.equals(new String("Bx"))) {
            var12 = 3;
          } else {
          }
          break;
        case 112681:
          if (var11.equals(new String("sBx"))) {
            var12 = 4;
          } else {
          }
          break;
        default:
      }

      switch (var12) {
        case 0:
          a(var0, var7, var8, 0, 255);
          var10 = var9 & -16321 | var8 << 6;
          {
            break label105;
          }

        case 1:
          a(var0, var7, var8, 0, 511);
          var10 = var9 & 8388607 | var8 << 23;
          {
            break label105;
          }

        case 2:
          a(var0, var7, var8, 0, 511);
          var10 = var9 & -8372225 | var8 << 14;

          break label105;
        case 3:
          a(var0, var7, var8, 0, 262143);
          var10 = var9 & 16383 | var8 << 14;

          break label105;
        case 4:
          a(var0, var7, var8, -131071, 131072);
          var10 = var9 & 16383 | var8 + 131071 << 14;
          {
            break label105;
          }

        default:
          throw new BytecodePatchException(
              new String("第 ")
                  + var0
                  + new String(" 个补丁: 不支持的字段名: ")
                  + var7
                  + new String("（支持 A/B/C/Bx/sBx）"));
      }
    }

    prototype.instructions[var4 - 1] = var10;
    String var14 =
        new String("指令 原型#")
            + var3.indexOf(prototype)
            + new String(" pc=")
            + var4
            + new String(" ")
            + var7
            + new String("=")
            + var8;
    return new AppliedPatch(
        var14, var3.indexOf(prototype), prototype, var4, -1, null, var10, -1, null);
  }

  private static AppliedPatch a(
      int var0, Map var1, LuaPrototype prototype, List var3, LuaChunk chunk) {
    int var5 = a(var0, var1, prototype);
    Object var6 = var1.get(new String("new"));
    if (!(var6 instanceof String)) {
      throw new BytecodePatchException(
          new String("第 ") + var0 + new String(" 个补丁: 缺少字符串字段 new（目标 opcode 名）"));
    }

    String var7 = (String) var6;
    Opcode opcode = null;
    Opcode[] var9 = Opcode.allOpcodes();
    int elementCount = var9.length;
    int var11 = 0;

    while (true) {
      if (var11 < elementCount) {
        Opcode opcode2 = var9[var11];
        if (!opcode2.name().equals(var7)) {
          var11++;
          {
            continue;
          }
        }

        opcode = opcode2;
      } else {
      }

      if (opcode == null) {
        throw new BytecodePatchException(
            new String("第 ") + var0 + new String(" 个补丁: 未知 opcode 名: ") + var7);
      }

      OpcodeTable var16 = chunk.version.opcodeTable();
      elementCount = prototype.instructions[var5 - 1] & 63;
      Opcode opcode3 = var16.lookupOpcode(elementCount);
      if (opcode3 == null) {
        throw new BytecodePatchException(
            new String("第 ")
                + var0
                + new String(" 个补丁: pc=")
                + var5
                + new String(" 处是未知 opcode ")
                + elementCount
                + new String("，无法确认操作数格式，禁止替换"));
      }

      if (opcode3 == Opcode.UNKNOWN) {
        throw new BytecodePatchException(
            new String("第 ")
                + var0
                + new String(" 个补丁: pc=")
                + var5
                + new String(" 处是未知 opcode ")
                + elementCount
                + new String("，无法确认操作数格式，禁止替换"));
      }

      if (opcode3.operandFormat() != opcode.operandFormat()) {
        throw new BytecodePatchException(
            new String("第 ")
                + var0
                + new String(" 个补丁: 操作数格式不兼容: ")
                + opcode3.name()
                + new String(" 是 ")
                + opcode3.operandFormat()
                + new String(" 格式，")
                + opcode.name()
                + new String(" 是 ")
                + opcode.operandFormat()
                + new String(" 格式"));
      }

      int var19 = -1;
      int var13 = 0;

      while (true) {
        if (var13 >= 47) {
          break;
        }

        if (var16.lookupOpcode(var13) == opcode) {
          var19 = var13;

          break;
        }

        var13++;
      }

      if (var19 < 0) {
        throw new BytecodePatchException(
            new String("第 ") + var0 + new String(" 个补丁: 当前版本 (0x52) 不支持 opcode ") + var7);
      }

      var13 = prototype.instructions[var5 - 1] & -64 | var19;
      prototype.instructions[var5 - 1] = var13;
      String var14 =
          new String("opcode 原型#")
              + var3.indexOf(prototype)
              + new String(" pc=")
              + var5
              + new String(" ")
              + opcode3.name()
              + new String(" -> ")
              + opcode.name();
      return new AppliedPatch(
          var14, var3.indexOf(prototype), prototype, var5, -1, null, var13, var19, null);
    }
  }

  private static AppliedPatch a(int var0, LuaPrototype prototype, List var2, LuaChunk chunk) {
    OpcodeTable var4 = chunk.version.opcodeTable();
    int var5 = -1;
    int var6 = 0;
    {
      while (true) {
        if (var6 >= 47) {
          break;
        }

        if (var4.lookupOpcode(var6) == Opcode.RETURN) {
          var5 = var6;

          break;
        }

        var6++;
      }

      if (var5 < 0) {
        throw new BytecodePatchException(
            new String("第 ") + var0 + new String(" 个补丁: 当前版本不支持 RETURN"));
      }

      var6 = var5 | 8388608;
      prototype.instructions = new int[] {var6};
      if (prototype.lineInfo != null) {
        if (prototype.lineInfo.a.a() > 0) {
          prototype.lineInfo =
              new ParsedList(
                  new ChunkInteger(1),
                  Collections.singletonList((ChunkInteger) prototype.lineInfo.a(0)));
        } else {
        }
      }

      int elementCount = prototype.instructions.length;
      ArrayList var8 = new ArrayList();
      int var9 = 0;

      while (true) {
        if (var9 >= prototype.locals.length) {
          prototype.locals = (LocalVariableInfo[]) var8.toArray(new LocalVariableInfo[var8.size()]);
          String var15 =
              new String("原型清空 原型#")
                  + var2.indexOf(prototype)
                  + new String("（指令 ")
                  + prototype.instructions.length
                  + new String(" 条 -> 1 条 RETURN）");
          return new AppliedPatch(
              var15, var2.indexOf(prototype), prototype, 1, -1, null, var6, var5, null);
        }

        label88:
        {
          LocalVariableInfo localInfo = prototype.locals[var9];
          if (var9 >= prototype.parameterCount) {
            if (localInfo.startPc > elementCount) {
              break label88;
            }
          } else {
          }

          int var11 = Math.min(localInfo.startPc, elementCount);
          int var12 = Math.max(Math.min(localInfo.endPc, elementCount), var11);
          var8.add(
              new LocalVariableInfo(
                  localInfo.nameBytes, new ChunkInteger(var11), new ChunkInteger(var12)));
        }

        var9++;
      }
    }
  }

  private static void a(int var0, String var1, int var2, int var3, int var4) {
    if (var2 >= var3) {
      if (var2 <= var4) {
        return;
      }
    } else {
    }

    throw new BytecodePatchException(
        new String("第 ")
            + var0
            + new String(" 个补丁: ")
            + var1
            + new String(" 超出范围: ")
            + var2
            + new String("（有效范围 ")
            + var3
            + new String("-")
            + var4
            + new String("）"));
  }

  private static String a(LuaValue luaValue) {
    if (luaValue instanceof LuaNil) {
      return new String("nil");
    } else {
      if (luaValue instanceof LuaBoolean) {
        return new String("布尔 ") + luaValue.toString();
      } else {
        if (luaValue instanceof LuaNumber) {
          return new String("数字 ") + luaValue.toString();
        } else {
          if (luaValue instanceof LuaString) {
            return new String("字符串 \"") + ((LuaString) luaValue).b() + new String("\"");
          } else {
            return luaValue.getClass().getSimpleName();
          }
        }
      }
    }
  }

  private static List a(File file, List var1) throws java.io.IOException {
    LuaChunk chunk = a(file);
    List var3 = a(chunk.mainPrototype);
    ArrayList var4 = new ArrayList();
    int var5 = 0;

    for (AppliedPatch appliedPatch : (Iterable<AppliedPatch>) (Iterable<?>) (var1)) {
      boolean var8;
      if (appliedPatch.e > 0) {
        LuaValue luaValue = ((LuaPrototype) var3.get(appliedPatch.b)).constants[appliedPatch.e - 1];
        if (appliedPatch.i != null) {
          var8 =
              luaValue instanceof LuaString
                  && ((LuaString) luaValue).b().equals(appliedPatch.i.b());
        } else if (appliedPatch.f instanceof LuaNumber) {
          var8 =
              luaValue instanceof LuaNumber
                  && Double.compare(((LuaNumber) luaValue).a(), ((LuaNumber) appliedPatch.f).a())
                      == 0;
        } else {
          var8 = luaValue == appliedPatch.f;
        }
      } else if (appliedPatch.h >= 0) {
        var8 =
            (((LuaPrototype) var3.get(appliedPatch.b)).instructions[appliedPatch.d - 1] & 63)
                == appliedPatch.h;
      } else if (appliedPatch.d > 0) {
        var8 =
            ((LuaPrototype) var3.get(appliedPatch.b)).instructions[appliedPatch.d - 1]
                == appliedPatch.g;
      } else {
        var8 = ((LuaPrototype) var3.get(appliedPatch.b)).instructions.length == 1;
      }

      if (var8) {
        var5++;
      }

      var4.add(
          String.format(
              new String("  [%s] %s"),
              var8 ? new String("生效") : new String("未生效"),
              appliedPatch.a));
    }

    String var11;
    try {
      Decompiler decompiler = new Decompiler(chunk.mainPrototype);
      decompiler.analyze();
      ByteArrayOutputStream outputBytes = new ByteArrayOutputStream();
      PrintStream printStream = new PrintStream(outputBytes, true, new String("UTF-8"));
      decompiler.emitSource(new OutputWriter(new PatchVerificationPrintSink(printStream)));
      printStream.flush();
      var11 =
          new String("反编译还原成功（")
              + new String(outputBytes.toByteArray(), new String("UTF-8"))
                  .split(new String("\n"))
                  .length
              + new String(" 行）");
    } catch (Throwable error) {
      var11 =
          new String("警告: 反编译未能完成（")
              + (error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage())
              + new String("）——补丁可能影响代码结构");
    }

    var4.add(
        new String("校验: ") + var5 + new String("/") + var1.size() + new String(" 生效, ") + var11);
    return var4;
  }
}
