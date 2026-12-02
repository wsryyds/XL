package xl.disassemble;

import xl.bytecode.ChunkInteger;
import xl.bytecode.InstructionStream;
import xl.bytecode.LocalVariableInfo;
import xl.bytecode.LuaNil;
import xl.bytecode.LuaNumber;
import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaString;
import xl.bytecode.LuaValue;
import xl.bytecode.Opcode;
import xl.bytecode.UpvalueInfo;
import xl.output.OutputWriter;

public class Disassembler {
  private final LuaPrototype prototype;
  private final InstructionStream instructions;
  private static final int c = 200;
  private static final int d = 60;

  public Disassembler(LuaPrototype prototype) {
    this.prototype = prototype;
    this.instructions = new InstructionStream(prototype);
  }

  public void disassemble(OutputWriter writer) {
    this.disassemble(writer, InstructionIntegrityScanner.scan(this.prototype));
  }

  public void disassemble(OutputWriter writer, InstructionIntegrityReport integrityReport) {
    if (integrityReport != null) {
      if (integrityReport.hasSuspiciousInstructions()) {
        writer.writeLine(
            new String("-- [xl: 疑似加密样本: ")
                + integrityReport.suspiciousInstructionCount
                + new String("/")
                + integrityReport.instructionCount
                + new String(" 条指令无法验证完整性，涉及 ")
                + integrityReport.affectedPrototypeCount
                + new String("/")
                + integrityReport.prototypeCount
                + new String(" 个函数]"));
        writer.writeLine(new String("-- [xl: 工具不做解密（项目红线），加密指令以 ; [加密?] 标注，以下为指令级伪代码]"));
        writer.newline();
      } else {
      }
    }

    this.a(writer, new int[] {0}, integrityReport);
  }

  private void a(OutputWriter writer, int[] var2, InstructionIntegrityReport integrityReport) {
    Object var4 = var2[0]++;
    Integer var5 =
        integrityReport == null
            ? null
            : (Integer) integrityReport.suspiciousCountByPrototype.get(this.prototype);
    int var6 = var5 == null ? 0 : var5;
    this.a(writer, (int) var4, var6);

    for (LuaPrototype prototype : this.prototype.children) {
      new Disassembler(prototype).a(writer, var2, integrityReport);
    }
  }

  private void a(OutputWriter writer, int var2, int var3) {
    writer.writeLine(
        new String("=== 函数 #")
            + var2
            + new String(" | 参数: ")
            + this.prototype.parameterCount
            + new String(" | upvalue: ")
            + this.prototype.upvalues.length
            + new String(" | 指令数: ")
            + this.prototype.instructions.length
            + new String(" | 行定义: ")
            + this.prototype.firstLine
            + new String("..")
            + this.prototype.lastLine
            + new String(" | 栈: ")
            + this.prototype.maxStackSize
            + new String(" | 变参: ")
            + this.prototype.varargFlags
            + new String(" | 子函数: ")
            + this.prototype.children.length
            + (var3 > 0 ? new String(" | 可疑: ") + var3 + new String(" 条") : "")
            + new String(" ==="));
    this.b(writer);
    this.d(writer);
    this.c(writer);
    writer.writeLine(new String("指令:"));

    for (int index = 1; index <= this.prototype.instructions.length; index++) {
      if ((index & 4095) == 0) {
        OutputWriter.g();
      }

      writer.writeLine(new String("  ") + this.a(index, var3 > 0));
    }

    writer.newline();
  }

  private void b(OutputWriter writer) {
    writer.writeLine(new String("常量表:"));
    if (this.prototype.constants.length == 0) {
      writer.writeLine(new String("  （空）"));
    } else {
    }

    int constantIndex = 0;

    while (true) {
      if (constantIndex >= this.prototype.constants.length) {
        return;
      }

      LuaValue constantValue = this.prototype.constants[constantIndex];
      String var4;
      String var5;
      if (constantValue instanceof LuaString) {
        var4 = new String("字符串");
        var5 = this.a(((LuaString) constantValue).b());
      } else {
        if (constantValue instanceof LuaNumber) {
          var4 = new String("数字");
          var5 = constantValue.toString();
        } else {
          if (constantValue instanceof LuaNil) {
            var4 = new String("nil");
            var5 = new String("nil");
          } else {
            var4 = new String("布尔");
            var5 = constantValue.toString();
          }
        }
      }

      writer.writeLine(
          new String("  [")
              + (constantIndex + 1)
              + new String("] ")
              + var4
              + new String(" ")
              + var5);
      constantIndex++;
    }
  }

