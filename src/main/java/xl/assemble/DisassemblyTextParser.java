package xl.assemble;

import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import xl.bytecode.ChunkInteger;
import xl.bytecode.ChunkParseOptions;
import xl.bytecode.LocalVariableInfo;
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
import xl.bytecode.UpvalueInfo;

class DisassemblyTextParser {
  final List a;
  int b = 0;
  int c = 82;
  int d = 0;
  int e = 1;
  int f = 4;
  int g = 4;
  int h = 4;
  int i = 8;
  int j = 0;
  List k = new ArrayList();
  LuaChunk l = null;
  Map m = null;
  List n = new ArrayList();
  DisassemblyPrototypeBuilder o = null;
  int p = 0;
  int q = 0;
  int r = 0;
  int s = 0;
  int t = 0;

  DisassemblyTextParser(List var1) {
    this.a = var1;
  }

  void a() {
    while (true) {
      if (this.b >= this.a.size()) {
        if (this.n.isEmpty()) {
          throw new IllegalStateException(new String("拆卸文件中没有函数定义（不是有效的拆卸输出，或来自旧版工具）"));
        }

        return;
      }

      String var1 = (String) this.a.get(this.b++);
      String var2 = var1.trim();
      if (!var2.isEmpty()) {
        if (!var2.startsWith(new String("--拆卸格式:"))) {
          if (!var2.startsWith(new String("--头部:"))) {
            if (var2.startsWith(new String("--头部偏移:"))) {
              this.t = Integer.parseInt(var2.substring(new String("--头部偏移:").length()).trim());
            } else {
              if (var2.startsWith(new String("--前缀:"))) {
                String[] var8 =
                    var2.substring(new String("--前缀:").length()).trim().split(new String("\\s+"));
                int elementCount = var8.length;
                int var5 = 0;

                while (var5 < elementCount) {
                  String var6 = var8[var5];
                  if (!var6.isEmpty()) {
                    this.k.add(Integer.parseInt(var6, 16));
                  } else {
                  }

                  var5++;
                }
              } else {
                if (var2.startsWith(new String("--"))) {
                } else {
                  if (var2.startsWith(new String("=== 函数 #"))) {
                    this.b(var2);
                  } else {
                    if (var2.equals(new String("常量表:"))) {
                    } else {
                      if (var2.equals(new String("upvalue 表:"))) {
                      } else {
                        if (var2.equals(new String("指令:"))) {
                        } else {
                          if (var2.startsWith(new String("调试信息:"))) {
                            this.e(var2);
                          } else {
                            if (var2.startsWith(new String("行号表:"))) {
                              this.f(var2);
                            } else {
                              if (var2.startsWith(new String("局部变量:"))) {
                                this.g(var2);
                              } else {
                                if (var2.startsWith(new String("upvalue名:"))) {
                                  this.h(var2);
                                } else {
                                  if (var2.startsWith(new String("["))) {
                                    if (var2.contains(new String("instack="))) {
                                      this.d(var2);
                                    } else {
                                      this.c(var2);
                                    }
                                  } else {
                                    if (var2.startsWith(new String("0x"))) {
                                      if (this.o != null) {
                                        this.i(var2);

                                        continue;
                                      }
                                    } else {
                                    }
                                  }
                                }
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }
              }
            }
          } else {
            this.a(var2.substring(new String("--头部:").length()).trim());
          }
        } else {
          String var3 = var2.substring(new String("--拆卸格式:").length()).trim();
          if (!var3.equals(new String("2"))) {
            throw new IllegalStateException(
                new String("不支持的拆卸格式版本 ") + var3 + new String("（需要格式 2；请用当前版本工具重新拆卸）"));
          }
        }
      } else {
      }
    }
  }

  void a(String var1) {
    this.c = this.a(var1, new String("版本="));
    this.d = this.b(var1, new String("格式="));
    this.e = this.b(var1, new String("小端="));
    this.f = this.b(var1, new String("整数="));
    this.g = this.b(var1, new String("size_t="));
    this.h = this.b(var1, new String("指令="));
    this.i = this.b(var1, new String("数字="));
    this.j = this.b(var1, new String("整型数字="));
    this.b();
  }

  int a(String var1, String var2) {
    String var3 = this.c(var1, var2);
    return var3.startsWith(new String("0x"))
        ? Integer.parseInt(var3.substring(2), 16)
        : Integer.parseInt(var3);
  }

  int b(String var1, String var2) {
    return Integer.parseInt(this.c(var1, var2).trim());
  }

  String c(String var1, String var2) {
    int offset = var1.indexOf(var2);
    if (offset < 0) {
      throw new IllegalStateException(new String("头部行缺少字段 ") + var2);
    }

    int length = offset + var2.length();
    int var5 = length;

    while (true) {
      if (var5 < var1.length()) {
        if (var1.charAt(var5) != ' ') {
          var5++;

          continue;
        }

        break;
      }

      break;
    }

    return var1.substring(length, var5);
  }

  void b() {
    if (this.c != 82) {
      throw new IllegalStateException(
          new String("反汇编组装仅支持 Lua 5.2 (0x52)，拆卸记录的版本是 0x") + Integer.toHexString(this.c));
    }

    if (this.e != 1) {
      throw new IllegalStateException(new String("仅支持小端字节码（拆卸记录 小端=") + this.e + new String("）"));
    }

    byte[] var1 = new byte[18];
    var1[0] = DisassemblyReassembler.a()[0];
    var1[1] = DisassemblyReassembler.a()[1];
    var1[2] = DisassemblyReassembler.a()[2];
    var1[3] = DisassemblyReassembler.a()[3];
    var1[4] = (byte) this.c;
    var1[5] = (byte) this.d;
    var1[6] = (byte) this.e;
    var1[7] = (byte) this.f;
    var1[8] = (byte) this.g;
    var1[9] = (byte) this.h;
    var1[10] = (byte) this.i;
    var1[11] = (byte) this.j;
    int var2 = 0;
    {
      while (true) {
        if (var2 >= 6) {
          byte[] var9 = new byte[39 + this.g];
          ByteBuffer buffer = ByteBuffer.wrap(var9).order(ByteOrder.LITTLE_ENDIAN);
          buffer.putInt(0);
          buffer.putInt(0);
          buffer.put((byte) 0);
          buffer.put((byte) 0);
          buffer.put((byte) 2);
          buffer.putInt(0);
          buffer.putInt(0);
          buffer.putInt(0);
          buffer.putInt(0);
          this.a(buffer, 0);
          buffer.putInt(0);
          buffer.putInt(0);
          buffer.putInt(0);
          ByteBuffer buffer2 =
              ByteBuffer.allocate(var1.length + var9.length).order(ByteOrder.LITTLE_ENDIAN);
          buffer2.put(var1);
          buffer2.put(var9);
          ((Buffer) buffer2).rewind();
          this.l = new LuaChunk(buffer2, new ChunkParseOptions());
          this.m = new HashMap();
          OpcodeTable var5 = this.l.version.opcodeTable();
          int var6 = 0;

          while (var6 < 256) {
            Opcode opcode = var5.lookupOpcode(var6);
            if (opcode != null) {
              if (!this.m.containsKey(opcode)) {
                this.m.put(opcode, var6);
              } else {
              }
            }

            var6++;
          }

          return;
        }

        var1[12 + var2] = DisassemblyReassembler.b()[var2];
        var2++;
      }
    }
  }

  void a(ByteBuffer buffer, int var2) {
    switch (this.g) {
      case 1:
        buffer.put((byte) var2);
        {
          return;
        }

      case 2:
        buffer.putShort((short) var2);
        {
          return;
        }

      case 3:
        throw new IllegalStateException(new String("不支持的 size_t: ") + this.g);
      case 4:
        buffer.putInt(var2);
        {
          return;
        }

      case 5:
        throw new IllegalStateException(new String("不支持的 size_t: ") + this.g);
      case 6:
        throw new IllegalStateException(new String("不支持的 size_t: ") + this.g);
      case 7:
        throw new IllegalStateException(new String("不支持的 size_t: ") + this.g);
      case 8:
        buffer.putLong(var2);

        return;
      default:
        throw new IllegalStateException(new String("不支持的 size_t: ") + this.g);
    }
  }

  void b(String var1) {
    this.o = new DisassemblyPrototypeBuilder();
    this.o.a = DisassemblyReassembler.b(var1, new String("参数: "));
    this.o.b = DisassemblyReassembler.b(var1, new String("upvalue: "));
    this.o.c = DisassemblyReassembler.b(var1, new String("指令数: "));
    String var2 = DisassemblyReassembler.c(var1, new String("行定义: "));
    int offset = var2.indexOf(new String(".."));
    this.o.e = Integer.parseInt(var2.substring(0, offset).trim());
    this.o.f = Integer.parseInt(var2.substring(offset + 2).trim());
    this.o.h = DisassemblyReassembler.b(var1, new String("栈: "));
    this.o.g = DisassemblyReassembler.b(var1, new String("变参: "));
    this.o.d = DisassemblyReassembler.b(var1, new String("子函数: "));
    this.o.i = new int[this.o.c];
    this.n.add(this.o);
  }

  void c(String var1) {
    int var2 = Integer.parseInt(var1.substring(1, var1.indexOf(93)).trim());
    String var3 = var1.substring(var1.indexOf(93) + 2);
    LuaValue luaValue;
    if (var3.startsWith(new String("字符串 "))) {
      String var5 = DisassemblyReassembler.a(var3.substring(new String("字符串 ").length()));
      luaValue = new LuaString(new SizeT(var5.length() + 1), var5 + new String("\u0000"));
    } else if (var3.startsWith(new String("数字 "))) {
      luaValue = LuaNumber.a(Double.parseDouble(var3.substring(new String("数字 ").length()).trim()));
    } else if (var3.startsWith(new String("布尔 "))) {
      luaValue =
          var3.substring(new String("布尔 ").length()).trim().equals(new String("true"))
              ? LuaBoolean.a
              : LuaBoolean.b;
    } else {
      if (!var3.startsWith(new String("nil"))) {
        throw new IllegalStateException(new String("无法解析常量行: ") + var1);
      }

      luaValue = LuaNil.a;
    }

    while (this.o.k.size() < var2 - 1) {
      this.o.k.add(LuaNil.a);
    }

    this.o.k.add(luaValue);
  }

  void d(String var1) {
    int offset = var1.indexOf(new String("instack="));
    int offset2 = var1.indexOf(new String(" idx="));
    if (offset >= 0) {
      if (offset2 >= 0) {
        UpvalueInfo upvalue = new UpvalueInfo();
        upvalue.inStack =
            var1.substring(offset + new String("instack=").length(), offset2)
                .trim()
                .equals(new String("1"));
        upvalue.index =
            Integer.parseInt(var1.substring(offset2 + new String(" idx=").length()).trim());
        this.o.l.add(upvalue);
        return;
      }
    } else {
    }

    throw new IllegalStateException(new String("无法解析 upvalue 行: ") + var1);
  }

  void e(String var1) {
    int offset = var1.indexOf(new String("名 "));
    int lastOffset = var1.lastIndexOf(new String(" | 行号: "));
    if (offset >= 0) {
      if (lastOffset >= 0) {
        this.o.m = DisassemblyReassembler.a(var1.substring(offset + 2, lastOffset).trim());
        String var4 = var1.substring(lastOffset);
        this.q = DisassemblyReassembler.b(var4, new String("行号: "));
        this.r = DisassemblyReassembler.b(var4, new String("局部: "));
        this.s = DisassemblyReassembler.b(var4, new String("upvalue名: "));
        if (this.q > 0) {
          this.o.n = new int[this.q];
        } else {
        }

        return;
      }
    } else {
    }

    throw new IllegalStateException(new String("无法解析调试信息行: ") + var1);
  }

  void f(String var1) {
    String var2 = var1.substring(new String("行号表: ").length()).trim();
    String[] var3 = var2.split(new String(","));
    int var4 = 0;

    while (true) {
      if (var4 < var3.length) {
        if (this.o.o < this.o.n.length) {
          this.o.n[this.o.o++] = Integer.parseInt(var3[var4].trim());
          var4++;

          continue;
        }

        break;
      }

      break;
    }
  }

  void g(String var1) {
    int offset = var1.indexOf(34);
    int lastOffset = var1.lastIndexOf(34);
    if (offset >= 0) {
      if (lastOffset > offset) {
        String var4 = DisassemblyReassembler.a(var1.substring(offset, lastOffset + 1));
        String[] var5 = var1.substring(lastOffset + 1).trim().split(new String("\\s+"));
        if (var5.length < 2) {
          throw new IllegalStateException(new String("局部变量行缺少 start/end: ") + var1);
        }

        int var6 = Integer.parseInt(var5[0]);
        int var7 = Integer.parseInt(var5[1]);
        this.o.p.add(
            new LocalVariableInfo(
                new LuaString(new SizeT(var4.length() + 1), var4 + new String("\u0000")),
                new ChunkInteger(var6),
                new ChunkInteger(var7)));
        return;
      }
    } else {
    }

    throw new IllegalStateException(new String("无法解析局部变量行: ") + var1);
  }

  void h(String var1) {
    int offset = var1.indexOf(93);
    this.o.q.add(DisassemblyReassembler.a(var1.substring(offset + 2).trim()));
  }

  void i(String var1) {
    int offset = var1.indexOf(124);
    int offset2 = var1.indexOf(124, offset + 1);
    int offset3 = var1.indexOf(124, offset2 + 1);
    if (offset >= 0 && offset2 >= 0 && offset3 >= 0) {
      String var5 = var1.substring(offset2 + 1, offset3).trim();
      String var6 = var1.substring(offset3 + 1);
      Matcher matcher2 =
          Pattern.compile(
                  new String(
                      "\\|\\s*([0-9A-Fa-f]{2}) ([0-9A-Fa-f]{2}) ([0-9A-Fa-f]{2})"
                          + " ([0-9A-Fa-f]{2})\\s*(?:;\\s*(.*))?\\s*$"))
              .matcher(var6);
      if (!matcher2.find()) {
        throw new IllegalStateException(new String("指令行缺少原始字节列: ") + var1);
      }

      int var8 =
          Integer.parseInt(matcher2.group(1), 16)
              | Integer.parseInt(matcher2.group(2), 16) << 8
              | Integer.parseInt(matcher2.group(3), 16) << 16
              | Integer.parseInt(matcher2.group(4), 16) << 24;
      String var9 = matcher2.group(5) == null ? "" : matcher2.group(5);
      int var10 = this.d(var5, var9);
      if (var10 == var8) {
        this.o.i[this.o.j++] = var8;
      } else {
        this.o.i[this.o.j++] = var10;
        this.p++;
      }
    } else {
      throw new IllegalStateException(new String("无法解析指令行: ") + var1);
    }
  }

  int d(String var1, String var2) {
    int var3;
    if (var1.startsWith(new String("UNKNOWN_"))) {
      var3 = Integer.parseInt(var1.substring(new String("UNKNOWN_").length()));
    } else {
      Integer var4 = (Integer) this.m.get(Opcode.opcodeByName(var1));
      if (var4 == null) {
        throw new IllegalStateException(new String("opcode ") + var1 + new String(" 不在当前版本映射表中"));
      }

      var3 = var4;
    }

    int var13 = DisassemblyReassembler.d(var2, new String("A="));
    int var5 = DisassemblyReassembler.d(var2, new String("B="));
    int var6 = DisassemblyReassembler.d(var2, new String("C="));
    int var7 = DisassemblyReassembler.d(var2, new String("Bx="));
    int var8 = DisassemblyReassembler.d(var2, new String("sBx="));
    int var9 = DisassemblyReassembler.d(var2, new String("Ax="));
    String var10 = var1;
    byte var11 = -1;
    switch (var10.hashCode()) {
      case -2085092241:
        if (var10.equals(new String("SETLISTO"))) {
          var11 = 6;
        } else {
        }
        break;
      case -1026646970:
        if (var10.equals(new String("EXTRAARG"))) {
          var11 = 1;
        } else {
        }
        break;
      case -353862043:
        if (var10.equals(new String("SETGLOBAL"))) {
          var11 = 4;
        } else {
        }
        break;
      case -139244967:
        if (var10.equals(new String("GETGLOBAL"))) {
          var11 = 3;
        } else {
        }
        break;
      case 73581:
        if (var10.equals(new String("JMP"))) {
          var11 = 0;
        } else {
        }
        break;
      case 40522445:
        if (var10.equals(new String("FORLOOP"))) {
          var11 = 8;
        } else {
        }
        break;
      case 40644182:
        if (var10.equals(new String("FORPREP"))) {
          var11 = 7;
        } else {
        }
        break;
      case 72605733:
        if (var10.equals(new String("LOADK"))) {
          var11 = 2;
        } else {
        }
        break;
      case 407824258:
        if (var10.equals(new String("TFORPREP"))) {
          var11 = 9;
        } else {
        }
        break;
      case 1584535067:
        if (var10.equals(new String("CLOSURE"))) {
          var11 = 5;
        } else {
        }
        break;
      default:
    }

    switch (var11) {
      case 0:
        return var3 | var8 + 131071 << 14;
      case 1:
        return var3 | var9 << 6;
      case 2:
        return var3 | var13 << 6 | var7 << 14;
      case 3:
        return var3 | var13 << 6 | var7 << 14;
      case 4:
        return var3 | var13 << 6 | var7 << 14;
      case 5:
        return var3 | var13 << 6 | var7 << 14;
      case 6:
        return var3 | var13 << 6 | var7 << 14;
      case 7:
        break;
      case 8:
        break;
      case 9:
        break;
      default:
        return var3 | var13 << 6 | var6 << 14 | var5 << 23;
    }

    return var3 | var13 << 6 | var8 + 131071 << 14;
  }

  LuaPrototype c() {
    LuaPrototype prototype = this.a((DisassemblyPrototypeBuilder) this.n.get(0));
    ArrayList var2 = new ArrayList();
    var2.add(new ParsedPrototype(prototype, ((DisassemblyPrototypeBuilder) this.n.get(0)).d));
    int var3 = 1;

    while (var3 < this.n.size()) {
      while (true) {
        if (!var2.isEmpty()) {
          if (((ParsedPrototype) var2.get(var2.size() - 1)).c
              >= ((ParsedPrototype) var2.get(var2.size() - 1)).b) {
            var2.remove(var2.size() - 1);

            continue;
          }

          break;
        }

        break;
      }

      if (var2.isEmpty()) {
        throw new IllegalStateException(new String("函数树结构错误：子函数计数与实际不符（拆卸文件损坏？）"));
      }

      ParsedPrototype parsedPrototype = (ParsedPrototype) var2.get(var2.size() - 1);
      LuaPrototype prototype2 = this.a((DisassemblyPrototypeBuilder) this.n.get(var3));
      parsedPrototype.a.children[parsedPrototype.c++] = prototype2;
      var2.add(new ParsedPrototype(prototype2, ((DisassemblyPrototypeBuilder) this.n.get(var3)).d));
      var3++;
    }

    while (true) {
      if (!var2.isEmpty()) {
        if (((ParsedPrototype) var2.get(var2.size() - 1)).c
            >= ((ParsedPrototype) var2.get(var2.size() - 1)).b) {
          var2.remove(var2.size() - 1);

          continue;
        }

        break;
      }

      break;
    }

    if (!var2.isEmpty()) {
      throw new IllegalStateException(new String("函数树结构错误：仍有未挂满的父函数（子函数计数缺失）"));
    } else {
      this.a(prototype);
      return prototype;
    }
  }

  LuaPrototype a(DisassemblyPrototypeBuilder prototypeBuilder) {
    if (this.l == null) {
      throw new IllegalStateException(new String("拆卸文件缺少头部信息行（--头部:），无法确定字节码布局"));
    }

    UpvalueInfo[] upvalues = prototypeBuilder.l.toArray(new UpvalueInfo[0]);
    ParsedList parsedList = null;
    if (prototypeBuilder.n != null && prototypeBuilder.n.length > 0) {
      ChunkInteger[] chunkIntegers = new ChunkInteger[prototypeBuilder.n.length];

      for (int index = 0; index < chunkIntegers.length; index++) {
        chunkIntegers[index] = new ChunkInteger(prototypeBuilder.n[index]);
      }

      parsedList =
          new ParsedList(
              new ChunkInteger(chunkIntegers.length),
              new ArrayList<>(Arrays.asList(chunkIntegers)));
    }

    ParsedList parsedList2 = null;
    if (!prototypeBuilder.q.isEmpty()) {
      ArrayList var9 = new ArrayList();

      for (String var7 : (Iterable<String>) (Iterable<?>) (prototypeBuilder.q)) {
        var9.add(new LuaString(new SizeT(var7.length() + 1), var7 + new String("\u0000")));
      }

      parsedList2 = new ParsedList(new ChunkInteger(var9.size()), var9);
    }

    LuaPrototype prototype =
        new LuaPrototype(
            this.l,
            prototypeBuilder.i,
            prototypeBuilder.p.toArray(new LocalVariableInfo[0]),
            prototypeBuilder.k.toArray(new LuaValue[0]),
            upvalues,
            new LuaPrototype[prototypeBuilder.d],
            prototypeBuilder.h,
            prototypeBuilder.b,
            prototypeBuilder.a,
            prototypeBuilder.g);
    prototype.firstLine = prototypeBuilder.e;
    prototype.lastLine = prototypeBuilder.f;
    prototype.lineInfo = parsedList;
    prototype.upvalueNames = parsedList2;
    prototype.sourceName =
        prototypeBuilder.m.isEmpty()
            ? null
            : new LuaString(
                new SizeT(prototypeBuilder.m.length() + 1),
                prototypeBuilder.m + new String("\u0000"));
    return prototype;
  }

  void a(LuaPrototype prototype) {
    prototype.strippedDebugInfo =
        (prototype.lineInfo == null || prototype.lineInfo.a.a() == 0)
            && prototype.locals.length == 0
            && (prototype.upvalueNames == null || prototype.upvalueNames.a.a() == 0)
            && (prototype.sourceName == null || prototype.sourceName.b().isEmpty());

    for (LuaPrototype prototype2 : prototype.children) {
      this.a(prototype2);
    }
  }
}
