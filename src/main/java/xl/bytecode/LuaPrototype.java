package xl.bytecode;

public class LuaPrototype extends ChunkObject {
  public LuaChunk chunk;
  public LuaPrototype parent;
  public int[] instructions;
  public LocalVariableInfo[] locals;
  public LuaValue[] constants;
  public UpvalueInfo[] upvalues;
  public LuaPrototype[] children;
  public int maxStackSize;
  public int upvalueCount;
  public int parameterCount;
  public int varargFlags;
  public boolean strippedDebugInfo;
  public int firstLine = 0;
  public int lastLine = 0;
  public LuaString sourceName = null;
  public ParsedList lineInfo = null;
  public ParsedList upvalueNames = null;

  public LuaPrototype(
      LuaChunk chunk,
      int[] var2,
      LocalVariableInfo[] locals2,
      LuaValue[] constants2,
      UpvalueInfo[] upvalues2,
      LuaPrototype[] prototypes,
      int var7,
      int var8,
      int var9,
      int var10) {
    this.chunk = chunk;
    this.instructions = var2;
    this.locals = locals2;
    this.constants = constants2;
    this.upvalues = upvalues2;
    this.children = prototypes;
    this.maxStackSize = var7;
    this.upvalueCount = var8;
    this.parameterCount = var9;
    this.varargFlags = var10;
    this.strippedDebugInfo = false;
  }
}
