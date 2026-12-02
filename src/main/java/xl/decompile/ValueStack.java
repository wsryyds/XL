package xl.decompile;

import java.util.ArrayList;
import java.util.Collections;

public class ValueStack {
  private final ArrayList a = new ArrayList();

  public boolean a() {
    return this.a.isEmpty();
  }

  public Object b() {
    return this.a.get(this.a.size() - 1);
  }

  public Object c() {
    return this.a.remove(this.a.size() - 1);
  }

  public void a(Object var1) {
    if (this.a.size() > 65536) {
      throw new IndexOutOfBoundsException(new String("Trying to push more than 65536 items!"));
    }

    this.a.add(var1);
  }

  public int d() {
    return this.a.size();
  }

  public Object a(int var1) {
    return this.a.get(var1);
  }

  public void e() {
    Collections.reverse(this.a);
  }
}
