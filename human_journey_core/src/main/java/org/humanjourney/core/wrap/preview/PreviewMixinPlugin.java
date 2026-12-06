package org.humanjourney.core.wrap.preview;
import java.util.*;import org.spongepowered.asm.mixin.extensibility.*;import org.objectweb.asm.tree.ClassNode;
public final class PreviewMixinPlugin implements IMixinConfigPlugin{
 public boolean shouldApplyMixin(String target,String mixin){
  if(!PreviewPolicy.jvmOptIn()||!org.humanjourney.core.wrap.WrapMixinPlugin.supported())return false;
  var mods=net.minecraftforge.fml.loading.FMLLoader.getLoadingModList();
  if(mods!=null)for(String id:List.of("sodium","embeddium","rubidium","oculus","iris","optifine"))if(mods.getModFileById(id)!=null)return false;
  return true;
 }
 public void onLoad(String p){}public String getRefMapperConfig(){return null;}public void acceptTargets(Set<String>a,Set<String>b){}public List<String> getMixins(){return null;}public void preApply(String n,ClassNode c,String m,IMixinInfo i){}public void postApply(String n,ClassNode c,String m,IMixinInfo i){}
}
