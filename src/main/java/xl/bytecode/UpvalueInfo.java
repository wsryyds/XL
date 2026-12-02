package xl.bytecode;

public class UpvalueInfo extends ChunkObject {
  public boolean inStack;
  public int index;
  public String name;

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof UpvalueInfo)) {
      return false;
    } else {
      UpvalueInfo upvalue = (UpvalueInfo) other;
      if (this.inStack != upvalue.inStack || this.index != upvalue.index) {
        return false;
      } else {
        return this.name == upvalue.name
            ? true
            : this.name != null && this.name.equals(upvalue.name);
      }
    }
  }
}
