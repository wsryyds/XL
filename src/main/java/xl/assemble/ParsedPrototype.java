package xl.assemble;

import xl.bytecode.LuaPrototype;

class ParsedPrototype {
  final LuaPrototype a;
  final int b;
  int c;

  ParsedPrototype(LuaPrototype prototype, int var2) {
    this.a = prototype;
    this.b = var2;
  }
}
