package xl.bytecode;

import java.util.List;

public class ParsedList extends ChunkObject {
  public final ChunkInteger a;
  private final List b;

  public ParsedList(ChunkInteger chunkInteger, List var2) {
    this.a = chunkInteger;
    this.b = var2;
  }

  public ChunkObject a(int var1) {
    return (ChunkObject) this.b.get(var1);
  }

  public ChunkObject[] a(ChunkObject[] var1) {
    this.a.a(new ParsedListArrayCopy(this, var1));
    return var1;
  }

  // $VF: synthetic method
  static List a(ParsedList parsedList) {
    return parsedList.b;
  }
}
