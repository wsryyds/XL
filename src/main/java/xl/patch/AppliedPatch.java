package xl.patch;

import xl.bytecode.LuaPrototype;
import xl.bytecode.LuaString;
import xl.bytecode.LuaValue;

class AppliedPatch {
  final String a;
  final int b;
  final LuaPrototype c;
  final int d;
  final int e;
  final LuaValue f;
  final int g;
  final int h;
  final LuaString i;

  AppliedPatch(String var1, int var2, LuaPrototype prototype) {
    this(var1, var2, prototype, 0, -1, null, -1, -1, null);
  }

  AppliedPatch(
      String var1,
      int var2,
      LuaPrototype prototype,
      int var4,
      int var5,
      LuaValue luaValue,
      int var7,
      int var8,
      LuaString luaString) {
    this.a = var1;
    this.b = var2;
    this.c = prototype;
    this.d = var4;
    this.e = var5;
    this.f = luaValue;
    this.g = var7;
    this.h = var8;
    this.i = luaString;
  }
}
