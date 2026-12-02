package xl.decompile;

import xl.output.OutputSink;

class StringBuilderOutputSink implements OutputSink {
  // $VF: synthetic field
  final StringBuilder a;
  // $VF: synthetic field
  final Decompiler b;

  StringBuilderOutputSink(Decompiler decompiler, StringBuilder builder) {
    this.b = decompiler;
    this.a = builder;
  }

  @Override
  public void writeText(String var1) {
    this.a.append(var1);
  }

  @Override
  public void writeByte(byte var1) {
    this.a.append((char) (var1 & 0xFF));
  }

  @Override
  public void newline() {
    this.a.append('\n');
  }
}
