package xl.decompile;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import xl.bytecode.ChunkParseOptions;
import xl.bytecode.InstructionStream;
import xl.bytecode.LocalVariableInfo;
import xl.bytecode.LuaBoolean;
import xl.bytecode.LuaChunk;
import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaString;
import xl.bytecode.LuaVersion;
import xl.bytecode.Opcode;
import xl.bytecode.SizeT;
import xl.output.OutputSink;
import xl.output.OutputWriter;
import xl.output.PrototypeOutputLimitException;

public class Decompiler {
  private final Map k = new HashMap();
  private final Map l = new HashMap();
  private final int registerCount;
  private final int instructionCount;
  public final InstructionStream instructions;
  private final UpvalueResolver upvalues;
  public final LocalDeclaration[] declarations;
  protected FunctionConstants constants;
  protected LuaPrototype prototype;
  private final LuaPrototype[] childPrototypes;
  private final int parameterCount;
  private final int varargFlags;
  private final Opcode s;
  private final Opcode t;
  private static volatile long nestedChunkLimitBytes = 3145728L;
  private static int v = 0;
  private List w;
  private List x;
  private Map y;
  private Set z;
  private List A;
  private static final int B = 195;
  public static boolean e = false;
  private RegisterState registers;
  private ControlFlowBlock rootBlock;
  private boolean[] E;
  private int F = 0;
  private final HashSet G = new HashSet();
  private static final Set H =
      new HashSet<>(
          Arrays.asList(
              new String("and"),
              new String("break"),
              new String("do"),
              new String("else"),
              new String("elseif"),
              new String("end"),
              new String("false"),
              new String("for"),
              new String("function"),
              new String("goto"),
              new String("if"),
              new String("in"),
              new String("local"),
              new String("nil"),
              new String("not"),
              new String("or"),
              new String("repeat"),
              new String("return"),
              new String("then"),
              new String("true"),
              new String("until"),
              new String("while")));
  boolean f = false;
  private List I = null;
  boolean[] g;
  public boolean[] h;
  public boolean[] i;
  boolean[] j;
  private ArrayList J;
  private static ValueStack K;

  private void a(int var1, int var2) {
    this.k.put(var1, var2);
    Set var3 = (Set) this.l.get(var2);
    if (var3 == null) {
      var3 = new LinkedHashSet();
      this.l.put(var2, var3);
    }

    var3.add(var2);
  }

  private boolean a(ControlFlowBlock block) {
    Iterator iterator = this.k.values().iterator();
    {
      while (iterator.hasNext()) {
        int var3 = (Integer) iterator.next();
        if (var3 >= block.b) {
          if (var3 < block.c) {
            return true;
          }
        } else {
        }
      }

      iterator = this.l.keySet().iterator();
      {
        while (iterator.hasNext()) {
          int var6 = (Integer) iterator.next();
          if (var6 >= block.b) {
            if (var6 < block.c) {
              return true;
            }
          } else {
          }
        }

        return false;
      }
    }
  }

  public static void setNestedChunkLimitBytes(long limitBytes) {
    nestedChunkLimitBytes = limitBytes;
  }

  public static long nestedChunkLimitBytes() {
    return nestedChunkLimitBytes;
  }

  public static void b() {
    v = 0;
  }

  public Decompiler(LuaPrototype prototype) {
    this(prototype, null, -1);
  }

  public Decompiler(LuaPrototype prototype, LocalDeclaration[] parentDeclarations, int closurePc) {
    this.constants = new FunctionConstants(prototype);
    this.prototype = prototype;
    this.registerCount = prototype.maxStackSize;
    this.instructionCount = prototype.instructions.length;
    this.instructions = new InstructionStream(prototype);
    if (prototype.strippedDebugInfo) {
      this.declarations =
          LocalVariableAnalyzer.a(this, prototype.parameterCount, prototype.maxStackSize);
    } else if (prototype.locals.length >= prototype.parameterCount) {
      this.declarations = new LocalDeclaration[prototype.locals.length];

      for (int index = 0; index < this.declarations.length; index++) {
        this.declarations[index] = new LocalDeclaration(prototype.locals[index]);
      }
    } else {
      this.declarations = new LocalDeclaration[prototype.parameterCount];

      for (int var9 = 0; var9 < this.declarations.length; var9++) {
        this.declarations[var9] =
            new LocalDeclaration(
                new String("_ARG_") + var9 + new String("_"), 0, this.instructionCount - 1);
      }
    }

    this.upvalues = new UpvalueResolver(prototype, parentDeclarations, closurePc);
    this.childPrototypes = prototype.children;
    this.parameterCount = prototype.parameterCount;
    this.varargFlags = prototype.varargFlags;
    this.s = prototype.chunk.version.f();
    this.t = prototype.chunk.version.g();
    if (System.getenv(new String("XL_VF_DEBUG")) != null && this.registerCount >= 20) {
      StringBuilder builder =
          new StringBuilder(
              new String("[DECLS] reg=")
                  + this.registerCount
                  + new String(" n=")
                  + this.declarations.length
                  + new String(":"));

      for (LocalDeclaration declaration : this.declarations) {
        builder.append(' ').append(declaration.name).append('@').append(declaration.register);
      }

      System.err.println(builder);
    }
  }

  public ChunkParseOptions parseOptions() {
    return this.prototype.chunk.options;
  }

  private static boolean a(LuaPrototype prototype) {
    if (prototype.locals != null && prototype.locals.length != 0) {
      if (System.getenv(new String("XL_VF_DEBUG")) != null) {
        StringBuilder builder =
            new StringBuilder(
                new String("[LOCS] n=")
                    + prototype.locals.length
                    + new String(" reg=")
                    + prototype.maxStackSize
                    + new String(":"));

        for (int index = 0; index < Math.min(prototype.locals.length, 6); index++) {
          builder
              .append(' ')
              .append(
                  prototype.locals[index] != null && prototype.locals[index].nameBytes != null
                      ? prototype.locals[index].nameBytes.b()
                      : new String("null"));
        }

        System.err.println(builder);
      }

      for (LocalVariableInfo localInfo : prototype.locals) {
        if (localInfo != null) {
          String var5 = localInfo.nameBytes != null ? localInfo.nameBytes.b() : null;
          if (var5 == null || !var5.matches(new String("L\\d+_\\d+"))) {
            return false;
          }
        }
      }

      return true;
    } else {
      return false;
    }
  }

  private boolean g() {
    return e && this.prototype.chunk.version == LuaVersion.LUA_52;
  }

  public LuaVersion luaVersion() {
    return this.prototype.chunk.version;
  }

  public void analyze() {
    this.registers =
        new RegisterState(
            this.registerCount,
            this.instructionCount,
            this.declarations,
            this.constants,
            this.prototype.locals == null || this.prototype.locals.length == 0);
    this.registers.a(this.h());
    this.registers.b(this.parameterCount);
    this.registers.a(this.i);
    this.i();
    this.k();
    this.a(true);
    this.rootBlock = this.a(false);
    this.d(1, this.instructionCount);
    this.a(this.rootBlock.f());
    this.constants.b();
    this.registers.a();
    this.j();
    this.registers.b();
  }

  private int[] h() {
    int[] var1 = new int[this.registerCount];
    int pc = 1;

    while (pc <= this.instructionCount) {
      label160:
      {
        int operandA = this.instructions.operandAAt(pc);
        int operandB = this.instructions.operandBAt(pc);
        int operandC = this.instructions.operandCAt(pc);
        switch (this.instructions.opcodeAt(pc)) {
          case MOVE:
            break;
          case LOADK:
            break;
          case LOADKX:
            break;
          case LOADBOOL:
            break;
          case GETUPVAL:
            break;
          case GETTABUP:
            break;
          case GETGLOBAL:
            break;
          case GETTABLE:
            break;
          case NEWTABLE:
            break;
          case NEWTABLE50:
            break;
          case ADD:
            break;
          case SUB:
            break;
          case MUL:
            break;
          case DIV:
            break;
          case MOD:
            break;
          case POW:
            break;
          case IDIV:
            break;
          case BAND:
            break;
          case BOR:
            break;
          case BXOR:
            break;
          case SHL:
            break;
          case SHR:
            break;
          case UNM:
            break;
          case NOT:
            break;
          case LEN:
            break;
          case BNOT:
            break;
          case CONCAT:
            break;
          case TESTSET:
            break;
          case CLOSURE:
            break;
          case LOADNIL:
            int var10;
            if (this.prototype.chunk.version.d()) {
              var10 = operandB;
            } else {
              var10 = operandA + operandB;
            }

            int var12 = operandA;

            while (true) {
              if (var12 <= var10) {
                if (var12 < this.registerCount) {
                  var1[var12]++;
                  var12++;

                  continue;
                }

                break;
              }

              break;
            }

            break label160;
          case SELF:
            var1[operandA]++;
            if (operandA + 1 < this.registerCount) {
              var1[operandA + 1]++;
            } else {
            }
            break label160;
          case CALL:
            int var9 = operandC;
            if (var9 == 0) {
              var9 = this.registerCount - operandA + 1;
            } else {
            }

            int var11 = operandA;

            while (true) {
              if (var9 >= 2) {
                if (var11 <= operandA + var9 - 2) {
                  if (var11 < this.registerCount) {
                    var1[var11]++;
                    var11++;

                    continue;
                  }

                  break;
                }

                break;
              }

              break;
            }

            break label160;
          case VARARG:
            int var6 = operandB;
            if (var6 == 0) {
              var6 = this.registerCount - operandA + 1;
            } else {
            }

            int var7 = operandA;

            while (true) {
              if (var6 >= 2) {
                if (var7 <= operandA + var6 - 2) {
                  if (var7 < this.registerCount) {
                    var1[var7]++;
                    var7++;

                    continue;
                  }

                  break;
                }

                break;
              }

              break;
            }

            break label160;
          default:
            break label160;
        }

        var1[operandA]++;
      }

      pc++;
    }

    return var1;
  }

  public void emitToConsole() {
    this.emitSource(new OutputWriter());
  }

  public void emitSource(OutputSink outputSink) {
    this.emitSource(new OutputWriter(outputSink));
  }

  public void emitSource(OutputWriter writer) {
    this.b(writer);
    this.c(writer);
    this.d(writer);
    this.e(writer);
    this.rootBlock.a(this, writer);
  }

  private void b(OutputWriter writer) {
    int var2 = 0;
    {
      while (true) {
        if (var2 >= this.constants.a()) {
          return;
        }

        if (this.constants.f(var2)) {
          writer.writeText(new String("local ") + FunctionConstants.g(var2) + new String(" = "));
          this.constants.e(var2).a(this, writer, false);
          writer.newline();
        } else {
        }

        var2++;
      }
    }
  }

  public boolean a(int var1) {
    return this.constants.f(var1);
  }

  public static String b(int var0) {
    return FunctionConstants.g(var0);
  }

  private boolean a(Expression expression) {
    String var2 = this.b(expression);
    return var2 != null
        && (var2.equals(new String("load"))
            || var2.endsWith(new String(".load"))
            || var2.endsWith(new String(":load")));
  }

  private String b(Expression expression) {
    try {
      StringBuilder builder = new StringBuilder();
      OutputWriter writer = new OutputWriter(new StringBuilderOutputSink(this, builder));
      expression.a(this, writer);
      writer.newline();
      writer.newline();
      return builder.toString().trim();
    } catch (Throwable error) {
      return null;
    }
  }

  private boolean b(int var1, int var2) {
    try {
      Expression expression = this.registers.i(var1, var2);
      int var4 = this.registers.e(var1, var2 - 1);
      int var5 = 0;

      while (var5 < 3 && expression instanceof LocalVariableExpression) {
        LocalDeclaration declaration = ((LocalVariableExpression) expression).v();
        if (declaration != null && var4 >= 1) {
          int var15 = declaration.f >= 0 ? declaration.f : declaration.register;
          if (var15 >= 0 && var15 != var1) {
            expression = this.registers.i(var15, var4);
            var4 = this.registers.e(var15, var4 - 1);
            var5++;
            continue;
          }

          return false;
        }

        return false;
      }

      if (!(expression instanceof IndexExpression)) {
        return false;
      }

      IndexExpression indexExpression = (IndexExpression) expression;
      String var6 = this.b(indexExpression.t());
      if (var6 != null && (var6.equals(new String("_ENV")) || var6.endsWith(new String("._ENV")))) {
        Expression expression2 = indexExpression.v();
        LinkedHashSet var8 = new LinkedHashSet();
        var8.add(var4);
        if (expression2 instanceof LocalVariableExpression) {
          LocalDeclaration declaration2 = ((LocalVariableExpression) expression2).v();
          if (declaration2 != null) {
            int var10 = declaration2.f >= 0 ? declaration2.f : declaration2.register;
            if (var10 >= 0) {
              var8.add(this.registers.e(var10, Math.max(var4 - 1, 0)));
              var8.add(this.registers.e(var10, var4));
            }
          }
        }

        for (Integer var17 : (Iterable<Integer>) (Iterable<?>) (var8)) {
          if (var17 >= 1) {
            String var11 = this.c(expression2, var17, 12);
            if (new String("load").equals(var11)) {
              return true;
            }
          }
        }

        return false;
      } else {
        return false;
      }
    } catch (Throwable error) {
      return false;
    }
  }

