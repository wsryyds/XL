package xl.bytecode;

import java.nio.ByteBuffer;

class ReadClassicStringByte implements Runnable {
  // $VF: synthetic field
  final StringBuilder a;
  // $VF: synthetic field
  final ByteBuffer b;
  // $VF: synthetic field
  final ClassicStringReader c;

  ReadClassicStringByte(ClassicStringReader var1, StringBuilder builder, ByteBuffer buffer) {
    this.c = var1;
    this.a = builder;
    this.b = buffer;
  }

  @Override
  public void run() {
    this.a.append((char) (0xFF & this.b.get()));
  }
}
