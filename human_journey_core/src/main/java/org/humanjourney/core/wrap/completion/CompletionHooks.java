package org.humanjourney.core.wrap.completion;
public final class CompletionHooks{
 public interface Step{}public interface Storage{}public interface Full{}public interface Task{}public interface Holder{boolean hjCompletion$idle();int hjCompletion$ticketLevel();}public interface Decoration{}public interface Region{}
 public interface Cache{void hjCompletion$bind(Object scope,int center);boolean hjCompletion$bound();boolean hjCompletion$ownedBy(Object scope);}
 private CompletionHooks(){}
}