  private void c(OutputWriter writer) {
    String sourceName2 = this.prototype.sourceName != null ? this.prototype.sourceName.b() : "";
    int lineInfoCount = this.prototype.lineInfo == null ? 0 : this.prototype.lineInfo.a.a();
    int elementCount = this.prototype.locals == null ? 0 : this.prototype.locals.length;
    int upvalueNameCount =
        this.prototype.upvalueNames == null ? 0 : this.prototype.upvalueNames.a.a();
    writer.writeLine(
        new String("调试信息: 名 ")
            + this.a(sourceName2)
            + new String(" | 行号: ")
            + lineInfoCount
            + new String(" 条 | 局部: ")
            + elementCount
            + new String(" 个 | upvalue名: ")
            + upvalueNameCount
            + new String(" 个"));
    if (lineInfoCount > 0) {
      StringBuilder builder = new StringBuilder(new String("  行号表: "));

      for (int index = 0; index < lineInfoCount; index++) {
        if (index > 0) {
          builder.append(new String(","));
        }

        builder.append(((ChunkInteger) this.prototype.lineInfo.a(index)).a());
      }

      writer.writeLine(builder.toString());
    }

    for (int localIndex = 0; localIndex < elementCount; localIndex++) {
      LocalVariableInfo localInfo = this.prototype.locals[localIndex];
      writer.writeLine(
          new String("  局部变量: [")
              + (localIndex + 1)
              + new String("] ")
              + this.a(localInfo.nameBytes.b())
              + new String(" ")
              + localInfo.startPc
              + new String(" ")
              + localInfo.endPc);
    }

    for (int upvalueNameIndex = 0; upvalueNameIndex < upvalueNameCount; upvalueNameIndex++) {
      writer.writeLine(
          new String("  upvalue名: [")
              + (upvalueNameIndex + 1)
              + new String("] ")
              + this.a(((LuaString) this.prototype.upvalueNames.a(upvalueNameIndex)).b()));
    }
  }

  private void d(OutputWriter writer) {
    writer.writeLine(new String("upvalue 表:"));
    if (this.prototype.upvalues.length == 0) {
      writer.writeLine(new String("  （空）"));
    }

    for (int index = 0; index < this.prototype.upvalues.length; index++) {
      UpvalueInfo upvalue = this.prototype.upvalues[index];
      writer.writeLine(
          new String("  [")
              + (index + 1)
              + new String("] instack=")
              + (upvalue.inStack ? 1 : 0)
              + new String(" idx=")
              + upvalue.index);
    }
  }

  private String a(int pc, boolean var2) {
    int instructionWord = this.instructions.wordAt(pc);
    int opcodeNumber = this.instructions.opcodeNumberAt(pc);
    Opcode opcode = this.instructions.opcodeAt(pc);
    String opcodeName =
        opcode == Opcode.UNKNOWN ? new String("UNKNOWN_") + opcodeNumber : opcode.name();
    StringBuilder builder = new StringBuilder();
    builder.append(
        String.format(new String("0x%04X | %04d | %-9s | "), (pc - 1) * 4, pc, opcodeName));
    builder.append(String.format(new String("%-30s | "), this.a(opcode, pc)));
    builder.append(this.f(instructionWord));
    boolean var8 =
        var2
            && InstructionIntegrityScanner.isSuspiciousInstruction(
                this.prototype, this.instructions, pc);
    String var9 = this.c(opcode, pc);
    String var10 = this.b(opcode, pc);
    String var11 = this.d(opcode, pc);
    StringBuilder textBuilder = new StringBuilder();
    if (var8) {
      textBuilder.append(new String(" [加密?]"));
    }

    textBuilder.append(new String("  ; ")).append(var9);
    if (var10 != null) {
      textBuilder.append(new String(" ; ")).append(var10);
    }

    if (var11 != null) {
      textBuilder.append(new String(" ; ")).append(var11);
    }

    builder.append(textBuilder);
    return builder.toString();
  }

