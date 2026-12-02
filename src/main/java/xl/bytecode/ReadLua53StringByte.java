package xl.bytecode;

import java.nio.ByteBuffer;

class ReadLua53StringByte implements Runnable {
  boolean a;
  // $VF: synthetic field
  final StringBuilder b;
  // $VF: synthetic field
  final ByteBuffer c;
  // $VF: synthetic field
  final Lua53StringReader d;

  ReadLua53StringByte(Lua53StringReader var1, StringBuilder builder, ByteBuffer buffer) {
    this.d = var1;
    this.b = builder;
    this.c = buffer;
    this.a = true;
  }

  @Override
  public void run() {
    if (!this.a) {
      this.b.append((char) (0xFF & this.c.get()));
    } else {
      this.a = false;
    }
  }
}