  private void i() {
    this.E = new boolean[this.instructionCount + 2];
    int pc = 1;

    while (pc <= this.instructionCount) {
      label43:
      {
        switch (this.instructions.opcodeAt(pc)) {
          case TESTSET:
            break;
          case CLOSURE:
            break label43;
          case LOADNIL:
            break label43;
          case SELF:
            break label43;
          case CALL:
            break label43;
          case VARARG:
            break label43;
          case JMP:
            this.E[pc] = true;
            int var2 = pc + 1 + this.instructions.signedOperandBxAt(pc);
            if (var2 >= 1) {
              if (var2 <= this.instructionCount) {
                this.E[var2] = true;
              } else {
              }
            } else {
            }
            break label43;
          case EQ:
            break;
          case LT:
            break;
          case LE:
            break;
          case TEST:
            break;
          case TEST50:
            break;
          case FORLOOP:
            break;
          case FORPREP:
            break;
          case TFORLOOP:
            break;
          case TFORCALL:
            break;
          case TFORPREP:
            break;
          default:
            break label43;
        }

        this.E[pc] = true;
      }

      pc++;
    }
  }

  private boolean c(int var1, int var2) {
    if (this.E != null) {
      if (var1 >= 0) {
        if (var2 >= var1) {
          if (var2 <= this.instructionCount) {
            int var3 = var1 + 1;

            while (var3 <= var2) {
              if (this.E[var3]) {
                return false;
              }

              var3++;
            }

            return true;
          }
        } else {
        }
      } else {
      }
    }

    return false;
  }

  private ConstantExpression a(String var1) {
    return new ConstantExpression(
        new LuaConstant(new LuaString(new SizeT(var1.length() + 1), var1 + new String("\u0000"))),
        -1);
  }

  private String a(Expression expression, int var2, int var3) {
    return this.a(expression, var2, var3, true);
  }

  private Expression a(Expression expression, Expression[] expressions) {
    if (!(expression instanceof IndexExpression)) {
      return null;
    }

    IndexExpression indexExpression = (IndexExpression) expression;
    if (!indexExpression.v().l()) {
      return null;
    }

    String var4 = indexExpression.v().m();
    Expression expression2 = indexExpression.t();
    boolean var6 = false;
    boolean var7 = false;
    if (expression2 instanceof IndexExpression) {
      IndexExpression indexExpression2 = (IndexExpression) expression2;
      if (indexExpression2.t().a(this) && indexExpression2.v().l()) {
        String var9 = indexExpression2.v().m();
        var6 = var9.equals(new String("bit32"));
        var7 = var9.equals(new String("math")) && var4.equals(new String("floor"));
      }
    } else if (expression2 instanceof LocalVariableExpression) {
      LocalDeclaration declaration = ((LocalVariableExpression) expression2).v();
      var6 = declaration != null && declaration.name.equals(new String("bit32"));
    }

    if (var6) {
      if (var4.equals(new String("bnot")) && expressions.length == 1) {
        return Expression.d(expressions[0]);
      } else if (expressions.length != 2) {
        return null;
      } else if (var4.equals(new String("band"))) {
        return Expression.i(expressions[0], expressions[1]);
      } else if (var4.equals(new String("bor"))) {
        return Expression.j(expressions[0], expressions[1]);
      } else if (var4.equals(new String("bxor"))) {
        return Expression.k(expressions[0], expressions[1]);
      } else if (var4.equals(new String("lshift"))) {
        return Expression.l(expressions[0], expressions[1]);
      } else {
        return var4.equals(new String("rshift"))
            ? Expression.m(expressions[0], expressions[1])
            : null;
      }
    } else {
      if (var7 && expressions.length == 1) {
        Expression expression3 = expressions[0];
        if (expression3 instanceof BinaryExpression
            && new String("/").equals(((BinaryExpression) expression3).d())) {
          BinaryExpression var12 = (BinaryExpression) expression3;
          return Expression.h(var12.e(), var12.f());
        }
      }

      return null;
    }
  }

  private Expression b(Expression expression, int var2, int var3) {
    if (var3 <= 0 || expression == null) {
      return expression;
    }

    if (expression instanceof LocalVariableExpression) {
      LocalDeclaration declaration = ((LocalVariableExpression) expression).v();
      if (declaration != null && !declaration.g && !declaration.h && !declaration.i) {
        int var9 = declaration.f >= 0 ? declaration.f : declaration.register;
        if (var9 >= 0 && var9 < this.registerCount) {
          Expression expression2 = this.registers.i(var9, var2);
          if (expression2 != null && expression2 != expression) {
            int var7 = this.registers.e(var9, var2 - 1);
            if (!this.c(var7, var2)) {
              return expression;
            } else {
              return expression2 instanceof IndexExpression
                  ? this.b(expression2, var2, var3 - 1)
                  : expression;
            }
          } else {
            return expression;
          }
        } else {
          return expression;
        }
      } else {
        return expression;
      }
    } else if (expression instanceof IndexExpression) {
      IndexExpression indexExpression = (IndexExpression) expression;
      Expression expression3 = this.b(indexExpression.t(), var2, var3 - 1);
      return expression3 == indexExpression.t()
          ? expression
          : new IndexExpression(expression3, indexExpression.v());
    } else {
      return expression;
    }
  }

  private boolean a(LocalDeclaration declaration) {
    if (declaration.g) {
      return true;
    }

    int var2 = declaration.f >= 0 ? declaration.f : declaration.register;
    return var2 >= 0 && this.G.contains(var2);
  }

  private void a(List var1) {
    if (var1 != null && !var1.isEmpty()) {
      HashMap var2 = new HashMap();
      HashSet var3 = new HashSet();
      HashMap var4 = new HashMap();

      for (int index = 0; index < var1.size(); index++) {
        Statement statement = (Statement) var1.get(index);
        if (!(statement instanceof AssignmentStatement)) {
          this.F++;
          if (statement instanceof ControlFlowBlock) {
            for (AssignmentReference assignmentReference :
                (Iterable<AssignmentReference>) (Iterable<?>) (var2.values())) {
              assignmentReference.e = true;
            }
          } else {
            HashSet var18 = new HashSet();
            statement.a(var18);
            if (!(statement instanceof LabelStatement) && !(statement instanceof GotoStatement)) {
              for (LocalDeclaration declaration :
                  (Iterable<LocalDeclaration>) (Iterable<?>) (var18)) {
                AssignmentReference assignmentReference2 =
                    (AssignmentReference) var2.get(declaration);
                if (assignmentReference2 != null) {
                  assignmentReference2.e = true;
                }
              }
            } else {
              for (AssignmentReference assignmentReference3 :
                  (Iterable<AssignmentReference>) (Iterable<?>) (var2.values())) {
                assignmentReference3.e = true;
              }
            }
          }
        } else {
          AssignmentStatement assignment = (AssignmentStatement) statement;
          if (!var3.contains(assignment)) {
            boolean var8 = false;

            for (int var9 = 0; var9 < assignment.d(); var9++) {
              Expression expression = assignment.c(var9);
              if (!expression.d_()
                  && !(expression instanceof IndexExpression)
                  && !(expression instanceof LocalVariableExpression)
                  && !(expression instanceof ClosureExpression)) {
                var8 = true;
                break;
              }
            }

            if (var8) {
              this.F++;
            }

            HashSet var24 = new HashSet();

            for (int var27 = 0; var27 < assignment.d(); var27++) {
              assignment.c(var27).a(var24);
            }

            for (LocalDeclaration declaration2 :
                (Iterable<LocalDeclaration>) (Iterable<?>) (var24)) {
              AssignmentReference assignmentReference4 =
                  (AssignmentReference) var2.get(declaration2);
              if (assignmentReference4 != null) {
                assignmentReference4.e = true;
              }
            }

            for (int var29 = 0; var29 < assignment.d(); var29++) {
              AssignmentTarget target = assignment.b(var29);
              Expression expression2 = assignment.c(var29);
              if (target instanceof LocalTarget) {
                LocalDeclaration declaration3 = ((LocalTarget) target).a;
                AssignmentReference assignmentReference5 =
                    (AssignmentReference) var2.get(declaration3);
                if (assignmentReference5 != null && assignmentReference5.a != assignment) {
                  boolean var15 = !this.a(declaration3) || assignmentReference5.d == this.F;
                  if (assignmentReference5.c && !assignmentReference5.e && var15) {
                    this.a(assignmentReference5, var3, var4);
                  }

                  var2.remove(declaration3);
                }

                boolean var33 =
                    expression2.d_()
                        || expression2 instanceof IndexExpression
                        || expression2 instanceof LocalVariableExpression;
                var2.put(declaration3, new AssignmentReference(assignment, var29, var33, this.F));
              }
            }
          }
        }
      }

      for (Entry var17 : (Iterable<Entry<?, ?>>) (Iterable<?>) (var2.entrySet())) {
        AssignmentReference assignmentReference6 = (AssignmentReference) var17.getValue();
        if (assignmentReference6.c
            && !assignmentReference6.e
            && !this.a((LocalDeclaration) var17.getKey())) {
          this.a(assignmentReference6, var3, var4);
        }
      }

      this.a(var1, var3, var4);
    }
  }

  private void a(AssignmentReference assignmentReference, HashSet var2, HashMap var3) {
    HashSet var4 = (HashSet) var3.get(assignmentReference.a);
    if (var4 == null) {
      var4 = new HashSet();
      var3.put(assignmentReference.a, var4);
    }

    var4.add(assignmentReference.b);
    if (var4.size() < assignmentReference.a.d()) {
    } else {
      var2.add(assignmentReference.a);
      {
      }
    }
  }

  private void a(List var1, HashSet var2, HashMap var3) {
    Iterator iterator = var3.entrySet().iterator();

    while (iterator.hasNext()) {
      Entry var5 = (Entry) iterator.next();
      AssignmentStatement assignment = (AssignmentStatement) var5.getKey();
      if (var2.contains(assignment)) {
      } else {
        ArrayList var7 = new ArrayList((Collection) var5.getValue());
        Collections.sort(var7, Collections.reverseOrder());
        Iterator var8 = var7.iterator();

        while (var8.hasNext()) {
          Integer var9 = (Integer) var8.next();
          assignment.d(var9);
        }
      }
    }

    int var11 = var1.size() - 1;

    while (var11 >= 0) {
      if (var2.contains(var1.get(var11))) {
        var1.remove(var11);
      } else {
      }

      var11--;
    }
  }

  private void j() {
    this.I = null;
    if (!this.f) {
      if (this.rootBlock != null) {
        if (!this.luaVersion().a(new String("_ENV"))) {
          return;
        }

        HashSet var1 = new HashSet();
        this.a(this.rootBlock.f(), var1);
        ArrayList var2 = new ArrayList();
        Iterator iterator = var1.iterator();

        while (iterator.hasNext()) {
          String var4 = (String) iterator.next();
          if (H.contains(var4)) {
          } else {
            boolean var5 = false;
            LocalDeclaration[] localDeclarations = this.declarations;
            int elementCount = localDeclarations.length;
            int var8 = 0;

            while (true) {
              if (var8 < elementCount) {
                LocalDeclaration declaration = localDeclarations[var8];
                if (!declaration.name.equals(var4)) {
                  var8++;

                  continue;
                }

                var5 = true;
              } else {
              }

              if (!var5) {
                var2.add(var4);
              } else {
              }

              break;
            }
          }
        }

        if (!var2.isEmpty()) {
          Collections.sort(var2);
          this.I = var2;
        } else {
        }

        return;
      }
    } else {
    }
  }

  private void c(OutputWriter writer) {
    if (this.I != null) {
      Iterator iterator = this.I.iterator();

      while (iterator.hasNext()) {
        String var3 = (String) iterator.next();
        writer.writeText(new String("local "));
        writer.writeText(OutputWriter.a(var3));
        writer.writeText(new String(" = _ENV."));
        writer.writeText(var3);
        writer.newline();
      }
    }
  }

  private void a(List var1, Set var2) {
    if (var1 != null) {
      Iterator iterator = var1.iterator();

      while (true) {
        if (!iterator.hasNext()) {
          return;
        }

        Statement statement = (Statement) iterator.next();
        if (statement instanceof AssignmentStatement) {
          AssignmentStatement assignment = (AssignmentStatement) statement;
          int var6 = 0;

          while (var6 < assignment.d()) {
            assignment.c(var6).a(this, var2);
            var6++;
          }
        } else {
          if (statement instanceof FunctionCallStatement) {
            ((FunctionCallStatement) statement).a(this, var2);
          } else {
            if (statement instanceof ReturnStatement) {
              ((ReturnStatement) statement).a(this, var2);
            } else {
              if (statement instanceof ControlFlowBlock) {
                this.a(((ControlFlowBlock) statement).f(), var2);
              } else {
              }
            }
          }
        }
      }
    }
  }

