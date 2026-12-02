package xl.decompile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import xl.bytecode.InstructionStream;
import xl.bytecode.LuaPrototype;
import xl.bytecode.Opcode;
import xl.bytecode.UpvalueInfo;

public class LocalVariableAnalyzer {
  static boolean a = false;
  static String b = new String("?");
  static int c = 0;

  private static void a(
      List accessesByRegister, int registerIndex, int instructionPc, boolean isWrite) {
    ((List) accessesByRegister.get(registerIndex)).add(new RegisterAccess(instructionPc, isWrite));
  }

  static String a(List registerAccesses, boolean[] jumpInstructions, int[] var2, boolean[] var3) {
    int size = registerAccesses.size();
    if (size == 0) {
      return null;
    }

    int accessIndex = 0;

    while (accessIndex < size) {
      RegisterAccess writeAccess = (RegisterAccess) registerAccesses.get(accessIndex);
      if (!writeAccess.b) {
        return new String("read-before-write@") + writeAccess.a;
      }

      int writePc = writeAccess.a;
      int readAccessIndex = accessIndex + 1;
      int readCount = 0;
      int lastReadPc = -1;

      while (readAccessIndex < size
          && !((RegisterAccess) registerAccesses.get(readAccessIndex)).b) {
        if (((RegisterAccess) registerAccesses.get(readAccessIndex)).a != writePc) {
          readCount++;
          lastReadPc = ((RegisterAccess) registerAccesses.get(readAccessIndex)).a;
        }

        readAccessIndex++;
      }

      if (readCount == 0) {
        return readAccessIndex >= size ? null : new String("write-overwrite@") + writePc;
      }

      if (readCount > 1 && (var3 == null || !var3[writePc])) {
        return new String("multi-read(") + readCount + new String(")@") + writePc;
      }

      if (jumpInstructions != null) {
        for (int index = writePc + 1; index <= lastReadPc; index++) {
          if (jumpInstructions[index]) {
            return new String("jump-in-range@") + index;
          }
        }
      }

      accessIndex = readAccessIndex;
    }

    return null;
  }

