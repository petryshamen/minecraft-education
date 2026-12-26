package org.humanjourney.core.wrap.preview;
/** Scheduling outcomes only. Safety/data errors are never softened into success. */
public final class PreviewPreparation{
 public static boolean temporary(String s){
  return s.startsWith("STORAGE_BUDGET")||s.contains(" STORAGE_BUDGET ")||s.startsWith("SERVER_CACHE_BUDGET")||s.startsWith("CANCELLED_BEFORE_NATIVE")||s.startsWith("COMPLETION_QUEUE_BUDGET")||s.startsWith("GLOBAL_STORAGE_READ_BUDGET")||s.startsWith("PROOF_BUDGET")||s.startsWith("PREPARATION_TIMEOUT")||s.startsWith("COMPLETION_HEAP_HEADROOM")||s.startsWith("NATIVE_DEPENDENCY_BUSY")||s.startsWith("CANONICAL_GENERATION_HOLDERS_NOT_READY")||s.startsWith("PRIMARY_ACCESSIBILITY_NOT_READY")||s.startsWith("POST_COMPLETION_DEPENDENCY_NOT_READY")||s.startsWith("PROOF_TIMEOUT")||s.contains("TimeoutException");
 }
 private PreviewPreparation(){}
}
