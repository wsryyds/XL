package xl.bytecode;

class ParsedListArrayCopy implements Runnable {
  private int c;
  // $VF: synthetic field
  final ChunkObject[] a;
  // $VF: synthetic field
  final ParsedList b;

  ParsedListArrayCopy(ParsedList parsedList, ChunkObject[] var2) {
    this.b = parsedList;
    this.a = var2;
    this.c = 0;
  }

  @Override
  public void run() {
    this.a[this.c] = (ChunkObject) ParsedList.a(this.b).get(this.c);
    this.c++;
  }
}
