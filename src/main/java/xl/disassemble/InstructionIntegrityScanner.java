package xl.disassemble;

import xl.bytecode.InstructionStream;
import xl.bytecode.LuaPrototype;
import xl.bytecode.Opcode;
import xl.bytecode.OpcodeTable;

public final class InstructionIntegrityScanner {
  private InstructionIntegrityScanner() {}

  public static InstructionIntegrityReport scan(LuaPrototype prototype) {
    InstructionIntegrityReport integrityReport = new InstructionIntegrityReport();
    if (prototype != null && prototype.instructions != null) {
      scanPrototype(prototype, integrityReport);
    }

    return integrityReport;
  }

  private static void scanPrototype(
      LuaPrototype prototype, InstructionIntegrityReport integrityReport) {
    integrityReport.prototypeCount++;
    int var2 = 0;
    InstructionStream instructions = new InstructionStream(prototype);
    int elementCount = prototype.instructions.length;
    int var5 = 1;

    while (var5 <= elementCount) {
      integrityReport.instructionCount++;
      if (isSuspiciousInstruction(prototype, instructions, var5)) {
        var2++;
      } else {
      }

      var5++;
    }

    if (var2 > 0) {
      integrityReport.affectedPrototypeCount++;
    } else {
    }

    integrityReport.suspiciousInstructionCount += var2;
    integrityReport.suspiciousCountByPrototype.put(prototype, var2);
    LuaPrototype[] prototypes = prototype.children;
    int elementCount2 = prototypes.length;
    int var7 = 0;
    {
      while (true) {
        if (var7 >= elementCount2) {
          return;
        }

        LuaPrototype prototype2 = prototypes[var7];
        scanPrototype(prototype2, integrityReport);
        var7++;
      }
    }
  }

  public static boolean isSuspiciousInstruction(
      LuaPrototype prototype, InstructionStream instructions, int pc) {
    OpcodeTable var3 = prototype.chunk.version.opcodeTable();
    Opcode opcode = var3.lookupOpcode(instructions.opcodeNumberAt(pc));
    if (opcode == null) {
      return true;
    }

    if (opcode != Opcode.SETTABUP) {
      if (opcode != Opcode.EXTRAARG) {
        if (instructions.operandAAt(pc) >= prototype.maxStackSize) {
          return true;
        }
      } else {
      }
    } else {
    }

    label110:
    {
      switch (opcode) {
        case JMP:
          break;
        case FORLOOP:
          break;
        case FORPREP:
          break;
        case TFORPREP:
          break;
        case CLOSURE:
          if (instructions.operandBxAt(pc) >= prototype.children.length) {
            return true;
          }

          return false;
        case LOADK:
          if (instructions.operandBxAt(pc) >= prototype.constants.length) {
            return true;
          }

          return false;
        case GETUPVAL:
          break label110;
        case SETUPVAL:
          break label110;
        case GETTABUP:
          break label110;
        case SETTABUP:
          if (instructions.operandAAt(pc) >= prototype.upvalues.length) {
            return true;
          }

          return false;
        default:
          return false;
      }

      int var5 = pc + 1 + instructions.signedOperandBxAt(pc);
      if (var5 < 1) {
        return true;
      }

      if (var5 > prototype.instructions.length) {
        return true;
      }

      return false;
    }

    if (instructions.operandBAt(pc) >= prototype.upvalues.length) {
      return true;
    } else {
      return false;
    }
  }
}
