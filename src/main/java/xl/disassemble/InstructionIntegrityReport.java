package xl.disassemble;

import java.util.IdentityHashMap;

public final class InstructionIntegrityReport {
  public int instructionCount;
  public int suspiciousInstructionCount;
  public int prototypeCount;
  public int affectedPrototypeCount;
  public final IdentityHashMap suspiciousCountByPrototype = new IdentityHashMap();

  public boolean hasSuspiciousInstructions() {
    return this.suspiciousInstructionCount > 0;
  }
}