  private String a(Opcode opcode, int instructionPc) {
    int operandA = this.instructions.operandAAt(instructionPc);
    switch (opcode) {
      case MOVE:
        return this.e(operandA)
            + new String(" := ")
            + this.e(this.instructions.operandBAt(instructionPc));
      case LOADNIL:
        int operandB = this.instructions.operandBAt(instructionPc);
        return operandB == 0
            ? this.e(operandA) + new String(" := nil")
            : this.e(operandA)
                + new String("..")
                + this.e(operandA + operandB)
                + new String(" := nil");
      case LOADK:
        return this.e(operandA)
            + new String(" := ")
            + this.c(this.instructions.operandBxAt(instructionPc));
      case LOADKX:
        return this.e(operandA) + new String(" := K[A+EXTRAARG]");
      case LOADBOOL:
        return this.e(operandA)
            + new String(" := ")
            + (this.instructions.operandBAt(instructionPc) != 0);
      case GETUPVAL:
        return this.e(operandA)
            + new String(" := UpVal")
            + this.instructions.operandBAt(instructionPc);
      case SETUPVAL:
        return new String("UpVal")
            + this.instructions.operandBAt(instructionPc)
            + new String(" := ")
            + this.e(operandA);
      case GETTABUP:
        return this.e(operandA)
            + new String(" := UpVal")
            + this.instructions.operandBAt(instructionPc)
            + new String("[")
            + this.b(this.instructions.operandCAt(instructionPc))
            + new String("]");
      case GETTABLE:
        return this.e(operandA)
            + new String(" := ")
            + this.e(this.instructions.operandBAt(instructionPc))
            + new String("[")
            + this.b(this.instructions.operandCAt(instructionPc))
            + new String("]");
      case SETTABUP:
        return new String("UpVal")
            + operandA
            + new String("[")
            + this.b(this.instructions.operandBAt(instructionPc))
            + new String("] := ")
            + this.b(this.instructions.operandCAt(instructionPc));
      case SETTABLE:
        return this.e(this.instructions.operandBAt(instructionPc))
            + new String("[")
            + this.b(this.instructions.operandCAt(instructionPc))
            + new String("] := ")
            + this.e(operandA);
      case GETGLOBAL:
        return this.e(operandA)
            + new String(" := _G[")
            + this.c(this.instructions.operandBxAt(instructionPc))
            + new String("]");
      case SETGLOBAL:
        return new String("_G[")
            + this.c(this.instructions.operandBxAt(instructionPc))
            + new String("] := ")
            + this.e(operandA);
      case NEWTABLE:
      case NEWTABLE50:
        return this.e(operandA) + new String(" := {}");
      case SELF:
        return this.e(operandA + 1)
            + new String(" := ")
            + this.e(this.instructions.operandBAt(instructionPc))
            + new String("; ")
            + this.e(operandA)
            + new String(" := ")
            + this.e(this.instructions.operandBAt(instructionPc))
            + new String("[")
            + this.b(this.instructions.operandCAt(instructionPc))
            + new String("]");
      case ADD:
      case SUB:
      case MUL:
      case DIV:
      case MOD:
      case POW:
      case IDIV:
      case BAND:
      case BOR:
      case BXOR:
      case SHL:
      case SHR:
        return this.e(operandA)
            + new String(" := ")
            + this.b(this.instructions.operandBAt(instructionPc))
            + new String(" ")
            + this.a(opcode)
            + new String(" ")
            + this.b(this.instructions.operandCAt(instructionPc));
      case UNM:
        return this.e(operandA)
            + new String(" := -")
            + this.e(this.instructions.operandBAt(instructionPc));
      case NOT:
        return this.e(operandA)
            + new String(" := not ")
            + this.e(this.instructions.operandBAt(instructionPc));
      case LEN:
        return this.e(operandA)
            + new String(" := #")
            + this.e(this.instructions.operandBAt(instructionPc));
      case BNOT:
        return this.e(operandA)
            + new String(" := ~")
            + this.e(this.instructions.operandBAt(instructionPc));
      case CONCAT:
        int operandB2 = this.instructions.operandBAt(instructionPc);
        int operandC = this.instructions.operandCAt(instructionPc);
        StringBuilder builder = new StringBuilder();

        for (int index = operandB2; index <= operandC; index++) {
          if (index > operandB2) {
            builder.append(new String(" .. "));
          }

          builder.append(this.e(index));
        }

        return this.e(operandA) + new String(" := ") + builder;
      case EQ:
        return new String("if ")
            + this.b(this.instructions.operandBAt(instructionPc))
            + new String(" == ")
            + this.b(this.instructions.operandCAt(instructionPc))
            + new String(" then PC++");
      case LT:
        return new String("if ")
            + this.b(this.instructions.operandBAt(instructionPc))
            + new String(" < ")
            + this.b(this.instructions.operandCAt(instructionPc))
            + new String(" then PC++");
      case LE:
        return new String("if ")
            + this.b(this.instructions.operandBAt(instructionPc))
            + new String(" <= ")
            + this.b(this.instructions.operandCAt(instructionPc))
            + new String(" then PC++");
      case TEST:
      case TEST50:
        return new String("test ") + this.e(operandA);
      case TESTSET:
        return this.e(operandA)
            + new String(" := ")
            + this.b(this.instructions.operandBAt(instructionPc))
            + new String("; test");
      case CALL:
        int operandB3 = this.instructions.operandBAt(instructionPc);
        int operandC2 = this.instructions.operandCAt(instructionPc);
        String var6 =
            operandB3 == 0
                ? new String("...")
                : (operandB3 == 1 ? "" : this.a(operandA + 1, operandA + operandB3 - 1));
        if (operandC2 == 1) {
          return new String("call ") + this.e(operandA) + new String("(") + var6 + new String(")");
        }

        String var7 =
            operandC2 == 0
                ? this.e(operandA) + new String("..")
                : (operandC2 == 2
                    ? this.e(operandA)
                    : this.e(operandA) + new String("..") + this.e(operandA + operandC2 - 2));
        return var7
            + new String(" := ")
            + this.e(operandA)
            + new String("(")
            + var6
            + new String(")");
      case TAILCALL:
        int operandB4 = this.instructions.operandBAt(instructionPc);
        String var5 =
            operandB4 == 0
                ? new String("...")
                : (operandB4 == 1 ? "" : this.a(operandA + 1, operandA + operandB4 - 1));
        return new String("return ") + this.e(operandA) + new String("(") + var5 + new String(")");
      case RETURN:
        int operandB5 = this.instructions.operandBAt(instructionPc);
        if (operandB5 == 1) {
          return new String("return");
        } else {
          if (operandB5 == 0) {
            return new String("return ") + this.e(operandA) + new String("..");
          }

          return new String("return ") + this.a(operandA, operandA + operandB5 - 2);
        }
      case CLOSURE:
        return this.e(operandA)
            + new String(" := closure(原型 ")
            + this.instructions.operandBxAt(instructionPc)
            + new String(")");
      case VARARG:
        int operandB6 = this.instructions.operandBAt(instructionPc);
        if (operandB6 == 1) {
          return new String("（丢弃变参）");
        } else {
          if (operandB6 == 0) {
            return this.e(operandA) + new String(".. := vararg");
          }

          return this.a(operandA, operandA + operandB6 - 2) + new String(" := vararg");
        }
      case FORPREP:
        return new String("for-init ")
            + this.e(operandA)
            + new String("..")
            + this.e(operandA + 3)
            + new String("; goto ")
            + this.a(instructionPc);
      case FORLOOP:
        return new String("for-step ")
            + this.e(operandA)
            + new String("; 未完 goto ")
            + this.a(instructionPc);
      case TFORPREP:
        return new String("for-in 准备 ")
            + this.e(operandA)
            + new String("; goto ")
            + this.a(instructionPc);
      case TFORCALL:
        return new String("for-in 调用迭代器 ")
            + this.e(operandA)
            + new String(" -> ")
            + this.instructions.operandCAt(instructionPc)
            + new String(" 个值");
      case TFORLOOP:
        return new String("for-in 回写 ")
            + this.e(operandA)
            + new String("; 未完 goto ")
            + this.a(instructionPc);
      case SETLIST:
      case SETLIST50:
      case SETLISTO:
        int operandB7 = this.instructions.operandBAt(instructionPc);
        return operandB7 == 0
            ? this.e(operandA) + new String("[i] := R(A+1).. 栈顶")
            : this.e(operandA)
                + new String("[")
                + (operandB7 - 1)
                + new String(" 基] := ")
                + this.a(operandA + 1, operandA + operandB7 - 1);
      case CLOSE:
        return new String("close upvalue >= ") + this.e(operandA);
      case EXTRAARG:
        return new String("Ax=") + (this.instructions.wordAt(instructionPc) >>> 6);
      case JMP:
        return new String("goto ") + this.a(instructionPc);
      case UNKNOWN:
      default:
        return new String("???");
    }
  }