  private String c(Expression expression, int var2, int var3) {
    return this.a(expression, var2, var3, false);
  }

  private String a(Expression expression, int var2, int var3, boolean var4) {
    if (expression == null || var3 <= 0 || var2 < 1) {
      return null;
    }

    if (expression.d_()) {
      return expression.k() ? expression.m() : null;
    }

    if (expression instanceof BinaryExpression) {
      BinaryExpression var9 = (BinaryExpression) expression;
      if (!new String("..").equals(var9.d())) {
        return null;
      }

      String var10 = this.a(var9.e(), var2, var3 - 1, var4);
      if (var10 == null) {
        return null;
      }

      String var11 = this.a(var9.f(), var2, var3 - 1, var4);
      return var11 == null ? null : var10 + var11;
    } else if (expression instanceof LocalVariableExpression) {
      LocalDeclaration declaration = ((LocalVariableExpression) expression).v();
      if (declaration == null) {
        return null;
      } else {
        int var6 = declaration.f >= 0 ? declaration.f : declaration.register;
        if (var6 < 0) {
          return null;
        } else {
          Expression expression2 = this.registers.i(var6, var2);
          if (expression2 != null && expression2 != expression) {
            int var8 = this.registers.e(var6, var2 - 1);
            return var4 && !this.c(var8, var2) ? null : this.a(expression2, var8, var3 - 1, var4);
          } else {
            return null;
          }
        }
      }
    } else {
      return null;
    }
  }

  private String c(Expression expression) {
    if (!(expression instanceof ConstantExpression)) {
      return null;
    }

    int var2 = expression.b();
    if (var2 >= 0 && var2 < this.constants.a()) {
      LuaConstant var3 = this.constants.e(var2);
      if (!var3.f()) {
        return null;
      }

      String var4 = var3.h();
      if (var4.length() < 12) {
        return null;
      }

      if (var4.charAt(0) != 27
          || var4.charAt(1) != 'L'
          || var4.charAt(2) != 'u'
          || var4.charAt(3) != 'a') {
        return null;
      }

      if (nestedChunkLimitBytes > 0L && var4.length() > nestedChunkLimitBytes) {
        if (this.z == null) {
          this.z = new HashSet();
        }

        if (this.z.add(var2)) {
          if (this.A == null) {
            this.A = new ArrayList();
          }

          this.A.add(
              new String("检测到 ")
                  + var4.length()
                  + new String(" 字节内嵌字节码，超过 --nested-max-size 阈值（")
                  + nestedChunkLimitBytes()
                  + new String(" 字节），保留原始字符串"));
        }

        return null;
      } else {
        if (this.y != null) {
          String var5 = (String) this.y.get(var2);
          if (var5 != null) {
            return var5;
          }
        }

        try {
          byte[] var11 = new byte[var4.length()];

          for (int index = 0; index < var4.length(); index++) {
            var11[index] = (byte) (var4.charAt(index) & 0xFF);
          }

          ByteBuffer buffer = ByteBuffer.wrap(var11);
          buffer.order(ByteOrder.LITTLE_ENDIAN);
          LuaChunk chunk = new LuaChunk(buffer, this.parseOptions());
          Decompiler decompiler = new Decompiler(chunk.mainPrototype, null, -1);
          decompiler.f = true;
          decompiler.analyze();
          if (chunk.mainPrototype.strippedDebugInfo && decompiler.declarations.length > 195) {
            if (this.z == null) {
              this.z = new HashSet();
            }

            if (this.z.add(var2)) {
              if (this.A == null) {
                this.A = new ArrayList();
              }

              this.A.add(
                  new String("嵌套函数局部变量 ")
                      + decompiler.declarations.length
                      + new String(" 个，超过 Lua 每函数 200 上限，保留原始字节码字符串"));
            }

            return null;
          } else {
            if (this.w == null) {
              this.w = new ArrayList();
              this.x = new ArrayList();
            }

            String var9 = new String("fn") + ++v;
            this.w.add(var9);
            this.x.add(decompiler);
            if (this.y == null) {
              this.y = new HashMap();
            }

            this.y.put(var2, var9);
            return var9;
          }
        } catch (Throwable error) {
          return null;
        }
      }
    } else {
      return null;
    }
  }

  private void d(OutputWriter writer) {
    if (this.A != null) {
      for (int index = 0; index < this.A.size(); index++) {
        writer.writeLine(new String("-- [xl: ") + (String) this.A.get(index) + new String("]"));
      }
    }

    if (this.w != null) {
      for (int var13 = 0; var13 < this.w.size(); var13++) {
        String var3 = (String) this.w.get(var13);
        Decompiler decompiler = (Decompiler) this.x.get(var13);
        writer.writeText(new String("local function ") + var3 + new String("("));
        if (decompiler.prototype.parameterCount > 0) {
          new LocalTarget(decompiler.declarations[0]).a(decompiler, writer);

          for (int var5 = 1; var5 < decompiler.prototype.parameterCount; var5++) {
            writer.writeText(new String(", "));
            new LocalTarget(decompiler.declarations[var5]).a(decompiler, writer);
          }
        }

        if ((decompiler.prototype.varargFlags & 1) == 1) {
          if (decompiler.prototype.parameterCount > 0) {
            writer.writeText(new String(", "));
          }

          writer.writeText(new String("..."));
        }

        writer.writeText(new String(")"));
        writer.newline();
        writer.indent();
        int var14 = ClosureExpression.e();
        OutputWriter.enterPrototype(var14);
        boolean var6 = false;

        try {
          decompiler.emitSource(writer);
        } catch (PrototypeOutputLimitException error) {
          var6 = true;
        } finally {
          OutputWriter.leavePrototype();
        }

        if (var6) {
          if (writer.column() != 0) {
            writer.newline();
          }

          writer.writeLine(new String("-- [xl: 函数原型 ") + var14 + new String(" 输出超限，剩余部分已跳过]"));
        }

        writer.dedent();
        writer.writeText(new String("end"));
        writer.newline();
      }
    }
  }

  private void e(OutputWriter writer) {
    ArrayList var2 = new ArrayList(this.declarations.length);
    int var3 = this.parameterCount + (this.varargFlags & 1);
    if (this.prototype.chunk.version == LuaVersion.LUA_52) {
      var3 = this.parameterCount;
    } else {
    }

    int var4 = var3;

    while (true) {
      if (var4 >= this.declarations.length) {
        if (var2.size() <= 0) {
          return;
        }

        writer.writeText(new String("local "));
        writer.writeText(OutputWriter.a(((LocalDeclaration) var2.get(0)).name));
        var4 = 1;

        while (var4 < var2.size()) {
          writer.writeText(new String(", "));
          writer.writeText(OutputWriter.a(((LocalDeclaration) var2.get(var4)).name));
          var4++;
        }

        writer.newline();
        {
          return;
        }
      }

      if (this.declarations[var4].startPc == 0) {
        var2.add(this.declarations[var4]);
      } else {
      }

      var4++;
    }
  }

  private int c(int var1) {
    return (var1 & 7) << (var1 >> 3);
  }

  private int d(int var1) {
    int var2 = var1 >> 3 & 31;
    return var2 == 0 ? var1 : (var1 & 7) + 8 << var2 - 1;
  }

