package org.humanjourney.core.wrap.completion.mixin;
import org.humanjourney.core.wrap.completion.*;
import org.spongepowered.asm.mixin.*;import org.spongepowered.asm.mixin.injection.*;
import net.minecraft.util.StaticCache2D;
/** Only a cache explicitly created by the proved completion transaction can translate X. */
@Mixin(StaticCache2D.class)
public abstract class CompletionCacheMixin implements CompletionHooks.Cache{
 @Unique private Object hjCompletion$scope;@Unique private int hjCompletion$center;
 public void hjCompletion$bind(Object scope,int center){if(hjCompletion$scope!=null)throw new IllegalStateException("completion cache already bound");hjCompletion$scope=scope;hjCompletion$center=center;}
 public boolean hjCompletion$ownedBy(Object scope){return hjCompletion$scope==scope;}
 public boolean hjCompletion$bound(){return hjCompletion$scope!=null;}
 @ModifyVariable(method={"get","contains"},at=@At("HEAD"),argsOnly=true,ordinal=0)
 private int hjCompletion$locate(int x){
  if(hjCompletion$scope==null)return x;
  int local=CompletionPlan.frameX(x,hjCompletion$center);
  if(local!=x&&!CompletionServer.cacheScope(hjCompletion$scope))throw new IllegalStateException("EXPIRED_COMPLETION_CACHE_SCOPE");
  return local;
 }
}