  private String a(Opcode opcode) {
    switch (opcode) {
      case ADD:
        return new String("+");
      case SUB:
        return new String("-");
      case MUL:
        return new String("*");
      case DIV:
        return new String("/");
      case MOD:
        return new String("%");
      case POW:
        return new String("^");
      case IDIV:
        return new String("//");
      case BAND:
        return new String("&");
      case BOR:
        return new String("|");
      case BXOR:
        return new String("~~");
      case SHL:
        return new String("<<");
      case SHR:
        return new String(">>");
      default:
        return opcode.name();
    }
  }

  private String a(int var1, int var2) {
    StringBuilder builder = new StringBuilder();
    int var4 = var1;
    {
      while (true) {
        if (var4 > var2) {
          return builder.toString();
        }

        if (var4 > var1) {
          builder.append(new String(", "));
        } else {
        }

        builder.append(this.e(var4));
        var4++;
      }
    }
  }

  private String a(int pc) {
    int var2 = pc + 1 + this.instructions.signedOperandBxAt(pc);
    if (var2 >= 1) {
      if (var2 <= this.prototype.instructions.length) {
        return new String("行 ")
            + var2
            + new String(" (0x")
            + String.format(new String("%04X"), (var2 - 1) * 4)
            + new String(")");
      }
    } else {
    }

    return new String("[出界 ") + var2 + new String("]");
  }

