package xl.bytecode;

import java.nio.ByteBuffer;
import java.util.List;

class ReadListElement implements Runnable {
  // $VF: synthetic field
  final List a;
  // $VF: synthetic field
  final ByteBuffer b;
  // $VF: synthetic field
  final LuaChunk c;
  // $VF: synthetic field
  final ChunkObjectReader d;

  ReadListElement(ChunkObjectReader var1, List var2, ByteBuffer buffer, LuaChunk chunk) {
    this.d = var1;
    this.a = var2;
    this.b = buffer;
    this.c = chunk;
  }

  @Override
  public void run() {
    this.a.add(this.d.readElement(this.b, this.c));
  }
}