  public static LocalDeclaration[] a(Decompiler decompiler, int parameterCount, int registerCount) {
    InstructionStream instructions = new InstructionStream(decompiler.prototype);
    int instructionCount = instructions.length();
    a = System.getenv(new String("XL_VF_DEBUG")) != null;
    ArrayList accessesByRegister = new ArrayList(registerCount);

    for (int index = 0; index < registerCount; index++) {
      accessesByRegister.add(new ArrayList());
    }

    boolean[] var34 = new boolean[registerCount];
    String[] declarationReasons = new String[registerCount];
    boolean[] var8 = new boolean[registerCount];
    boolean[] var9 = new boolean[instructionCount];
    boolean[] var10 = new boolean[instructionCount + 2];
    int var11 = 0;
    int var12 = 0;
    int var13 = 0;
    boolean[] var14 = new boolean[instructionCount + 2];
    int[] var15 = new int[instructionCount + 2];
    Arrays.fill(var15, -1);
    boolean[] var16 = new boolean[instructionCount + 2];

    label578:
    for (int classificationPc = 1; classificationPc <= instructionCount; classificationPc++) {
      switch (instructions.opcodeAt(classificationPc)) {
        case MOVE:
        case LOADK:
        case LOADKX:
        case LOADBOOL:
        case GETUPVAL:
        case GETTABUP:
        case GETTABLE:
          var16[classificationPc] = true;
          break;
      }
    }

    for (int instructionPc = 1; instructionPc <= instructionCount; instructionPc++) {
      if (!var9[instructionPc - 1]) {
        if (a) {
          b = instructions.opcodeAt(instructionPc).toString() + new String("@") + instructionPc;
        }

        int operandA = instructions.operandAAt(instructionPc);
        int operandB = instructions.operandBAt(instructionPc);
        int operandC = instructions.operandCAt(instructionPc);
        int operandBx = instructions.operandBxAt(instructionPc);
        switch (instructions.opcodeAt(instructionPc)) {
          case MOVE:
            a(accessesByRegister, operandA, instructionPc, true);
            if (!a(operandB)) {
              a(accessesByRegister, operandB, instructionPc, false);
            }
            break;
          case LOADK:
          case LOADKX:
            a(accessesByRegister, operandA, instructionPc, true);
            var10[instructionPc] = true;
            break;
          case LOADBOOL:
            a(accessesByRegister, operandA, instructionPc, true);
            if (operandC != 0 && !var34[operandA]) {
              var34[operandA] = true;
              declarationReasons[operandA] = new String("booljump@") + instructionPc;
              var13++;
            }
            break;
          case GETUPVAL:
            a(accessesByRegister, operandA, instructionPc, true);
            break;
          case GETTABUP:
            a(accessesByRegister, operandA, instructionPc, true);
            if (!a(operandC)) {
              a(accessesByRegister, operandC, instructionPc, false);
            }
            break;
          case GETTABLE:
            a(accessesByRegister, operandA, instructionPc, true);
            if (!a(operandB)) {
              a(accessesByRegister, operandB, instructionPc, false);
            }

            if (!a(operandC)) {
              a(accessesByRegister, operandC, instructionPc, false);
            }
            break;
          case LOADNIL:
            int var56 =
                instructions.opcodeAt(instructionPc) == Opcode.LOADNIL
                        && decompiler.prototype.chunk.version.d()
                    ? operandB
                    : operandA + operandB;

            for (int var65 = operandA; var65 <= var56; var65++) {
              a(accessesByRegister, var65, instructionPc, true);
            }
            break;
          case GETGLOBAL:
            a(accessesByRegister, operandA, instructionPc, true);
            break;
          case SETUPVAL:
            a(accessesByRegister, operandA, instructionPc, false);
            break;
          case SETTABUP:
            if (!a(operandB)) {
              a(accessesByRegister, operandB, instructionPc, false);
            }

            if (!a(operandC)) {
              a(accessesByRegister, operandC, instructionPc, false);
            }
            break;
          case SETGLOBAL:
            a(accessesByRegister, operandB, instructionPc, false);
            break;
          case SETTABLE:
            if (!a(operandB)) {
              a(accessesByRegister, operandB, instructionPc, false);
            }

            if (!a(operandC)) {
              a(accessesByRegister, operandC, instructionPc, false);
            }

            a(accessesByRegister, operandA, instructionPc, false);
            break;
          case NEWTABLE:
          case NEWTABLE50:
            a(accessesByRegister, operandA, instructionPc, true);
            break;
          case SELF:
            a(accessesByRegister, operandA, instructionPc, true);
            a(accessesByRegister, operandA + 1, instructionPc, true);
            a(accessesByRegister, operandB, instructionPc, false);
            if (!a(operandC)) {
              a(accessesByRegister, operandC, instructionPc, false);
            }
            break;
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
            a(accessesByRegister, operandA, instructionPc, true);
            if (!a(operandB)) {
              a(accessesByRegister, operandB, instructionPc, false);
            }

            if (!a(operandC)) {
              a(accessesByRegister, operandC, instructionPc, false);
            }
            break;
          case UNM:
          case NOT:
          case LEN:
          case BNOT:
            a(accessesByRegister, operandA, instructionPc, true);
            a(accessesByRegister, operandB, instructionPc, false);
            break;
          case CONCAT:
            for (int var55 = operandB; var55 <= operandC; var55++) {
              a(accessesByRegister, var55, instructionPc, false);
            }

            a(accessesByRegister, operandA, instructionPc, true);
            break;
          case SETLIST50:
          case SETLISTO:
            int var54 = operandBx % 32;
            a(accessesByRegister, operandA, instructionPc, false);

            for (int var64 = operandA + 1;
                var64 <= operandA + var54 + 1 && var64 < registerCount;
                var64++) {
              a(accessesByRegister, var64, instructionPc, false);
            }
            break;
          case SETLIST:
            int var53 = operandB;
            if (var53 == 0) {
              var53 = registerCount - operandA - 1;
            }

            a(accessesByRegister, operandA, instructionPc, false);

            for (int var63 = operandA + 1;
                var63 <= operandA + var53 && var63 < registerCount;
                var63++) {
              a(accessesByRegister, var63, instructionPc, false);
            }
            break;
          case JMP:
            var14[instructionPc] = true;
            var15[instructionPc] =
                instructionPc + 1 + instructions.signedOperandBxAt(instructionPc);
            break;
          case EQ:
          case LT:
          case LE:
            if (!a(operandB)) {
              a(accessesByRegister, operandB, instructionPc, false);
            }

            if (!a(operandC)) {
              a(accessesByRegister, operandC, instructionPc, false);
            }
            break;
          case TEST:
            a(accessesByRegister, operandA, instructionPc, false);
            break;
          case TEST50:
            a(accessesByRegister, operandA, instructionPc, false);
            if (!a(operandB)) {
              a(accessesByRegister, operandB, instructionPc, false);
            }
            break;
          case TESTSET:
            a(accessesByRegister, operandA, instructionPc, true);
            a(accessesByRegister, operandB, instructionPc, false);
            break;
          case CALL:
          case TAILCALL:
            int var52 = operandB;
            int var62 = operandC;
            if (var52 == 0) {
              var52 = registerCount - operandA;
            }

            if (var62 == 0) {
              var62 = registerCount - operandA + 1;
            }

            for (int var71 = operandA; var71 <= operandA + var52 - 1; var71++) {
              a(accessesByRegister, var71, instructionPc, false);
            }

            if (instructions.opcodeAt(instructionPc) != Opcode.TAILCALL && var62 >= 2) {
              for (int var72 = operandA; var72 <= operandA + var62 - 2; var72++) {
                a(accessesByRegister, var72, instructionPc, true);
              }
            }

            if (instructions.opcodeAt(instructionPc) == Opcode.TAILCALL || operandC < 2) {
              break;
            }

            int pc = instructionPc + 1;

            for (int var78 = operandA + operandC - 2;
                var78 >= operandA && pc <= instructionCount;
                pc++) {
              if (instructions.opcodeAt(pc) == Opcode.MOVE
                  && instructions.operandBAt(pc) == var78) {
                a(accessesByRegister, instructions.operandAAt(pc), pc, true);
                a(accessesByRegister, instructions.operandBAt(pc), pc, false);
                var9[pc - 1] = true;
              }

              var78--;
            }
            break;
          case CLOSURE:
            LuaPrototype prototype = decompiler.prototype.children[operandBx];

            for (UpvalueInfo upvalue : prototype.upvalues) {
              boolean var27 = a(prototype, upvalue.index);
              if (a && upvalue.inStack) {
                System.err.printf(
                    new String(
                        "[VF-CLO] line=%d nups=%d idx=%d instack=%b uses=%b strong=%b writes=%b%n"),
                    instructionPc,
                    prototype.upvalues.length,
                    upvalue.index,
                    upvalue.inStack,
                    var27,
                    var34[upvalue.index],
                    upvalue.inStack && var27 && c(prototype, upvalue.index));
              }

              if (upvalue.inStack && var27) {
                if (c(prototype, upvalue.index)) {
                  var8[upvalue.index] = true;
                }

                if (!var34[upvalue.index]) {
                  var34[upvalue.index] = true;
                  declarationReasons[upvalue.index] = new String("upvalue@") + instructionPc;
                  var11++;
                }
              }
            }
            break;
          case RETURN:
            if (operandB >= 2) {
              for (int var50 = operandA; var50 <= operandA + operandB - 2; var50++) {
                a(accessesByRegister, var50, instructionPc, false);
              }
            } else if (operandB == 0) {
              for (int var49 = operandA; var49 < registerCount; var49++) {
                a(accessesByRegister, var49, instructionPc, false);
              }
            }
            break;
          case FORLOOP:
          case FORPREP:
            for (int var48 = operandA; var48 <= operandA + 3 && var48 < registerCount; var48++) {
              if (!var34[var48]) {
                var34[var48] = true;
                declarationReasons[var48] = new String("for@") + instructionPc;
                var12++;
              }
            }

            var14[instructionPc] = true;
            var15[instructionPc] =
                instructionPc + 1 + instructions.signedOperandBxAt(instructionPc);
            a(accessesByRegister, operandA, instructionPc, true);
            if (instructions.opcodeAt(instructionPc) == Opcode.FORPREP) {
              if (operandA + 1 < registerCount) {
                a(accessesByRegister, operandA + 1, instructionPc, false);
              }

              if (operandA + 2 < registerCount) {
                a(accessesByRegister, operandA + 2, instructionPc, false);
              }
            }
            break;
          case TFORLOOP:
            for (int var47 = operandA; var47 <= operandA + 3 && var47 < registerCount; var47++) {
              if (!var34[var47]) {
                var34[var47] = true;
                declarationReasons[var47] = new String("tfor@") + instructionPc;
                var12++;
              }
            }

            var14[instructionPc] = true;
            var15[instructionPc] =
                instructionPc + 1 + instructions.signedOperandBxAt(instructionPc);
            break;
          case TFORCALL:
            a(accessesByRegister, operandA, instructionPc, false);
            if (operandA + 1 < registerCount) {
              a(accessesByRegister, operandA + 1, instructionPc, false);
            }

            if (operandA + 2 < registerCount) {
              a(accessesByRegister, operandA + 2, instructionPc, false);
            }
            break;
          case TFORPREP:
            var14[instructionPc] = true;
            var15[instructionPc] =
                instructionPc + 1 + instructions.signedOperandBxAt(instructionPc);
            break;
          case CLOSE:
            a(accessesByRegister, operandA, instructionPc, false);
            break;
          case VARARG:
            int var22 = operandB;
            if (var22 == 0) {
              var22 = registerCount - operandA + 1;
            }

            for (int var23 = operandA; var22 >= 2 && var23 <= operandA + var22 - 2; var23++) {
              a(accessesByRegister, var23, instructionPc, true);
            }
        }
      }
    }

    ArrayList inferredDeclarations = new ArrayList(registerCount);
    boolean[] var37 = new boolean[registerCount];

    for (int registerIndex = 0; registerIndex < registerCount; registerIndex++) {
      String localNamePrefix = new String("v");
      String declarationReason = new String("inline");
      boolean var43;
      if (registerIndex < parameterCount) {
        var43 = true;
        localNamePrefix = new String("p");
        declarationReason = new String("param");
      } else if (var34[registerIndex]) {
        var43 = true;
        declarationReason =
            new String("strong(") + declarationReasons[registerIndex] + new String(")");
      } else if (a((List) accessesByRegister.get(registerIndex), var10)) {
        var43 = false;
        declarationReason = new String("const-once");
      } else {
        String var66 = a((List) accessesByRegister.get(registerIndex), var14, var15, var16);
        var43 = var66 != null;
        if (var66 != null && a) {
          declarationReason = var66;
        }
      }

      var37[registerIndex] = var43;
      if (a) {
        System.err.printf(
            new String("[VF] R%-3d %-8s events=%d -> %s%n"),
            registerIndex,
            declarationReason,
            ((List) accessesByRegister.get(registerIndex)).size(),
            var43 ? new String("DECL") : new String("inline"));
        if (var43
            && !declarationReason.equals(new String("param"))
            && !declarationReason.equals(new String("strong(upvalue/for/booljump)"))
            && ((List) accessesByRegister.get(registerIndex)).size() > 0) {
          StringBuilder builder =
              new StringBuilder(new String("[VF-EV] R") + registerIndex + new String(":"));

          for (RegisterAccess registerAccess :
              (Iterable<RegisterAccess>) (Iterable<?>) (accessesByRegister.get(registerIndex))) {
            builder
                .append(' ')
                .append(registerAccess.b ? new String("W") : new String("R"))
                .append(registerAccess.a);
          }

          System.err.println(builder);
        }
      }

      if (var43) {
        String var68 = localNamePrefix + registerIndex + new String("_") + c;
        String normalizedName = var68.replaceAll(new String("[^a-zA-Z0-9_]"), new String("_"));
        LocalDeclaration declaration =
            new LocalDeclaration(normalizedName, 0, instructionCount + decompiler.luaVersion().c());
        declaration.register = registerIndex;
        declaration.f = registerIndex;
        if (var34[registerIndex]
            && declarationReasons[registerIndex] != null
            && declarationReasons[registerIndex].startsWith(new String("upvalue@"))) {
          declaration.g = var8[registerIndex];
        }

        c++;
        inferredDeclarations.add(declaration);
      }
    }

    decompiler.h = new boolean[instructionCount + 1];
    int var39 = 0;

    for (int validationRegister = 0; validationRegister < registerCount; validationRegister++) {
      int var44 = -1;

      for (RegisterAccess registerAccess2 :
          (Iterable<RegisterAccess>) (Iterable<?>) (accessesByRegister.get(validationRegister))) {
        if (registerAccess2.b) {
          if (var44 > 0) {
            boolean var76 = true;

            for (int var81 = var44; var81 <= registerAccess2.a; var81++) {
              if (var14[var81]) {
                var76 = false;
                break;
              }
            }

            if (var76 && a(instructions, var44, accessesByRegister, var37, decompiler)) {
              decompiler.h[var44] = true;
              var39++;
            }
          }

          var44 = registerAccess2.a;
        } else {
          var44 = -1;
        }
      }
    }

    if (a && var39 > 0) {
      System.err.println(new String("[VF-DEAD] killed ") + var39 + new String(" dead writes"));
    }

    decompiler.i = new boolean[instructionCount + 1];
    boolean[] var42 = new boolean[instructionCount + 2];

    for (int pc2 = 1; pc2 <= instructionCount; pc2++) {
      Opcode opcode = instructions.opcodeAt(pc2);
      var42[pc2] = opcode == Opcode.CALL || opcode == Opcode.TAILCALL;
    }

    boolean[] var46 = new boolean[instructionCount + 2];
    int var60 = 0;

    for (int lifetimeRegister = 0; lifetimeRegister < registerCount; lifetimeRegister++) {
      List registerAccesses = (List) accessesByRegister.get(lifetimeRegister);
      int lifetimeAccessIndex = 0;

      while (lifetimeAccessIndex < registerAccesses.size()) {
        RegisterAccess currentAccess = (RegisterAccess) registerAccesses.get(lifetimeAccessIndex);
        if (!currentAccess.b) {
          lifetimeAccessIndex++;
        } else {
          int var84 = currentAccess.a;
          int var28 = lifetimeAccessIndex + 1;
          int var29 = -1;
          ArrayList var30 = new ArrayList();

          while (var28 < registerAccesses.size()
              && !((RegisterAccess) registerAccesses.get(var28)).b) {
            if (((RegisterAccess) registerAccesses.get(var28)).a != var84) {
              if (((RegisterAccess) registerAccesses.get(var28)).a > var29) {
                var29 = ((RegisterAccess) registerAccesses.get(var28)).a;
              }

              if (!var46[((RegisterAccess) registerAccesses.get(var28)).a]) {
                var46[((RegisterAccess) registerAccesses.get(var28)).a] = true;
                var30.add(((RegisterAccess) registerAccesses.get(var28)).a);
              }
            }

            var28++;
          }

          boolean var31 = var29 > 0 && var16[var84];
          if (var31) {
            for (int var32 = var84 + 1; var32 <= var29 && var32 <= instructionCount; var32++) {
              if (var14[var32]) {
                var31 = false;
                break;
              }

              if (var42[var32] && !var46[var32]) {
                var31 = false;
                break;
              }
            }
          }

          for (int var33 : (Iterable<Integer>) (Iterable<?>) (var30)) {
            var46[var33] = false;
          }

          if (var31) {
            decompiler.i[var84] = true;
            var60++;
          }

          lifetimeAccessIndex = var28;
        }
      }
    }

    if (a && var60 > 0) {
      System.err.println(new String("[VF-SEG] inline segments: ") + var60);
    }

    return (LocalDeclaration[])
        inferredDeclarations.toArray(new LocalDeclaration[inferredDeclarations.size()]);
  }