  private String b(Opcode opcode, int pc) {
    switch (opcode) {
      case LOADBOOL:
        return this.instructions.operandCAt(pc) != 0 ? new String("跳过下一条") : null;
      case EQ:
      case LT:
      case LE:
        return this.instructions.operandAAt(pc) == 0
            ? new String("成立则跳过下一条")
            : new String("不成立则跳过下一条");
      case TEST:
      case TEST50:
        return this.instructions.operandCAt(pc) != 0
            ? this.e(this.instructions.operandAAt(pc)) + new String(" 为假则跳过下一条")
            : this.e(this.instructions.operandAAt(pc)) + new String(" 为真则跳过下一条");
      case TESTSET:
        return this.instructions.operandCAt(pc) != 0
            ? this.b(this.instructions.operandBAt(pc))
                + new String(" 为假则跳过下一条，否则 ")
                + this.e(this.instructions.operandAAt(pc))
                + new String(" := ")
                + this.b(this.instructions.operandBAt(pc))
            : this.b(this.instructions.operandBAt(pc))
                + new String(" 为真则跳过下一条，否则 ")
                + this.e(this.instructions.operandAAt(pc))
                + new String(" := ")
                + this.b(this.instructions.operandBAt(pc));
      default:
        return null;
    }
  }

  private String b(int var1) {
    return var1 >= 256 ? this.c(var1 - 256) : this.e(var1);
  }

