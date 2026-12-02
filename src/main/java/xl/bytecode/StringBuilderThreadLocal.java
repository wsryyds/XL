package xl.bytecode;

class StringBuilderThreadLocal extends ThreadLocal {
  // $VF: synthetic field
  final LuaStringReader a;

  StringBuilderThreadLocal(LuaStringReader var1) {
    this.a = var1;
  }

  protected StringBuilder a() {
    return new StringBuilder();
  }

  // $VF: synthetic method
  @Override
  protected Object initialValue() {
    return this.a();
  }
}