  private static boolean a(
      InstructionStream instructions, int pc, List var2, boolean[] var3, Decompiler decompiler) {
    Opcode opcode = instructions.opcodeAt(pc);
    if (opcode == Opcode.LOADK || opcode == Opcode.LOADKX) {
      return true;
    }

    if (opcode == Opcode.LOADBOOL) {
      return instructions.operandCAt(pc) == 0;
    }

    if (opcode == Opcode.GETUPVAL
        || opcode == Opcode.GETTABUP
        || opcode == Opcode.GETTABLE
        || opcode == Opcode.NEWTABLE
        || opcode == Opcode.NEWTABLE50) {
      return true;
    }

    if (opcode == Opcode.LOADNIL) {
      int var11;
      if (decompiler.prototype.chunk.version.d()) {
        var11 = instructions.operandBAt(pc);
      } else {
        var11 = instructions.operandAAt(pc) + instructions.operandBAt(pc);
      }

      for (int index = instructions.operandAAt(pc);
          index <= var11 && index < var2.size();
          index++) {
        boolean var8 = false;
        Iterator iterator = ((List) var2.get(index)).iterator();

        while (true) {
          if (iterator.hasNext()) {
            RegisterAccess registerAccess = (RegisterAccess) iterator.next();
            if (registerAccess.a == pc || registerAccess.a <= pc) {
              continue;
            }

            var8 = registerAccess.b;
          }

          if (!var8) {
            return false;
          }
          break;
        }
      }

      return true;
    } else {
      if (opcode != Opcode.MOVE) {
        return false;
      }

      int operandB = instructions.operandBAt(pc);
      return operandB >= 0 && operandB < var3.length && var3[operandB];
    }
  }

