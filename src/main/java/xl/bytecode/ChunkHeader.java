package xl.bytecode;

public class ChunkHeader extends ChunkObject {
  public final int a;
  public final ChunkIntegerReader integerReader;
  public final SizeTReader sizeTReader;
  public final LuaBooleanReader booleanReader;
  public final LuaNumberReader numberReader;
  public final LuaNumberReader floatReader;
  public final LuaNumberReader luaIntegerReader;
  public final LuaStringReader stringReader;
  public final ConstantReader constantReader;
  public final LocalVariableReader localReader;
  public final UpvalueReader upvalueReader;
  public final PrototypeReader prototypeReader;
  public final InstructionLayout instructionLayout;

  public ChunkHeader(
      int var1,
      ChunkIntegerReader var2,
      SizeTReader var3,
      LuaBooleanReader var4,
      LuaNumberReader numberReader2,
      LuaNumberReader numberReader3,
      LuaNumberReader numberReader4,
      LuaStringReader var8,
      ConstantReader var9,
      LocalVariableReader var10,
      UpvalueReader var11,
      PrototypeReader var12,
      InstructionLayout layout) {
    this.a = var1;
    this.integerReader = var2;
    this.sizeTReader = var3;
    this.booleanReader = var4;
    this.numberReader = numberReader2;
    this.floatReader = numberReader3;
    this.luaIntegerReader = numberReader4;
    this.stringReader = var8;
    this.constantReader = var9;
    this.localReader = var10;
    this.upvalueReader = var11;
    this.prototypeReader = var12;
    this.instructionLayout = layout;
  }
}