  private String c(int var1) {
    if (var1 >= 0) {
      if (var1 < this.prototype.constants.length) {
        LuaValue luaValue = this.prototype.constants[var1];
        if (luaValue instanceof LuaString) {
          String var3 = ((LuaString) luaValue).b();
          if (var3.length() > 60) {
            return this.a(var3.substring(0, 60))
                + new String("..(共 ")
                + var3.length()
                + new String(" 字符)");
          }

          return this.a(var3);
        }

        if (luaValue instanceof LuaNil) {
          return new String("nil");
        }

        return luaValue.toString();
      }
    } else {
    }

    return new String("K") + (var1 + 1) + new String("[出界]");
  }

  private String c(Opcode opcode, int pc) {
    int operandA = this.instructions.operandAAt(pc);
    switch (opcode) {
      case MOVE:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case LOADNIL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case LOADK:
        return new String("A=") + operandA + new String(" Bx=") + this.instructions.operandBxAt(pc);
      case LOADKX:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case LOADBOOL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case GETUPVAL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SETUPVAL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case GETTABUP:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case GETTABLE:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SETTABUP:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SETTABLE:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case GETGLOBAL:
        return new String("A=") + operandA + new String(" Bx=") + this.instructions.operandBxAt(pc);
      case SETGLOBAL:
        return new String("A=") + operandA + new String(" Bx=") + this.instructions.operandBxAt(pc);
      case NEWTABLE:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case NEWTABLE50:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SELF:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case ADD:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SUB:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case MUL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case DIV:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case MOD:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case POW:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case IDIV:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case BAND:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case BOR:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case BXOR:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SHL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SHR:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case UNM:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case NOT:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case LEN:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case BNOT:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case CONCAT:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case EQ:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case LT:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case LE:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case TEST:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case TEST50:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case TESTSET:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case CALL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case TAILCALL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case RETURN:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case CLOSURE:
        return new String("A=") + operandA + new String(" Bx=") + this.instructions.operandBxAt(pc);
      case VARARG:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case FORPREP:
        return new String("A=")
            + operandA
            + new String(" sBx=")
            + this.instructions.signedOperandBxAt(pc);
      case FORLOOP:
        return new String("A=")
            + operandA
            + new String(" sBx=")
            + this.instructions.signedOperandBxAt(pc);
      case TFORPREP:
        return new String("A=")
            + operandA
            + new String(" sBx=")
            + this.instructions.signedOperandBxAt(pc);
      case TFORCALL:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case TFORLOOP:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SETLIST:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SETLIST50:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case SETLISTO:
        return new String("A=") + operandA + new String(" Bx=") + this.instructions.operandBxAt(pc);
      case CLOSE:
        return new String("A=")
            + operandA
            + new String(" B=")
            + this.instructions.operandBAt(pc)
            + new String(" C=")
            + this.instructions.operandCAt(pc);
      case EXTRAARG:
        return new String("Ax=") + (this.instructions.wordAt(pc) >>> 6);
      case JMP:
        return new String("sBx=") + this.instructions.signedOperandBxAt(pc);
      case UNKNOWN:
        break;
      default:
    }

    return new String("A=")
        + operandA
        + new String(" B=")
        + this.instructions.operandBAt(pc)
        + new String(" C=")
        + this.instructions.operandCAt(pc);
  }