  static boolean a(List var0, boolean[] var1) {
    int var2 = 0;
    int var3 = -1;

    for (RegisterAccess registerAccess : (Iterable<RegisterAccess>) (Iterable<?>) (var0)) {
      if (registerAccess.b) {
        var2++;
        var3 = registerAccess.a;
      }

      if (var2 > 1) {
        return false;
      }
    }

    return var2 == 1 && var3 > 0 && var1[var3];
  }

  private static boolean a(LuaPrototype prototype, int var1) {
    if (prototype != null) {
      if (prototype.upvalues == null) {
        {
          return false;
        }
      } else {
        int var2 = 0;
        {
          while (var2 < prototype.upvalues.length) {
            UpvalueInfo upvalue = prototype.upvalues[var2];
            if (upvalue != null) {
              if (upvalue.inStack) {
                if (upvalue.index == var1) {
                  if (b(prototype, var2)) {
                    return true;
                  }
                } else {
                }
              } else {
              }
            }

            var2++;
          }

          return false;
        }
      }
    } else {
      return false;
    }
  }

  private static boolean b(LuaPrototype prototype, int var1) {
    if (prototype != null) {
      if (prototype.instructions != null) {
        InstructionStream instructions = new InstructionStream(prototype);
        int pc = 1;
        {
          while (pc <= instructions.length()) {
            label113:
            {
              Opcode opcode = instructions.opcodeAt(pc);
              if (opcode != Opcode.GETUPVAL) {
                if (opcode != Opcode.SETUPVAL) {
                  break label113;
                }
              } else {
              }

              if (instructions.operandBAt(pc) == var1) {
                return true;
              }
            }

            pc++;
          }

          if (prototype.children == null) {
            return false;
          }

          LuaPrototype[] prototypes = prototype.children;
          int elementCount = prototypes.length;
          int var5 = 0;
          {
            while (true) {
              if (var5 >= elementCount) {
                return false;
              }

              LuaPrototype prototype2 = prototypes[var5];
              if (prototype2 != null) {
                if (prototype2.upvalues == null) {
                } else {
                  int var7 = 0;

                  while (var7 < prototype2.upvalues.length) {
                    UpvalueInfo upvalue = prototype2.upvalues[var7];
                    if (upvalue != null) {
                      if (!upvalue.inStack) {
                        if (upvalue.index == var1) {
                          if (b(prototype2, var7)) {
                            return true;
                          }
                        } else {
                        }
                      } else {
                      }
                    }

                    var7++;
                  }
                }
              }

              var5++;
            }
          }
        }
      }
    }

    return false;
  }