  private List e(int pc) {
    LinkedList var2 = new LinkedList();
    if (this.h != null && this.h[pc]) {
      return var2;
    }

    int operandA = this.instructions.operandAAt(pc);
    int operandB = this.instructions.operandBAt(pc);
    int operandC = this.instructions.operandCAt(pc);
    int operandBx = this.instructions.operandBxAt(pc);
    switch (this.instructions.opcodeAt(pc)) {
      case MOVE:
        var2.add(new RegisterAssignmentOperation(pc, operandA, this.registers.g(operandB, pc)));
        break;
      case LOADK:
        var2.add(new RegisterAssignmentOperation(pc, operandA, this.constants.d(operandBx)));
        break;
      case LOADKX:
      default:
        return new ArrayList();
      case LOADBOOL:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                new ConstantExpression(
                    new LuaConstant(operandB != 0 ? LuaBoolean.a : LuaBoolean.b), -1)));
        break;
      case GETUPVAL:
        var2.add(new RegisterAssignmentOperation(pc, operandA, this.upvalues.b(operandB)));
        break;
      case GETTABUP:
        Expression expression = this.registers.h(operandC, pc);
        String var34 = this.a(expression, pc, 24);
        if (var34 != null && (!expression.d_() || expression.b() < 0)) {
          expression = this.a(var34);
        }

        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, new IndexExpression(this.upvalues.b(operandB), expression)));
        break;
      case GETGLOBAL:
        var2.add(new RegisterAssignmentOperation(pc, operandA, this.constants.h(operandBx)));
        break;
      case GETTABLE:
        Expression expression2 = this.registers.h(operandC, pc);
        String var33 = this.a(expression2, pc, 24);
        if (var33 != null && (!expression2.d_() || expression2.b() < 0)) {
          expression2 = this.a(var33);
        }

        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                new IndexExpression(this.b(this.registers.g(operandB, pc), pc, 6), expression2)));
        break;
      case NEWTABLE:
        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, new TableConstructorExpression(this.d(operandB), this.d(operandC))));
        break;
      case NEWTABLE50:
        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, new TableConstructorExpression(this.c(operandB), 1 << operandC)));
        break;
      case ADD:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.b(this.registers.h(operandB, pc), this.registers.h(operandC, pc))));
        break;
      case SUB:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.c(this.registers.h(operandB, pc), this.registers.h(operandC, pc))));
        break;
      case MUL:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.d(this.registers.h(operandB, pc), this.registers.h(operandC, pc))));
        break;
      case DIV:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.e(this.registers.h(operandB, pc), this.registers.h(operandC, pc))));
        break;
      case MOD:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.f(this.registers.h(operandB, pc), this.registers.h(operandC, pc))));
        break;
      case POW:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.g(this.registers.h(operandB, pc), this.registers.h(operandC, pc))));
        break;
      case IDIV:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.a(
                    this.registers.h(operandB, pc), this.registers.h(operandC, pc), this.g())));
        break;
      case BAND:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.b(
                    this.registers.h(operandB, pc), this.registers.h(operandC, pc), this.g())));
        break;
      case BOR:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.c(
                    this.registers.h(operandB, pc), this.registers.h(operandC, pc), this.g())));
        break;
      case BXOR:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.d(
                    this.registers.h(operandB, pc), this.registers.h(operandC, pc), this.g())));
        break;
      case SHL:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.e(
                    this.registers.h(operandB, pc), this.registers.h(operandC, pc), this.g())));
        break;
      case SHR:
        var2.add(
            new RegisterAssignmentOperation(
                pc,
                operandA,
                Expression.f(
                    this.registers.h(operandB, pc), this.registers.h(operandC, pc), this.g())));
        break;
      case UNM:
        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, Expression.a(this.registers.g(operandB, pc))));
        break;
      case NOT:
        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, Expression.b(this.registers.g(operandB, pc))));
        break;
      case LEN:
        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, Expression.c(this.registers.g(operandB, pc))));
        break;
      case BNOT:
        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, Expression.a(this.registers.g(operandB, pc), this.g())));
        break;
      case CONCAT:
        Expression expression3 = this.registers.g(operandC, pc);

        while (operandC-- > operandB) {
          expression3 = Expression.a(this.registers.g(operandC, pc), expression3);
        }

        if (!expression3.d_() || expression3.b() < 0) {
          String var32 = this.a(expression3, pc, 24);
          if (var32 != null) {
            expression3 = this.a(var32);
          }
        }

        var2.add(new RegisterAssignmentOperation(pc, operandA, expression3));
      case TESTSET:
      case JMP:
      case EQ:
      case LT:
      case LE:
      case TEST:
      case TEST50:
      case FORLOOP:
      case FORPREP:
      case TFORLOOP:
      case TFORCALL:
      case TFORPREP:
      case CLOSE:
        break;
      case CLOSURE:
        LuaPrototype prototype = this.childPrototypes[operandBx];
        if (prototype.upvalues != null) {
          for (int index = 0; index < prototype.upvalues.length; index++) {
            if (prototype.upvalues[index].inStack) {
              this.G.add(prototype.upvalues[index].index);
            }
          }
        }

        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, new ClosureExpression(prototype, this.declarations, pc + 1)));
        if (this.prototype.chunk.version.e()) {
          for (int var31 = 0; var31 < prototype.upvalueCount; var31++) {
            this.g[pc + 1 + var31] = true;
          }
        }
        break;
      case LOADNIL:
        int var20;
        if (this.prototype.chunk.version.d()) {
          var20 = operandB;
        } else {
          var20 = operandA + operandB;
        }

        while (operandA <= var20) {
          var2.add(new RegisterAssignmentOperation(pc, operandA, Expression.q));
          operandA++;
        }
        break;
      case SELF:
        Expression expression4 = this.registers.g(operandB, pc);
        var2.add(new RegisterAssignmentOperation(pc, operandA + 1, expression4));
        var2.add(
            new RegisterAssignmentOperation(
                pc, operandA, new IndexExpression(expression4, this.registers.h(operandC, pc))));
        break;
      case CALL:
        boolean var18 = operandC >= 3 || operandC == 0;
        int var29 = operandB;
        int var38 = operandC;
        if (operandB == 0) {
          operandB = this.registerCount - operandA;
        }

        if (operandC == 0) {
          operandC = this.registerCount - operandA + 1;
        }

        Expression expression5 = this.b(this.registers.g(operandA, pc), pc, 6);
        Expression[] expressions = new Expression[operandB - 1];

        for (int var12 = operandA + 1; var12 <= operandA + operandB - 1; var12++) {
          expressions[var12 - operandA - 1] = this.b(this.registers.g(var12, pc), pc, 6);
        }

        if (var29 == 2
            && var38 == 2
            && (this.a(expression5)
                || this.a(this.registers.i(operandA, pc))
                || this.b(operandA, pc))) {
          Expression expression6 = expressions[0];
          if (!expression6.d_()) {
            Expression expression7 = this.registers.i(operandA + 1, pc);
            if (expression7 != null && expression7.d_()) {
              expression6 = expression7;
            }
          }

          String var42 = this.c(expression6);
          if (var42 != null) {
            this.registers.c(pc);
            var2.add(
                new RegisterAssignmentOperation(pc, operandA, new UpvalueExpression(var42, -1)));
            break;
          }
        }

        if (!this.g() && !var18) {
          Expression expression8 = this.a(expression5, expressions);
          if (expression8 != null && operandC == 2) {
            var2.add(new RegisterAssignmentOperation(pc, operandA, expression8));
            break;
          }
        }

        FunctionCallExpression functionCall =
            new FunctionCallExpression(expression5, expressions, var18);
        if (operandC == 1) {
          var2.add(new ExpressionOperation(pc, functionCall));
        } else if (operandC == 2 && !var18) {
          var2.add(new RegisterAssignmentOperation(pc, operandA, functionCall));
        } else {
          for (int var43 = operandA; var43 <= operandA + operandC - 2; var43++) {
            var2.add(new RegisterAssignmentOperation(pc, var43, functionCall));
          }
        }
        break;
      case VARARG:
        boolean var17 = operandB != 2;
        if (operandB == 1) {
          throw new IllegalStateException();
        }

        if (operandB == 0) {
          operandB = this.registerCount - operandA + 1;
        }

        VarargExpression var28 = new VarargExpression(operandB - 1, var17);

        for (int var37 = operandA; var37 <= operandA + operandB - 2; var37++) {
          var2.add(new RegisterAssignmentOperation(pc, var37, var28));
        }
        break;
      case SETUPVAL:
        var2.add(
            new UpvalueAssignmentOperation(
                pc, this.upvalues.a(operandB), this.registers.g(operandA, pc)));
        break;
      case SETTABUP:
        var2.add(
            new TableAssignmentOperation(
                pc,
                this.upvalues.b(operandA),
                this.registers.h(operandB, pc),
                this.registers.h(operandC, pc),
                true,
                pc));
        break;
      case SETGLOBAL:
        var2.add(
            new GlobalAssignmentOperation(
                pc, this.constants.c(operandBx), this.registers.g(operandA, pc)));
        break;
      case SETTABLE:
        var2.add(
            new TableAssignmentOperation(
                pc,
                this.registers.g(operandA, pc),
                this.registers.h(operandB, pc),
                this.registers.h(operandC, pc),
                true,
                pc));
        break;
      case TAILCALL:
        if (operandB == 0) {
          operandB = this.registerCount - operandA;
        }

        Expression expression9 = this.registers.g(operandA, pc);
        Expression[] expressions2 = new Expression[operandB - 1];

        for (int var35 = operandA + 1; var35 <= operandA + operandB - 1; var35++) {
          expressions2[var35 - operandA - 1] = this.registers.g(var35, pc);
        }

        FunctionCallExpression functionCall2 =
            new FunctionCallExpression(expression9, expressions2, true);
        var2.add(new ReturnOperation(pc, functionCall2));
        this.g[pc + 1] = true;
        break;
      case RETURN:
        if (operandB == 0) {
          operandB = this.registerCount - operandA + 1;
        }

        Expression[] expressions3 = new Expression[operandB - 1];

        for (int var26 = operandA; var26 <= operandA + operandB - 2; var26++) {
          expressions3[var26 - operandA] = this.registers.g(var26, pc);
        }

        var2.add(new ReturnOperation(pc, expressions3));
        break;
      case SETLIST50:
      case SETLISTO:
        Expression expression10 = this.registers.i(operandA, pc);
        int var25 = operandBx % 32;

        for (int var9 = 1; var9 <= var25 + 1; var9++) {
          var2.add(
              new TableAssignmentOperation(
                  pc,
                  expression10,
                  new ConstantExpression(new LuaConstant(operandBx - var25 + var9), -1),
                  this.registers.g(operandA + var9, pc),
                  false,
                  this.registers.j(operandA + var9, pc)));
        }
        break;
      case SETLIST:
        if (operandC == 0) {
          operandC = this.instructions.wordAt(pc + 1);
          this.g[pc + 1] = true;
        }

        if (operandB == 0) {
          operandB = this.registerCount - operandA - 1;
        }

        Expression expression11 = this.registers.i(operandA, pc);

        for (int var8 = 1; var8 <= operandB; var8++) {
          var2.add(
              new TableAssignmentOperation(
                  pc,
                  expression11,
                  new ConstantExpression(new LuaConstant((operandC - 1) * 50 + var8), -1),
                  this.registers.g(operandA + var8, pc),
                  false,
                  this.registers.j(operandA + var8, pc)));
        }
    }

    return var2;
  }

  private void k() {
    this.j = new boolean[this.instructionCount + 1];
    Arrays.fill(this.j, false);
    int pc = 1;

    while (pc <= this.instructionCount) {
      if (this.instructions.opcodeAt(pc) == Opcode.JMP) {
        if (this.instructions.signedOperandBxAt(pc) < 0) {
          this.j[pc + 1 + this.instructions.signedOperandBxAt(pc)] = true;
        } else {
        }
      } else {
      }

      pc++;
    }
  }

  private AssignmentStatement a(
      InstructionOperation instructionOperation, int var2, int pc, ControlFlowBlock block) {
    AssignmentStatement assignment = null;
    boolean var6 = false;
    Statement statement = instructionOperation.a(this.registers, block);
    if (statement != null) {
      if (statement instanceof AssignmentStatement) {
        assignment = (AssignmentStatement) statement;
        if (instructionOperation instanceof RegisterAssignmentOperation) {
          if (!assignment.c().r()) {
            if (this.registers.f(((RegisterAssignmentOperation) instructionOperation).a, var2)) {
              return null;
            }
          } else {
          }
        } else {
        }

        if (!assignment.c().r()) {
          block.a(statement);
        } else {
          var6 = true;
        }
      } else {
        block.a(statement);
      }

      if (assignment == null) {
        return assignment;
      }

      ArrayList var8 = new ArrayList();
      ArrayList var9 = new ArrayList();

      while (true) {
        if (pc < block.c) {
          if (this.f(pc)) {
            AssignmentTarget target = this.e(pc, var2 + 1);
            Expression expression = this.f(pc, var2 + 1);
            assignment.a(target, expression);
            if (this.instructions.opcodeAt(pc) == Opcode.MOVE) {
              if (expression != null) {
                var8.add(this.instructions.operandAAt(pc));
                var9.add(expression);
              }
            } else {
            }

            this.g[pc] = true;
            pc++;

            continue;
          }

          break;
        }

        break;
      }

      int var10 = 0;

      while (var10 < var8.size()) {
        this.registers.a((Integer) var8.get(var10), var2, (Expression) var9.get(var10));
        var10++;
      }

      if (var6) {
        if (!assignment.c().r()) {
          block.a(statement);
        } else {
        }
      } else {
        return assignment;
      }
    }

    return assignment;
  }

  private void d(int var1, int var2) {
    int var3 = 1;
    ValueStack conditionStack = new ValueStack();
    conditionStack.a((ControlFlowBlock) this.J.get(0));
    this.g = new boolean[var2 + 1];

    for (int index = var1; index <= var2; index++) {
      if ((index & 4095) == 0) {
        OutputWriter.g();
      }

      InstructionOperation instructionOperation = null;

      while (((ControlFlowBlock) conditionStack.b()).c <= index) {
        ControlFlowBlock block = (ControlFlowBlock) conditionStack.c();
        instructionOperation = block.a(this);
        if (instructionOperation != null) {
          break;
        }
      }

      if (instructionOperation == null) {
        while (var3 < this.J.size() && ((ControlFlowBlock) this.J.get(var3)).b <= index) {
          conditionStack.a((ControlFlowBlock) this.J.get(var3++));
        }
      }

      ControlFlowBlock controlFlowBlock = (ControlFlowBlock) conditionStack.b();
      this.registers.d(index);
      if (instructionOperation == null) {
        Integer var8 = (Integer) this.k.remove(index);
        if (var8 != null) {
          controlFlowBlock.a(new GotoStatement(var8));
        }

        Set var9 = (Set) this.l.remove(index);
        if (var9 != null) {
          for (int var11 : (Iterable<Integer>) (Iterable<?>) (var9)) {
            controlFlowBlock.a(new LabelStatement(var11));
          }
        }
      }

      if (this.g[index]) {
        List var17 = this.registers.a(index);
        if (!var17.isEmpty()) {
          AssignmentStatement assignment = new AssignmentStatement();
          assignment.a(((LocalDeclaration) var17.get(0)).startPc);

          for (LocalDeclaration declaration : (Iterable<LocalDeclaration>) (Iterable<?>) (var17)) {
            assignment.b(
                new LocalTarget(declaration), this.registers.i(declaration.register, index));
          }

          ((ControlFlowBlock) conditionStack.b()).a(assignment);
        }
      } else {
        List var16 = this.e(index);
        List var18 = this.registers.a(instructionOperation == null ? index : index - 1);
        AssignmentStatement assignment2 = null;
        if (instructionOperation == null) {
          if (this.instructions.opcodeAt(index) == Opcode.LOADNIL) {
            assignment2 = new AssignmentStatement();
            int var23 = 0;

            for (InstructionOperation instructionOperation2 :
                (Iterable<InstructionOperation>) (Iterable<?>) (var16)) {
              RegisterAssignmentOperation var14 =
                  (RegisterAssignmentOperation) instructionOperation2;
              instructionOperation2.a(this.registers, controlFlowBlock);
              if (this.registers.a(var14.a, var14.d)) {
                assignment2.b(this.registers.k(var14.a, var14.d), var14.b);
                var23++;
              }
            }

            if (var23 > 0) {
              controlFlowBlock.a(assignment2);
            }
          } else if (this.instructions.opcodeAt(index) == Opcode.TFORPREP) {
            var18.clear();
          } else {
            for (InstructionOperation instructionOperation3 :
                (Iterable<InstructionOperation>) (Iterable<?>) (var16)) {
              AssignmentStatement assignment3 =
                  this.a(instructionOperation3, index, index + 1, controlFlowBlock);
              if (assignment3 != null) {
                assignment2 = assignment3;
              }
            }

            if (assignment2 != null && assignment2.c().r()) {
              controlFlowBlock.a(assignment2);
            }
          }
        } else {
          assignment2 = this.a(instructionOperation, index, index, controlFlowBlock);
        }

        if (instructionOperation != null) {
          Integer var25 = (Integer) this.k.remove(index);
          if (var25 != null) {
            controlFlowBlock.a(new GotoStatement(var25));
          }

          Set var30 = (Set) this.l.remove(index);
          if (var30 != null) {
            for (int var35 : (Iterable<Integer>) (Iterable<?>) (var30)) {
              controlFlowBlock.a(new LabelStatement(var35));
            }
          }
        }

        if (assignment2 != null && !var18.isEmpty()) {
          assignment2.a(((LocalDeclaration) var18.get(0)).startPc);

          for (LocalDeclaration declaration2 : (Iterable<LocalDeclaration>) (Iterable<?>) (var18)) {
            assignment2.b(
                new LocalTarget(declaration2), this.registers.i(declaration2.register, index + 1));
          }
        }

        if (instructionOperation == null
            && assignment2 == null
            && !var18.isEmpty()
            && this.instructions.opcodeAt(index) != Opcode.FORPREP
            && (this.instructions.opcodeAt(index) != Opcode.JMP
                || this.instructions.opcodeAt(
                        index + 1 + this.instructions.signedOperandBxAt(index))
                    != this.s)) {
          assignment2 = new AssignmentStatement();
          assignment2.a(((LocalDeclaration) var18.get(0)).startPc);

          for (LocalDeclaration declaration3 : (Iterable<LocalDeclaration>) (Iterable<?>) (var18)) {
            assignment2.b(
                new LocalTarget(declaration3), this.registers.i(declaration3.register, index));
          }

          ((ControlFlowBlock) conditionStack.b()).a(assignment2);
        }

        if (instructionOperation != null) {
          index--;
        }
      }
    }
  }

  private boolean f(int pc) {
    switch (this.instructions.opcodeAt(pc)) {
      case MOVE:
        return this.registers.a(this.instructions.operandAAt(pc), pc)
            && !this.registers.b(this.instructions.operandBAt(pc), pc);
      case SETUPVAL:
      case SETGLOBAL:
        return !this.registers.b(this.instructions.operandAAt(pc), pc);
      case SETTABUP:
      case SETTABLE:
        int operandC = this.instructions.operandCAt(pc);
        if (this.constants.a(operandC)) {
          return false;
        }

        return !this.registers.b(operandC, pc);
      default:
        return false;
    }
  }

  private AssignmentTarget e(int pc, int var2) {
    switch (this.instructions.opcodeAt(pc)) {
      case MOVE:
        return this.registers.k(this.instructions.operandAAt(pc), pc);
      case SETUPVAL:
        return new UpvalueTarget(this.upvalues.a(this.instructions.operandBAt(pc)));
      case SETTABUP:
        int operandA = this.instructions.operandAAt(pc);
        int operandB = this.instructions.operandBAt(pc);
        return new TableTarget(this.upvalues.b(operandA), this.registers.h(operandB, var2));
      case SETGLOBAL:
        return new GlobalTarget(this.constants.c(this.instructions.operandBxAt(pc)));
      case SETTABLE:
        return new TableTarget(
            this.registers.g(this.instructions.operandAAt(pc), var2),
            this.registers.h(this.instructions.operandBAt(pc), var2));
      default:
        throw new IllegalStateException();
    }
  }

  private Expression f(int pc, int var2) {
    int operandA = this.instructions.operandAAt(pc);
    int operandB = this.instructions.operandBAt(pc);
    int operandC = this.instructions.operandCAt(pc);
    switch (this.instructions.opcodeAt(pc)) {
      case MOVE:
        return this.registers.i(operandB, var2);
      case SETUPVAL:
        return this.registers.g(operandA, var2);
      case SETTABUP:
        break;
      case SETGLOBAL:
        return this.registers.g(operandA, var2);
      case SETTABLE:
        break;
      default:
        throw new IllegalStateException();
    }

    if (this.constants.a(operandC)) {
      throw new IllegalStateException();
    } else {
      return this.registers.g(operandC, var2);
    }
  }

  private FunctionBodyBlock a(boolean var1) {
    ArrayList var2 = this.J;
    this.J = new ArrayList();
    FunctionBodyBlock functionBody = new FunctionBodyBlock(this.prototype, this.instructionCount);
    this.J.add(functionBody);
    boolean[] var4 = new boolean[this.instructionCount + 1];
    boolean[] var5 = new boolean[this.instructionCount + 1];
    if (!var1) {
      for (ControlFlowBlock block : (Iterable<ControlFlowBlock>) (Iterable<?>) (var2)) {
        if (block instanceof InfiniteLoopBlock) {
          this.J.add(block);
        }

        if (block instanceof BreakBlock) {
          this.J.add(block);
          var4[block.b] = true;
        }
      }

      LinkedList var33 = new LinkedList();

      for (ControlFlowBlock controlFlowBlock :
          (Iterable<ControlFlowBlock>) (Iterable<?>) (this.J)) {
        if (controlFlowBlock instanceof InfiniteLoopBlock) {
          for (ControlFlowBlock controlFlowBlock2 :
              (Iterable<ControlFlowBlock>) (Iterable<?>) (this.J)) {
            if (controlFlowBlock != controlFlowBlock2
                && controlFlowBlock.b == controlFlowBlock2.b) {
              if (controlFlowBlock.c < controlFlowBlock2.c) {
                var33.add(controlFlowBlock);
                var5[controlFlowBlock.c - 1] = true;
              } else {
                var33.add(controlFlowBlock2);
                var5[controlFlowBlock2.c - 1] = true;
              }
            }
          }
        }
      }

      for (ControlFlowBlock controlFlowBlock3 :
          (Iterable<ControlFlowBlock>) (Iterable<?>) (var33)) {
        this.J.remove(controlFlowBlock3);
      }
    }

    this.g = new boolean[this.instructionCount + 1];
    ValueStack conditionStack = new ValueStack();
    boolean var37 = false;
    boolean var39 = false;
    int var40 = -1;

    for (int index = 1; index <= this.instructionCount; index++) {
      if (!this.g[index]) {
        switch (this.instructions.opcodeAt(index)) {
          case TESTSET:
            var39 = true;
            var40 = index + 2 + this.instructions.signedOperandBxAt(index + 1);
            conditionStack.a(
                new TestSetCondition(
                    this.instructions.operandAAt(index),
                    this.instructions.operandBAt(index),
                    this.instructions.operandCAt(index) != 0,
                    index,
                    index + 2,
                    index + 2 + this.instructions.signedOperandBxAt(index + 1)));
            this.g[index + 1] = true;
            continue;
          case CLOSURE:
          case LOADNIL:
          case SELF:
          case CALL:
          case VARARG:
          case TFORLOOP:
          case TFORCALL:
          default:
            var37 = this.k(index);
            break;
          case JMP:
            var37 = true;
            int pc = index + 1 + this.instructions.signedOperandBxAt(index);
            if (pc >= 2
                && this.instructions.opcodeAt(pc - 1) == Opcode.LOADBOOL
                && this.instructions.operandCAt(pc - 1) != 0) {
              conditionStack.a(
                  new BooleanCondition(
                      this.instructions.operandAAt(pc - 1), false, index, index + 1, pc));
              this.g[index + 1] = true;
            } else if (this.instructions.opcodeAt(pc) == this.s && !this.g[pc]) {
              int operandA = this.instructions.operandAAt(pc);
              int operandC = this.instructions.operandCAt(pc);
              if (operandC == 0) {
                throw new IllegalStateException();
              }

              this.registers.a(operandA, pc, index + 1);
              this.registers.a(operandA + 1, pc, index + 1);
              this.registers.a(operandA + 2, pc, index + 1);
              this.registers.l(operandA, pc + 1);
              this.registers.l(operandA + 1, pc + 1);
              this.registers.l(operandA + 2, pc + 1);

              for (int var70 = 1; var70 <= operandC; var70++) {
                this.registers.b(operandA + 2 + var70, index, pc + 2);
              }

              this.g[pc] = true;
              this.g[pc + 1] = true;
              this.J.add(
                  new GenericForBlock(
                      this.prototype, index + 1, pc + 2, operandA, operandC, this.registers));
            } else if (this.instructions.opcodeAt(pc) == this.t && !this.g[pc]) {
              int operandA2 = this.instructions.operandAAt(pc);
              this.registers.a(operandA2, pc, index + 1);
              this.registers.a(operandA2 + 1, pc, index + 1);
              this.registers.a(operandA2 + 2, pc, index + 1);
              this.g[pc] = true;
              this.J.add(
                  new NumericForBlock(
                      this.prototype, index + 1, pc + 1, operandA2, this.registers));
            } else if (this.instructions.signedOperandBxAt(index) == 2
                && this.instructions.opcodeAt(index + 1) == Opcode.LOADBOOL
                && this.instructions.operandCAt(index + 1) != 0
                && this.instructions.opcodeAt(index + 2) == Opcode.LOADBOOL
                && this.instructions.operandCAt(index + 2) == 0) {
              for (int var57 = 0; var57 < conditionStack.d(); var57++) {
                BranchCondition condition = (BranchCondition) conditionStack.a(var57);
                if (condition.c == index + 1) {
                  condition.c = pc;
                }
              }

              this.g[index] = true;
              if (System.getenv(new String("XL_VF_DEBUG")) != null) {
                System.err.println(
                    new String("[BI-FIX] line=")
                        + index
                        + new String(" tline=")
                        + pc
                        + new String(" pendingAdjusted"));
              }
            } else if (this.instructions.signedOperandBxAt(index) == 2
                && this.instructions.opcodeAt(index + 1) == Opcode.LOADBOOL
                && this.instructions.operandCAt(index + 1) != 0) {
              if (System.getenv(new String("XL_VF_DEBUG")) != null) {
                StringBuilder builder =
                    new StringBuilder(new String("[BI] line="))
                        .append(index)
                        .append(new String(" tline="))
                        .append(pc)
                        .append(new String(" prevOp="))
                        .append(index >= 2 ? this.instructions.opcodeAt(index - 1) : -1)
                        .append(new String(" [line+1]=LOADBOOL C="))
                        .append(this.instructions.operandCAt(index + 1))
                        .append(new String(" [line+2]="))
                        .append(this.instructions.opcodeAt(index + 2))
                        .append(new String(" [tline]="))
                        .append(this.instructions.opcodeAt(pc))
                        .append(new String(" tlineJumpTarget="))
                        .append(
                            this.instructions.opcodeAt(pc) == Opcode.JMP
                                ? String.valueOf(pc + 1 + this.instructions.signedOperandBxAt(pc))
                                : new String("-"));
                System.err.println(builder);
              }

              this.J.add(new BooleanIndicatorBlock(this.prototype, index));
            } else if (this.instructions.opcodeAt(pc) == Opcode.JMP
                && this.instructions.signedOperandBxAt(pc) + pc == index) {
              if (var1) {
                this.J.add(new InfiniteLoopBlock(this.prototype, index, pc + 1));
              }

              this.g[pc] = true;
            } else if (this.instructions.opcodeAt(pc) == Opcode.FORLOOP
                || this.instructions.opcodeAt(pc) == Opcode.TFORLOOP) {
              this.g[index] = true;
            } else if ((var1 || var5[index] || this.j[index + 1]) && !var4[index]) {
              if (pc > index) {
                var4[index] = true;
                this.J.add(new BreakBlock(this.prototype, index, pc));
              } else {
                ControlFlowBlock controlFlowBlock4 = this.i(index);
                if (controlFlowBlock4 != null
                    && controlFlowBlock4.b()
                    && this.instructions.opcodeAt(controlFlowBlock4.c) == Opcode.JMP
                    && this.instructions.signedOperandBxAt(controlFlowBlock4.c)
                            + controlFlowBlock4.c
                            + 1
                        == pc) {
                  var4[index] = true;
                  this.J.add(new BreakBlock(this.prototype, index, controlFlowBlock4.c));
                } else {
                  this.c(new InfiniteLoopBlock(this.prototype, pc, index + 1));
                }
              }
            }
            break;
          case EQ:
            EqualityCondition var48 =
                new EqualityCondition(
                    this.instructions.operandBAt(index),
                    this.instructions.operandCAt(index),
                    this.instructions.operandAAt(index) != 0,
                    index,
                    index + 2,
                    index + 2 + this.instructions.signedOperandBxAt(index + 1));
            conditionStack.a(var48);
            this.g[index + 1] = true;
            if (this.instructions.opcodeAt(var48.c) == Opcode.LOADBOOL) {
              if (this.instructions.operandCAt(var48.c) != 0) {
                var48.e = true;
                var48.g = this.instructions.operandAAt(var48.c);
              } else if (var48.c - 1 >= 1
                  && this.instructions.opcodeAt(var48.c - 1) == Opcode.LOADBOOL
                  && this.instructions.operandCAt(var48.c - 1) != 0) {
                var48.e = true;
                var48.g = this.instructions.operandAAt(var48.c);
              }
            }
            continue;
          case LT:
            LessThanCondition var47 =
                new LessThanCondition(
                    this.instructions.operandBAt(index),
                    this.instructions.operandCAt(index),
                    this.instructions.operandAAt(index) != 0,
                    index,
                    index + 2,
                    index + 2 + this.instructions.signedOperandBxAt(index + 1));
            conditionStack.a(var47);
            this.g[index + 1] = true;
            if (this.instructions.opcodeAt(var47.c) == Opcode.LOADBOOL) {
              if (this.instructions.operandCAt(var47.c) != 0) {
                var47.e = true;
                var47.g = this.instructions.operandAAt(var47.c);
              } else if (var47.c - 1 >= 1
                  && this.instructions.opcodeAt(var47.c - 1) == Opcode.LOADBOOL
                  && this.instructions.operandCAt(var47.c - 1) != 0) {
                var47.e = true;
                var47.g = this.instructions.operandAAt(var47.c);
              }
            }
            continue;
          case LE:
            LessEqualCondition var46 =
                new LessEqualCondition(
                    this.instructions.operandBAt(index),
                    this.instructions.operandCAt(index),
                    this.instructions.operandAAt(index) != 0,
                    index,
                    index + 2,
                    index + 2 + this.instructions.signedOperandBxAt(index + 1));
            conditionStack.a(var46);
            this.g[index + 1] = true;
            if (this.instructions.opcodeAt(var46.c) == Opcode.LOADBOOL) {
              if (this.instructions.operandCAt(var46.c) != 0) {
                var46.e = true;
                var46.g = this.instructions.operandAAt(var46.c);
              } else if (var46.c - 1 >= 1
                  && this.instructions.opcodeAt(var46.c - 1) == Opcode.LOADBOOL
                  && this.instructions.operandCAt(var46.c - 1) != 0) {
                var46.e = true;
                var46.g = this.instructions.operandAAt(var46.c);
              }
            }
            continue;
          case TEST:
            conditionStack.a(
                new RegisterTestCondition(
                    this.instructions.operandAAt(index),
                    this.instructions.operandCAt(index) != 0,
                    index,
                    index + 2,
                    index + 2 + this.instructions.signedOperandBxAt(index + 1)));
            this.g[index + 1] = true;
            continue;
          case TEST50:
            if (this.instructions.operandAAt(index) == this.instructions.operandBAt(index)) {
              conditionStack.a(
                  new RegisterTestCondition(
                      this.instructions.operandAAt(index),
                      this.instructions.operandCAt(index) != 0,
                      index,
                      index + 2,
                      index + 2 + this.instructions.signedOperandBxAt(index + 1)));
            } else {
              var39 = true;
              var40 = index + 2 + this.instructions.signedOperandBxAt(index + 1);
              conditionStack.a(
                  new TestSetCondition(
                      this.instructions.operandAAt(index),
                      this.instructions.operandBAt(index),
                      this.instructions.operandCAt(index) != 0,
                      index,
                      index + 2,
                      index + 2 + this.instructions.signedOperandBxAt(index + 1)));
            }

            this.g[index + 1] = true;
            continue;
          case FORLOOP:
            throw new IllegalStateException();
          case FORPREP:
            var37 = true;
            this.J.add(
                new NumericForBlock(
                    this.prototype,
                    index + 1,
                    index + 2 + this.instructions.signedOperandBxAt(index),
                    this.instructions.operandAAt(index),
                    this.registers));
            this.g[index + 1 + this.instructions.signedOperandBxAt(index)] = true;
            this.registers.a(
                this.instructions.operandAAt(index),
                index,
                index + 1 + this.instructions.signedOperandBxAt(index));
            this.registers.a(
                this.instructions.operandAAt(index) + 1,
                index,
                index + 1 + this.instructions.signedOperandBxAt(index));
            this.registers.a(
                this.instructions.operandAAt(index) + 2,
                index,
                index + 1 + this.instructions.signedOperandBxAt(index));
            this.registers.b(
                this.instructions.operandAAt(index) + 3,
                index,
                index + 1 + this.instructions.signedOperandBxAt(index));
            break;
          case TFORPREP:
            var37 = true;
            int pc2 = index + 1 + this.instructions.signedOperandBxAt(index);
            int operandA3 = this.instructions.operandAAt(pc2);
            int operandC2 = this.instructions.operandCAt(pc2);
            this.registers.a(operandA3, pc2, index + 1);
            this.registers.a(operandA3 + 1, pc2, index + 1);
            this.registers.a(operandA3 + 2, pc2, index + 1);
            this.registers.l(operandA3, pc2 + 1);
            this.registers.l(operandA3 + 1, pc2 + 1);
            this.registers.l(operandA3 + 2, pc2 + 1);

            for (int var14 = 1; var14 <= operandC2; var14++) {
              this.registers.b(operandA3 + 2 + var14, index, pc2 + 1);
            }

            this.g[pc2] = true;
            this.g[pc2 + 1] = true;
            this.J.add(
                new GenericForBlock(
                    this.prototype, index + 1, pc2 + 2, operandA3, operandC2, this.registers));
        }
      }

      if (index + 1 <= this.instructionCount && this.j[index + 1]) {
        var37 = true;
      }

      if (var39 && var40 == index + 1) {
        var37 = true;
      }

      if (conditionStack.a()) {
        var37 = false;
      }

      if (var37) {
        var37 = false;
        ValueStack var50 = new ValueStack();
        ValueStack var60 = new ValueStack();

        do {
          boolean var67 = conditionStack.b() instanceof TestSetCondition;
          int pc3 = ((BranchCondition) conditionStack.b()).c;
          boolean var15 = false;
          if (conditionStack.b() instanceof BooleanCondition) {
            var67 = true;
            var15 = true;
            if (this.instructions.operandCAt(pc3) != 0) {
              pc3 += 2;
            } else {
              pc3++;
            }
          } else if (((BranchCondition) conditionStack.b()).e) {
            if (this.instructions.opcodeAt(((BranchCondition) conditionStack.b()).b)
                    != Opcode.LOADBOOL
                || this.instructions.operandCAt(((BranchCondition) conditionStack.b()).b) == 0) {
              var67 = true;
              if (this.instructions.operandCAt(pc3) != 0) {
                pc3 += 2;
              } else {
                pc3++;
              }

              var15 = true;
            }
          } else if (pc3 - 3 >= 1
              && this.instructions.opcodeAt(pc3 - 2) == Opcode.LOADBOOL
              && this.instructions.operandCAt(pc3 - 2) != 0
              && this.instructions.opcodeAt(pc3 - 3) == Opcode.JMP
              && this.instructions.signedOperandBxAt(pc3 - 3) == 2) {
            if (conditionStack.b() instanceof RegisterTestCondition) {
              RegisterTestCondition var77 = (RegisterTestCondition) conditionStack.b();
              if (var77.h == this.instructions.operandAAt(pc3 - 2)) {
                var67 = true;
              }
            }
          } else if (pc3 - 2 >= 1
              && this.instructions.opcodeAt(pc3 - 1) == Opcode.LOADBOOL
              && this.instructions.operandCAt(pc3 - 1) != 0
              && this.instructions.opcodeAt(pc3 - 2) == Opcode.JMP
              && this.instructions.signedOperandBxAt(pc3 - 2) == 2) {
            if (conditionStack.b() instanceof RegisterTestCondition) {
              var67 = true;
              pc3++;
            }
          } else if (pc3 - 1 >= 1
              && this.instructions.opcodeAt(pc3) == Opcode.LOADBOOL
              && this.instructions.operandCAt(pc3) != 0
              && this.instructions.opcodeAt(pc3 - 1) == Opcode.JMP
              && this.instructions.signedOperandBxAt(pc3 - 1) == 2) {
            if (conditionStack.b() instanceof RegisterTestCondition) {
              var67 = true;
              pc3 += 2;
            }
          } else if (pc3 - 1 >= 1
              && this.registers.b(this.l(pc3 - 1), pc3 - 1)
              && pc3 > ((BranchCondition) conditionStack.b()).a) {
            LocalDeclaration declaration = this.registers.d(this.l(pc3 - 1), pc3 - 1);
            if (declaration.startPc == pc3 - 1 && declaration.endPc > pc3 - 1) {
              var67 = true;
            }
          }

          if (!var15
              && pc3 - 1 == ((BranchCondition) conditionStack.b()).b
              && this.instructions.opcodeAt(((BranchCondition) conditionStack.b()).b)
                  == Opcode.LOADBOOL
              && this.instructions.operandCAt(((BranchCondition) conditionStack.b()).b) != 0) {
            K = null;
            int pc4 = ((BranchCondition) conditionStack.b()).b;
            pc3 = pc4 + 2;
            int operandA4 = this.instructions.operandAAt(pc4);
            var50.a(this.b(conditionStack, pc3, operandA4));
            ((BranchCondition) var50.b()).g = operandA4;
            ((BranchCondition) var50.b()).c = pc3;
            ((BranchCondition) var50.b()).b = pc4;
          } else if (var67) {
            K = null;
            int var78 = ((BranchCondition) conditionStack.b()).g;
            int var17 = ((BranchCondition) conditionStack.b()).b;
            var50.a(this.a(conditionStack, pc3, var78));
            ((BranchCondition) var50.b()).g = var78;
            ((BranchCondition) var50.b()).c = pc3;
            ((BranchCondition) var50.b()).b = var17;
          } else {
            K = new ValueStack();
            var50.a(this.a(conditionStack));
            K.e();
          }

          var60.a(K);
        } while (!conditionStack.a());

        while (true) {
          BranchCondition branchCondition = (BranchCondition) var50.c();
          ValueStack var73 = (ValueStack) var60.c();
          int pc5 = this.g(branchCondition.b);
          boolean var80 = pc5 >= 1;
          if (var80 && this.instructions.opcodeAt(pc5) == Opcode.JMP && pc5 != branchCondition.c) {
            pc5 += 1 + this.instructions.signedOperandBxAt(pc5);
          }

          if (var80 && pc5 == branchCondition.c) {
            ControlFlowBlock controlFlowBlock5 = this.h(branchCondition.b);
            ControlFlowBlock controlFlowBlock6 = this.i(branchCondition.b);
            int var19 = controlFlowBlock5.c;
            if (controlFlowBlock5 == controlFlowBlock6) {
              var19--;
            }

            for (int pc6 = var19; pc6 >= Math.max(branchCondition.b, controlFlowBlock5.b); pc6--) {
              if (this.instructions.opcodeAt(pc6) == Opcode.JMP
                  && pc6 + 1 + this.instructions.signedOperandBxAt(pc6) == pc5) {
                branchCondition.c = pc6;
                break;
              }
            }
          }

          boolean var84 =
              branchCondition.c >= 2
                  && this.instructions.opcodeAt(branchCondition.c - 1) == Opcode.JMP;
          int var85 =
              var84
                  ? branchCondition.c + this.instructions.signedOperandBxAt(branchCondition.c - 1)
                  : -1;
          int var86 = var85;
          ControlFlowBlock controlFlowBlock7 = this.j(branchCondition.b);
          boolean var21 = System.getenv(new String("XL_VF_DEBUG")) != null;
          if (var21) {
            System.err.printf(
                new String(
                    "[BR] cond begin=%d end=%d hasTail=%b tail=%d origTail=%d enc=%s"
                        + " encLoopback=%d%n"),
                branchCondition.b,
                branchCondition.c,
                var84,
                var85,
                var86,
                controlFlowBlock7 == null
                    ? new String("null")
                    : controlFlowBlock7.getClass().getSimpleName(),
                controlFlowBlock7 == null ? -1 : controlFlowBlock7.e());
          }

          if (controlFlowBlock7 != null) {
            if (controlFlowBlock7.e() == branchCondition.c) {
              if (var21) {
                System.err.printf(
                    new String("[BR]   fix-A loopback==cond.end: cond.end %d -> %d%n"),
                    branchCondition.c,
                    controlFlowBlock7.c - 1);
              }

              branchCondition.c = controlFlowBlock7.c - 1;
              var84 =
                  branchCondition.c >= 2
                      && this.instructions.opcodeAt(branchCondition.c - 1) == Opcode.JMP;
              var85 =
                  var84
                      ? branchCondition.c
                          + this.instructions.signedOperandBxAt(branchCondition.c - 1)
                      : -1;
            }

            if (var84 && controlFlowBlock7.e() == var85) {
              boolean var22 =
                  branchCondition.c == controlFlowBlock7.c
                      && branchCondition.b - 1 >= 1
                      && this.instructions.opcodeAt(branchCondition.b - 1) == Opcode.JMP
                      && branchCondition.b
                              + this.instructions.signedOperandBxAt(branchCondition.b - 1)
                          == branchCondition.c;
              if (!var22) {
                if (var21) {
                  System.err.printf(
                      new String("[BR]   fix-B loopback==tail: tail %d -> %d%n"),
                      var85,
                      controlFlowBlock7.c - 1);
                }

                var85 = controlFlowBlock7.c - 1;
              }
            }
          }

          boolean var88 = false;
          if (!branchCondition.d) {
            for (int pc7 = branchCondition.b; pc7 < branchCondition.c; pc7++) {
              if (this.instructions.opcodeAt(pc7) == Opcode.JMP
                  && pc7 + 1 + this.instructions.signedOperandBxAt(pc7) == branchCondition.c) {
                this.g[pc7] = true;
                branchCondition.c = pc7;
                var84 = false;
                var85 = -1;
                var88 = true;
                break;
              }
            }
          }

          if (branchCondition.d) {
            if (var21) {
              System.err.printf(
                  new String("[BR]   -> SetBlock begin=%d end=%d%n"),
                  branchCondition.b,
                  branchCondition.c);
            }

            boolean var93 = branchCondition.b == branchCondition.c;
            if (this.instructions.opcodeAt(branchCondition.b) == Opcode.JMP
                && this.instructions.signedOperandBxAt(branchCondition.b) == 2
                && this.instructions.opcodeAt(branchCondition.b + 1) == Opcode.LOADBOOL
                && this.instructions.operandCAt(branchCondition.b + 1) != 0) {
              var93 = true;
            }

            this.J.add(
                new SetConditionBlock(
                    this.prototype,
                    branchCondition,
                    branchCondition.g,
                    index,
                    branchCondition.b,
                    branchCondition.c,
                    var93,
                    this.registers));
          } else if (this.instructions.opcodeAt(branchCondition.b) == Opcode.LOADBOOL
              && this.instructions.operandCAt(branchCondition.b) != 0) {
            if (var21) {
              System.err.printf(
                  new String("[BR]   -> CompareBlock(begin) begin=%d end=%d%n"),
                  branchCondition.b,
                  branchCondition.c);
            }

            int pc8 = branchCondition.b;
            int operandA5 = this.instructions.operandAAt(pc8);
            if (this.instructions.operandBAt(pc8) == 0) {
              branchCondition = branchCondition.a();
            }

            this.J.add(
                new CompareAssignmentBlock(
                    this.prototype, pc8, pc8 + 2, operandA5, branchCondition));
          } else if (branchCondition.c < branchCondition.b) {
            if (var21) {
              System.err.printf(
                  new String("[BR]   -> While/Repeat begin=%d end=%d isBreak[end-1]=%b%n"),
                  branchCondition.b,
                  branchCondition.c,
                  var4[branchCondition.c - 1]);
            }

            if (var4[branchCondition.c - 1]) {
              this.g[branchCondition.c - 1] = true;
              this.J.add(
                  new WhileLoopBlock(this.prototype, branchCondition.a(), var86, this.registers));
            } else {
              this.J.add(new RepeatUntilBlock(this.prototype, branchCondition, this.registers));
            }
          } else if (var84 && this.a(branchCondition)) {
            for (int var90 = branchCondition.b; var90 < branchCondition.c; var90++) {
              this.g[var90] = true;
            }

            int var91 =
                branchCondition.b + 1 + this.instructions.signedOperandBxAt(branchCondition.b);
            Set var94 = (Set) this.l.get(var91);
            if (var94 == null) {
              var94 = new LinkedHashSet();
              this.l.put(var91, var94);
            }

            var94.add(var91);
            IfThenBlock ifBlock =
                new IfThenBlock(this.prototype, branchCondition, var73, this.registers);
            ifBlock.a(new GotoStatement(var91));
            this.J.add(ifBlock);
          } else if (!var84) {
            this.a(branchCondition, var73, var4, controlFlowBlock7, var88);
          } else {
            Opcode opcode = this.instructions.opcodeAt(branchCondition.c - 2);
            boolean var24 =
                opcode == Opcode.EQ
                    || opcode == Opcode.LE
                    || opcode == Opcode.LT
                    || opcode == Opcode.TEST
                    || opcode == Opcode.TESTSET
                    || opcode == Opcode.TEST50;
            if (var21) {
              System.err.printf(
                  new String(
                      "[BR]   -> hasTail begin=%d end=%d tail=%d isEndCondJump=%b"
                          + " pass-tailcheck=%b%n"),
                  branchCondition.b,
                  branchCondition.c,
                  var85,
                  var24,
                  var85 > branchCondition.c || var85 == branchCondition.c && !var24);
            }

            if (var85 > branchCondition.c || var85 == branchCondition.c && !var24) {
              Opcode opcode2 = this.instructions.opcodeAt(var85 - 1);
              int jumpOffset = this.instructions.signedOperandBxAt(var85 - 1);
              int var99 = var85 + jumpOffset;
              boolean var28 = this.prototype.chunk.version.a(opcode2);
              if (var21) {
                System.err.printf(
                    new String(
                        "[BR]     tailcheck tail=%d endOp=%s loopback2=%d breakable=%b leBegin=%b"
                            + " isBreak[tail-1]=%b%n"),
                    var85,
                    opcode2,
                    var99,
                    var28,
                    var99 <= branchCondition.b,
                    var4[var85 - 1]);
              }

              if (var28 && var99 <= branchCondition.b && !var4[var85 - 1]) {
                boolean var100 = false;

                for (ControlFlowBlock controlFlowBlock8 :
                    (Iterable<ControlFlowBlock>) (Iterable<?>) (this.J)) {
                  if (controlFlowBlock8.b()
                      && controlFlowBlock8.a(branchCondition.b)
                      && controlFlowBlock8.c == var85) {
                    var100 = true;
                    break;
                  }
                }

                if (var100 && !var4[branchCondition.c - 1]) {
                  if (System.getenv(new String("XL_VF_DEBUG")) != null) {
                    System.err.println(
                        new String("[COND] line=")
                            + index
                            + new String(" restore if-break begin=")
                            + branchCondition.b
                            + new String(" end=")
                            + branchCondition.c
                            + new String(" tail=")
                            + var85);
                  }

                  var4[branchCondition.c - 1] = true;
                  this.g[branchCondition.c - 1] = false;
                  this.J.add(new BreakBlock(this.prototype, branchCondition.c - 1, var85));
                }

                this.J.add(new IfThenBlock(this.prototype, branchCondition, var73, this.registers));
              } else {
                boolean var29 = false;

                for (int var31 : (Iterable<Integer>) (Iterable<?>) (this.l.keySet())) {
                  if (var31 >= branchCondition.c && var31 < var85) {
                    var29 = true;
                    break;
                  }
                }

                if (!var29) {
                  for (int var104 : (Iterable<Integer>) (Iterable<?>) (this.k.values())) {
                    if (var104 >= branchCondition.c && var104 < var85) {
                      var29 = true;
                      break;
                    }
                  }
                }

                if (var29) {
                  this.J.add(
                      new IfThenBlock(this.prototype, branchCondition, var73, this.registers));
                } else {
                  this.g[branchCondition.c - 1] = true;
                  boolean var102 = var85 == branchCondition.c;
                  IfThenElseBlock var105 =
                      new IfThenElseBlock(
                          this.prototype, branchCondition, var86, var102, this.registers);
                  this.J.add(var105);
                  if (!var102) {
                    ElseBlock elseBlock = new ElseBlock(this.prototype, branchCondition.c, var85);
                    this.J.add(elseBlock);
                  }
                }
              }
            } else {
              int var25 = var85;
              boolean var26 = false;

              for (int var27 = var25; var27 < branchCondition.b; var27++) {
                if (!this.g[var27] && this.k(var27)) {
                  var26 = true;
                  break;
                }
              }

              if (var25 < branchCondition.b && !var26) {
                this.g[branchCondition.c - 1] = true;
                this.J.add(
                    new WhileLoopBlock(this.prototype, branchCondition, var86, this.registers));
              } else {
                this.a(branchCondition, var73, var4, controlFlowBlock7, var88);
              }
            }
          }

          if (var50.a()) {
            break;
          }
        }
      }
    }

    for (LocalDeclaration declaration2 : this.declarations) {
      if (!declaration2.h && !declaration2.i) {
        boolean var74 = true;

        for (ControlFlowBlock controlFlowBlock9 :
            (Iterable<ControlFlowBlock>) (Iterable<?>) (this.J)) {
          if (controlFlowBlock9.a(declaration2.startPc)
              && controlFlowBlock9.a() == declaration2.endPc) {
            var74 = false;
            break;
          }
        }

        if (var74) {
          this.J.add(new DoEndBlock(this.prototype, declaration2.startPc, declaration2.endPc + 1));
        }
      }
    }

    ListIterator var43 = this.J.listIterator();

    while (var43.hasNext()) {
      ControlFlowBlock controlFlowBlock10 = (ControlFlowBlock) var43.next();
      if (controlFlowBlock10 instanceof BreakBlock && this.g[controlFlowBlock10.b]) {
        BreakBlock var62 = (BreakBlock) controlFlowBlock10;
        var43.remove();
        if (this.g(var62.b) == -1) {
          this.a(var62.b, var62.e);
        }
      }
    }

    var43 = this.J.listIterator();

    while (var43.hasNext()) {
      ControlFlowBlock controlFlowBlock11 = (ControlFlowBlock) var43.next();
      if (controlFlowBlock11 instanceof BreakBlock) {
        BreakBlock var63 = (BreakBlock) controlFlowBlock11;
        if (this.g(var63.b) == -1) {
          var43.remove();
          this.a(var63.b, var63.e);
        }
      }
    }

    boolean var54;
    do {
      var54 = false;
      var43 = this.J.listIterator();

      while (var43.hasNext()) {
        ControlFlowBlock controlFlowBlock12 = (ControlFlowBlock) var43.next();
        if (controlFlowBlock12 instanceof InfiniteLoopBlock
            && this.a(controlFlowBlock12)
            && this.instructions.opcodeAt(controlFlowBlock12.c - 1) == Opcode.JMP
            && controlFlowBlock12.c + this.instructions.signedOperandBxAt(controlFlowBlock12.c - 1)
                == controlFlowBlock12.b) {
          var43.remove();
          this.a(controlFlowBlock12.c - 1, controlFlowBlock12.b);
          var54 = true;
        }
      }
    } while (var54);

    Collections.sort(this.J);
    K = null;
    return functionBody;
  }

  private boolean a(BranchCondition condition) {
    if (condition.c - 1 != condition.b + 1) {
      return false;
    }

    if (this.instructions.opcodeAt(condition.b) != Opcode.JMP) {
      return false;
    }

    if (this.instructions.opcodeAt(condition.b + 1) != Opcode.JMP) {
      return false;
    }

    int var2 = condition.b + 1 + this.instructions.signedOperandBxAt(condition.b);
    int var3 = condition.b + 2 + this.instructions.signedOperandBxAt(condition.b + 1);
    return var2 == var3 && var2 > condition.c;
  }

  private int g(int var1) {
    int var2 = Integer.MAX_VALUE;
    Iterator iterator = this.J.iterator();

    while (iterator.hasNext()) {
      ControlFlowBlock block = (ControlFlowBlock) iterator.next();
      if (block.b()) {
        if (block.a(var1)) {
          var2 = Math.min(var2, block.c);
        } else {
        }
      } else {
      }
    }

    if (var2 == Integer.MAX_VALUE) {
      return -1;
    } else {
      return var2;
    }
  }

  private ControlFlowBlock h(int var1) {
    ControlFlowBlock block = (ControlFlowBlock) this.J.get(0);
    ControlFlowBlock controlFlowBlock = block;
    int var4 = 1;
    {
      while (true) {
        if (var4 >= this.J.size()) {
          return controlFlowBlock;
        }

        ControlFlowBlock controlFlowBlock2 = (ControlFlowBlock) this.J.get(var4);
        if (controlFlowBlock2.c()) {
          if (controlFlowBlock.a(controlFlowBlock2)) {
            if (controlFlowBlock2.a(var1)) {
              if (!controlFlowBlock2.d) {
                controlFlowBlock = controlFlowBlock2;
              } else {
              }
            } else {
            }
          } else {
          }
        } else {
        }

        var4++;
      }
    }
  }

  private ControlFlowBlock b(ControlFlowBlock block) {
    ControlFlowBlock controlFlowBlock = (ControlFlowBlock) this.J.get(0);
    ControlFlowBlock controlFlowBlock2 = controlFlowBlock;
    int var4 = 1;
    {
      while (true) {
        if (var4 >= this.J.size()) {
          return controlFlowBlock2;
        }

        ControlFlowBlock controlFlowBlock3 = (ControlFlowBlock) this.J.get(var4);
        if (controlFlowBlock3 == block) {
        } else {
          if (controlFlowBlock3.a(block)) {
            if (controlFlowBlock2.a(controlFlowBlock3)) {
              controlFlowBlock2 = controlFlowBlock3;
            } else {
            }
          } else {
          }
        }

        var4++;
      }
    }
  }

  private ControlFlowBlock i(int var1) {
    ControlFlowBlock block = (ControlFlowBlock) this.J.get(0);
    ControlFlowBlock controlFlowBlock = block;

    for (int index = 1; index < this.J.size(); index++) {
      ControlFlowBlock controlFlowBlock2 = (ControlFlowBlock) this.J.get(index);
      if (controlFlowBlock.a(controlFlowBlock2)
          && controlFlowBlock2.a(var1)
          && controlFlowBlock2.b()
          && !controlFlowBlock2.d) {
        controlFlowBlock = controlFlowBlock2;
      }
    }

    return controlFlowBlock == block ? null : controlFlowBlock;
  }

  private ControlFlowBlock j(int var1) {
    ControlFlowBlock block = (ControlFlowBlock) this.J.get(0);
    ControlFlowBlock controlFlowBlock = block;

    for (int index = 1; index < this.J.size(); index++) {
      ControlFlowBlock controlFlowBlock2 = (ControlFlowBlock) this.J.get(index);
      if (controlFlowBlock.a(controlFlowBlock2)
          && controlFlowBlock2.a(var1)
          && controlFlowBlock2.d()
          && !controlFlowBlock2.d) {
        controlFlowBlock = controlFlowBlock2;
      }
    }

    return controlFlowBlock == block ? null : controlFlowBlock;
  }

  private void a(
      BranchCondition condition,
      ValueStack conditionStack,
      boolean[] var3,
      ControlFlowBlock block,
      boolean var5) {
    boolean var6 = System.getenv(new String("XL_VF_DEBUG")) != null;
    ControlFlowBlock controlFlowBlock = this.i(condition.b);
    boolean var8 = condition.c - 1 == condition.b;
    int var9 = var8 ? condition.b : condition.b - 1;
    boolean var10 =
        !var5
            && condition.b - 1 >= 1
            && this.instructions.opcodeAt(condition.b - 1) == Opcode.JMP
            && condition.b + this.instructions.signedOperandBxAt(condition.b - 1) == condition.c
            && (var3[var9]
                || controlFlowBlock != null && controlFlowBlock.c == condition.c
                || block != null && block.c == condition.c);
    if (var10) {
      int var11 =
          !(controlFlowBlock instanceof InfiniteLoopBlock)
                  && !(controlFlowBlock instanceof WhileLoopBlock)
              ? -1
              : controlFlowBlock.e();
      int var12 = controlFlowBlock != null ? controlFlowBlock.c : -1;

      for (int index = condition.b; index < condition.c; index++) {
        if (this.instructions.opcodeAt(index) == Opcode.JMP) {
          int var14 = index + 1 + this.instructions.signedOperandBxAt(index);
          boolean var15 = var14 == var12 || var8 && var14 == var11;
          if (!var15) {
            var10 = false;
            break;
          }
        }
      }
    }

    if (!var10) {
      this.c(new IfThenBlock(this.prototype, condition, conditionStack, this.registers));
    } else {
      if (var6) {
        int var16 =
            !(controlFlowBlock instanceof InfiniteLoopBlock)
                    && !(controlFlowBlock instanceof WhileLoopBlock)
                ? -1
                : controlFlowBlock.e();
        int var18 = controlFlowBlock != null ? controlFlowBlock.c : -1;
        System.err.printf(
            new String(
                "[BR2] emitIfThenEndBlock entry begin=%d end=%d gotoCut=%b tailOnly=%b breakLine=%d"
                    + " enc=%s encEnd=%d brkEnc=%s brkEncEnd=%d loopback=%d brkExit=%d%n"),
            condition.b,
            condition.c,
            var5,
            var8,
            var9,
            block == null ? new String("null") : block.getClass().getSimpleName(),
            block == null ? -1 : block.c,
            controlFlowBlock == null
                ? new String("null")
                : controlFlowBlock.getClass().getSimpleName(),
            controlFlowBlock == null ? -1 : controlFlowBlock.c,
            var16,
            var18);
      }

      BreakBlock var17 = null;
      if (var3[var9]) {
        for (ControlFlowBlock controlFlowBlock2 :
            (Iterable<ControlFlowBlock>) (Iterable<?>) (this.J)) {
          if (controlFlowBlock2 instanceof BreakBlock
              && controlFlowBlock2.b == var9
              && ((BreakBlock) controlFlowBlock2).e == condition.c) {
            var17 = (BreakBlock) controlFlowBlock2;
            break;
          }
        }

        if (var17 != null) {
          this.J.remove(var17);
        }
      }

      BranchCondition branchCondition = condition.a();
      if (var8) {
        int var22 = branchCondition.b;
        branchCondition.b = branchCondition.c;
        branchCondition.c = var22;
      } else {
        branchCondition.b = var9;
        branchCondition.c = condition.b;
      }

      this.c(new IfThenBlock(this.prototype, branchCondition, conditionStack, this.registers));
      if (!var3[var9]) {
        if (var6) {
          System.err.printf(
              new String("[BR]   -> if-break restore begin=%d end=%d breakLine=%d tailOnly=%b%n"),
              condition.b,
              condition.c,
              var9,
              var8);
        }

        var3[var9] = true;
        this.g[var9] = false;
        this.c(new BreakBlock(this.prototype, var9, condition.c));
      } else if (var17 != null) {
        this.g[var9] = false;
        this.c(var17);
      }
    }
  }

  private void c(ControlFlowBlock block) {
    int var2;
    label32:
    {
      var2 = this.J.size();
      {
        while (true) {
          if (var2 <= 1) {
            break label32;
          }

          if (((ControlFlowBlock) this.J.get(var2 - 1)).b <= block.b) {
            break label32;
          }

          var2--;
        }
      }
    }

    this.J.add(var2, block);
  }

  public BranchCondition a(ValueStack conditionStack) {
    BranchCondition condition = (BranchCondition) conditionStack.c();
    if (K != null) {
      K.a(condition);
    }

    if (condition instanceof TestSetCondition) {
      throw new IllegalStateException();
    }

    int var3 = condition.b;
    if (this.instructions.opcodeAt(condition.b) == Opcode.JMP) {
      var3 += 1 + this.instructions.signedOperandBxAt(condition.b);
    } else {
    }

    while (true) {
      if (conditionStack.a()) {
        return condition;
      }

      BranchCondition branchCondition = (BranchCondition) conditionStack.b();
      if (branchCondition instanceof TestSetCondition) {
        return condition;
      }

      if (branchCondition.c == var3) {
        condition = new OrCondition(this.a(conditionStack).a(), condition);
      } else {
        if (branchCondition.c != condition.c) {
          return condition;
        }

        condition = new AndCondition(this.a(conditionStack), condition);
      }
    }
  }

  public BranchCondition a(ValueStack conditionStack, int var2, int var3) {
    conditionStack.a(new AssignmentCondition(var2 - 1, var2, var2));
    return this.a(conditionStack, false, var2, var3);
  }

  public BranchCondition b(ValueStack conditionStack, int var2, int var3) {
    BranchCondition condition = (BranchCondition) conditionStack.c();
    boolean var5 = false;
    if (this.instructions.operandBAt(condition.b) == 0) {
      var5 = true;
    } else {
    }

    condition.b = var2;
    condition.c = var2;
    conditionStack.a(condition);
    return this.a(conditionStack, var5, var2, var3);
  }

  private int g(int var1, int var2) {
    int pc = var1;

    while (true) {
      if (pc >= 1) {
        if (this.instructions.opcodeAt(pc) == Opcode.LOADBOOL) {
          if (var2 != -1) {
            if (this.instructions.operandAAt(pc) != var2) {
              break;
            }
          } else {
          }

          pc--;

          continue;
        }

        break;
      }

      break;
    }

    if (pc == var1) {
      return pc;
    } else {
      if (this.instructions.operandCAt(++pc) != 0) {
        return pc + 2;
      } else {
        return pc + 1;
      }
    }
  }

  private BranchCondition a(ValueStack conditionStack, boolean var2, int var3, int var4) {
    BranchCondition condition = (BranchCondition) conditionStack.c();
    int var6 = condition.b;
    int var7 = condition.c;
    if (var2) {
      condition = condition.a();
    }

    var6 = this.g(var6, var4);
    var7 = this.g(var7, var4);
    int var8 = condition.g;

    while (!conditionStack.a()) {
      BranchCondition branchCondition = (BranchCondition) conditionStack.b();
      int pc = branchCondition.c;
      boolean var10;
      if (this.instructions.opcodeAt(pc) != Opcode.LOADBOOL
          || var4 != -1 && this.instructions.operandAAt(pc) != var4) {
        if (branchCondition instanceof TestSetCondition) {
          TestSetCondition var12 = (TestSetCondition) branchCondition;
          var10 = var12.i;
        } else if (branchCondition instanceof RegisterTestCondition) {
          RegisterTestCondition var15 = (RegisterTestCondition) branchCondition;
          var10 = var15.i;
        } else {
          var10 = false;
          if (pc >= var3) {
            break;
          }
        }
      } else {
        var10 = this.instructions.operandBAt(pc) != 0;
        pc = this.g(pc, var4);
      }

      int var16;
      if (var10 == var2) {
        var16 = var7;
      } else {
        var16 = var6;
      }

      if (var16 != pc) {
        if (!(condition instanceof TestSetCondition)) {
          conditionStack.a(condition);
          condition = this.a(conditionStack);
        }
        break;
      }

      if (var16 != pc) {
        var10 = !var10;
      }

      if (var10) {
        condition = new OrCondition(this.a(conditionStack, var10, var3, var4), condition);
      } else {
        condition = new AndCondition(this.a(conditionStack, var10, var3, var4), condition);
      }

      condition.c = pc;
    }

    condition.d = true;
    condition.g = var8;
    return condition;
  }

  private boolean k(int var1) {
    return this.h(var1, -1);
  }

  private boolean h(int pc, int var2) {
    switch (this.instructions.opcodeAt(pc)) {
      case MOVE:
      case LOADK:
      case LOADBOOL:
      case GETUPVAL:
      case GETTABUP:
      case GETGLOBAL:
      case GETTABLE:
      case NEWTABLE:
      case NEWTABLE50:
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
      case UNM:
      case NOT:
      case LEN:
      case BNOT:
      case CONCAT:
      case CLOSURE:
        return this.registers.b(this.instructions.operandAAt(pc), pc)
            || this.instructions.operandAAt(pc) == var2;
      case LOADKX:
      default:
        return false;
      case TESTSET:
      case EQ:
      case LT:
      case LE:
      case TEST:
      case TEST50:
      case SETLIST50:
      case SETLISTO:
      case SETLIST:
        return false;
      case LOADNIL:
        for (int index = this.instructions.operandAAt(pc);
            index <= this.instructions.operandBAt(pc);
            index++) {
          if (this.registers.b(index, pc)) {
            return true;
          }
        }

        return false;
      case SELF:
        return this.registers.b(this.instructions.operandAAt(pc), pc)
            || this.registers.b(this.instructions.operandAAt(pc) + 1, pc);
      case CALL:
        int operandA = this.instructions.operandAAt(pc);
        int operandC = this.instructions.operandCAt(pc);
        if (operandC == 1) {
          return true;
        } else {
          if (operandC == 0) {
            operandC = this.registerCount - operandA + 1;
          }

          for (int var9 = operandA; var9 < operandA + operandC - 1; var9++) {
            if (this.registers.b(var9, pc)) {
              return true;
            }
          }

          return operandC == 2 && operandA == var2;
        }
      case VARARG:
        int operandA2 = this.instructions.operandAAt(pc);
        int operandB = this.instructions.operandBAt(pc);
        if (operandB == 0) {
          operandB = this.registerCount - operandA2 + 1;
        }

        for (int var5 = operandA2; var5 < operandA2 + operandB - 1; var5++) {
          if (this.registers.b(var5, pc)) {
            return true;
          }
        }

        return false;
      case JMP:
      case FORLOOP:
      case FORPREP:
      case TFORLOOP:
      case TFORCALL:
      case TFORPREP:
      case SETUPVAL:
      case SETTABUP:
      case SETGLOBAL:
      case SETTABLE:
      case TAILCALL:
      case RETURN:
      case CLOSE:
        return true;
    }
  }

  private int l(int pc) {
    switch (this.instructions.opcodeAt(pc)) {
      case MOVE:
        return this.instructions.operandAAt(pc);
      case LOADK:
        return this.instructions.operandAAt(pc);
      case LOADKX:
        break;
      case LOADBOOL:
        return this.instructions.operandAAt(pc);
      case GETUPVAL:
        return this.instructions.operandAAt(pc);
      case GETTABUP:
        return this.instructions.operandAAt(pc);
      case GETGLOBAL:
        return this.instructions.operandAAt(pc);
      case GETTABLE:
        return this.instructions.operandAAt(pc);
      case NEWTABLE:
        return this.instructions.operandAAt(pc);
      case NEWTABLE50:
        return this.instructions.operandAAt(pc);
      case ADD:
        return this.instructions.operandAAt(pc);
      case SUB:
        return this.instructions.operandAAt(pc);
      case MUL:
        return this.instructions.operandAAt(pc);
      case DIV:
        return this.instructions.operandAAt(pc);
      case MOD:
        return this.instructions.operandAAt(pc);
      case POW:
        return this.instructions.operandAAt(pc);
      case IDIV:
        return this.instructions.operandAAt(pc);
      case BAND:
        return this.instructions.operandAAt(pc);
      case BOR:
        return this.instructions.operandAAt(pc);
      case BXOR:
        return this.instructions.operandAAt(pc);
      case SHL:
        return this.instructions.operandAAt(pc);
      case SHR:
        return this.instructions.operandAAt(pc);
      case UNM:
        return this.instructions.operandAAt(pc);
      case NOT:
        return this.instructions.operandAAt(pc);
      case LEN:
        return this.instructions.operandAAt(pc);
      case BNOT:
        return this.instructions.operandAAt(pc);
      case CONCAT:
        return this.instructions.operandAAt(pc);
      case TESTSET:
        return -1;
      case CLOSURE:
        return this.instructions.operandAAt(pc);
      case LOADNIL:
        if (this.instructions.operandAAt(pc) == this.instructions.operandBAt(pc)) {
          return this.instructions.operandAAt(pc);
        }

        return -1;
      case SELF:
        return -1;
      case CALL:
        if (this.instructions.operandCAt(pc) == 2) {
          return this.instructions.operandAAt(pc);
        }

        return -1;
      case VARARG:
        if (this.instructions.operandCAt(pc) == 2) {
          return this.instructions.operandBAt(pc);
        }

        return -1;
      case JMP:
        return -1;
      case EQ:
        return -1;
      case LT:
        return -1;
      case LE:
        return -1;
      case TEST:
        return -1;
      case TEST50:
        break;
      case FORLOOP:
        return -1;
      case FORPREP:
        return -1;
      case TFORLOOP:
        return -1;
      case TFORCALL:
        return -1;
      case TFORPREP:
        break;
      case SETUPVAL:
        return -1;
      case SETTABUP:
        return -1;
      case SETGLOBAL:
        return -1;
      case SETTABLE:
        return -1;
      case TAILCALL:
        return -1;
      case RETURN:
        return -1;
      case SETLIST50:
        return -1;
      case SETLISTO:
        return -1;
      case SETLIST:
        return -1;
      case CLOSE:
        return -1;
      default:
    }

    return -1;
  }
}