  private String d(Opcode opcode, int pc) {
    switch (opcode) {
      case IDIV:
        return new String("等价 ")
            + this.d(this.instructions.operandBAt(pc))
            + new String(" // ")
            + this.d(this.instructions.operandCAt(pc));
      case BAND:
        return new String("等价 ")
            + this.d(this.instructions.operandBAt(pc))
            + new String(" & ")
            + this.d(this.instructions.operandCAt(pc));
      case BOR:
        return new String("等价 ")
            + this.d(this.instructions.operandBAt(pc))
            + new String(" | ")
            + this.d(this.instructions.operandCAt(pc));
      case BXOR:
        return new String("等价 ")
            + this.d(this.instructions.operandBAt(pc))
            + new String(" ~ ")
            + this.d(this.instructions.operandCAt(pc));
      case SHL:
        return new String("等价 ")
            + this.d(this.instructions.operandBAt(pc))
            + new String(" << ")
            + this.d(this.instructions.operandCAt(pc));
      case SHR:
        return new String("等价 ")
            + this.d(this.instructions.operandBAt(pc))
            + new String(" >> ")
            + this.d(this.instructions.operandCAt(pc));
      case UNM:
        return null;
      case NOT:
        return null;
      case LEN:
        return null;
      case BNOT:
        return new String("等价 ~") + this.e(this.instructions.operandBAt(pc));
      case CONCAT:
        return null;
      case EQ:
        return null;
      case LT:
        return null;
      case LE:
        return null;
      case TEST:
        return null;
      case TEST50:
        return null;
      case TESTSET:
        return null;
      case CALL:
        return null;
      case TAILCALL:
        return null;
      case RETURN:
        return null;
      case CLOSURE:
        return null;
      case VARARG:
        return null;
      case FORPREP:
        break;
      case FORLOOP:
        int var3 = pc + 1 + this.instructions.signedOperandBxAt(pc);
        if (var3 >= 1) {
          if (var3 <= this.prototype.instructions.length) {
            return new String("回跳 => 0x")
                + String.format(new String("%04X"), (var3 - 1) * 4)
                + new String(" (行 ")
                + var3
                + new String(")");
          }
        } else {
        }

        return new String("回跳 => [出界 ") + var3 + new String("]");
      case TFORPREP:
        break;
      case TFORCALL:
        return null;
      case TFORLOOP:
        return null;
      case SETLIST:
        return null;
      case SETLIST50:
        return null;
      case SETLISTO:
        return null;
      case CLOSE:
        return null;
      case EXTRAARG:
        return null;
      case JMP:
        break;
      default:
        return null;
    }

    int var5 = pc + 1 + this.instructions.signedOperandBxAt(pc);
    if (var5 >= 1) {
      if (var5 <= this.prototype.instructions.length) {
        return new String("跳转 => 0x")
            + String.format(new String("%04X"), (var5 - 1) * 4)
            + new String(" (行 ")
            + var5
            + new String(")");
      }
    } else {
    }

    return new String("跳转 => [出界 ") + var5 + new String("]");
  }

  private String d(int var1) {
    if (var1 >= 256) {
      return new String("K") + (var1 - 256);
    } else {
      return new String("R") + var1;
    }
  }

  private String e(int var1) {
    return new String("R") + var1;
  }

  private String f(int var1) {
    return String.format(
        new String("%02X %02X %02X %02X"),
        var1 & 0xFF,
        var1 >> 8 & 0xFF,
        var1 >> 16 & 0xFF,
        var1 >>> 24 & 0xFF);
  }

  private String a(String var1) {
    StringBuilder builder = new StringBuilder(new String("\""));
    int var3 = 0;

    while (true) {
      if (var3 >= var1.length()) {
        builder.append('"');
        return builder.toString();
      }

      label91:
      {
        char character = var1.charAt(var3);
        if (character >= ' ') {
          if (character < 127) {
            if (character != '"') {
              if (character != '\\') {
                builder.append(character);

                break label91;
              }
            } else {
            }
          } else {
          }
        } else {
        }

        if (character == '"') {
          builder.append(new String("\\\""));
        } else {
          if (character == '\\') {
            builder.append(new String("\\\\"));
          } else {
            if (character == '\n') {
              builder.append(new String("\\n"));
            } else {
              if (character == '\r') {
                builder.append(new String("\\r"));
              } else {
                if (character == '\t') {
                  builder.append(new String("\\t"));
                } else {
                  String var5 = String.valueOf((int) character);

                  while (var5.length() < 3) {
                    var5 = new String("0") + var5;
                  }

                  builder.append('\\').append(var5);
                }
              }
            }
          }
        }
      }

      var3++;
    }
  }
}