  private static boolean a(int var0) {
    return var0 >= 256;
  }

  private static boolean c(LuaPrototype prototype, int var1) {
    if (prototype != null) {
      if (prototype.instructions != null) {
        InstructionStream instructions = new InstructionStream(prototype);
        int pc = 1;
        {
          while (pc <= instructions.length()) {
            if (instructions.opcodeAt(pc) == Opcode.SETUPVAL) {
              if (instructions.operandAAt(pc) == var1) {
                return true;
              }
            } else {
            }

            pc++;
          }

          if (prototype.children == null) {
            return false;
          }

          LuaPrototype[] prototypes = prototype.children;
          int elementCount = prototypes.length;
          int var5 = 0;

          while (true) {
            if (var5 >= elementCount) {
              return false;
            }

            LuaPrototype prototype2 = prototypes[var5];
            if (prototype2 != null) {
              if (prototype2.upvalues == null) {
              } else {
                int var7 = 0;

                while (var7 < prototype2.upvalues.length) {
                  UpvalueInfo upvalue = prototype2.upvalues[var7];
                  if (upvalue != null) {
                    if (!upvalue.inStack) {
                      if (upvalue.index == var1) {
                        if (c(prototype2, var7)) {
                          return true;
                        }
                      } else {
                      }
                    } else {
                    }
                  }

                  var7++;
                }
              }
            }

            var5++;
          }
        }
      }
    }

    return false;
  }

  private LocalVariableAnalyzer() {}
}
