package org.humanjourney.core.wrap.completion;
import java.util.*;
/** Immutable, bounded diagnostic snapshot. Never mixes measurements from different jobs. */
public record CompletionAttempt(long id,String target,String phase,long inputBytes,long estimatedBytes,long inputLimit,long estimateLimit,int records,int total,boolean proofPassed,String failure,Map<String,Integer> stages,long changes){
 public CompletionAttempt{stages=Map.copyOf(stages);}
 public static CompletionAttempt empty(){return new CompletionAttempt(0,"none","OFF",0,0,CompletionPolicy.MAX_INPUT,CompletionPolicy.MAX_ESTIMATE,0,0,false,"",Map.of(),0);}
 public String describe(){return "attempt="+id+" target="+target+" phase="+phase+" records="+records+"/"+total+" proof_passed="+proofPassed
  +"\nfailure="+(failure.isEmpty()?"none":failure)+"\ninput_bytes="+inputBytes+" / "+inputLimit+" estimated_bytes="+estimatedBytes+" / "+estimateLimit+" (estimate, not peak RAM)"
  +"\nnative_stages="+new TreeMap<>(stages)+" observed_block_changes="+changes;}
}
