package org.humanjourney.core.wrap.completion;
public final class CompletionHooks{
 public interface Step{}public interface Task{}public interface Decoration{}public interface Region{}
 public interface Cache{void hjCompletion$bind(Object scope,int center);boolean hjCompletion$bound();}
 private CompletionHooks(){}
}
