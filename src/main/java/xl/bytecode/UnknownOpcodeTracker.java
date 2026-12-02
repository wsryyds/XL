package xl.bytecode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnknownOpcodeTracker {
  private static final UnknownOpcodeTracker INSTANCE = new UnknownOpcodeTracker();
  private final Map<Integer, Integer> countsByOpcode = new HashMap<>();
  private final Map<Integer, Integer> firstPcByOpcode = new HashMap<>();

  private UnknownOpcodeTracker() {}

  public int distinctCount() {
    return this.countsByOpcode.size();
  }

  public static UnknownOpcodeTracker instance() {
    return INSTANCE;
  }

  public void clear() {
    this.countsByOpcode.clear();
    this.firstPcByOpcode.clear();
  }

  public void record(int var1, int var2) {
    this.countsByOpcode.merge(var2, 1, Integer::sum);
    this.firstPcByOpcode.putIfAbsent(var2, var1);
  }

  public List sortedOpcodeNumbers() {
    ArrayList var1 = new ArrayList(this.countsByOpcode.keySet());
    Collections.sort(var1);
    return var1;
  }

  public int occurrenceCount(int var1) {
    return this.countsByOpcode.getOrDefault(var1, 0);
  }

  public int firstPc(int var1) {
    return this.firstPcByOpcode.getOrDefault(var1, 0);
  }
}
