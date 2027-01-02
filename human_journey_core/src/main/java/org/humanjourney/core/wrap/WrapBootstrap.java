package org.humanjourney.core.wrap;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
public final class WrapBootstrap {
 public static void register(FMLJavaModLoadingContext context){
  org.humanjourney.core.wrap.completion.CompletionServer.register(context.getModBusGroup());
  org.humanjourney.core.wrap.traversal.TraversalNetwork.register();WrapProofNetwork.register();org.humanjourney.core.wrap.preview.PreviewNetwork.register();
  if(net.minecraftforge.fml.loading.FMLLoader.getDist()==net.minecraftforge.api.distmarker.Dist.CLIENT)try{Class.forName("org.humanjourney.core.wrap.traversal.client.TraversalClient").getMethod("register").invoke(null);Class.forName("org.humanjourney.core.wrap.client.WrapProofClient").getMethod("register").invoke(null);Class.forName("org.humanjourney.core.wrap.preview.client.PreviewClient").getMethod("register").invoke(null);}catch(ReflectiveOperationException e){throw new IllegalStateException("Wrap client proof registration failed",e);}
  context.registerConfig(ModConfig.Type.SERVER,WrapConfig.SPEC,"human_journey_core-world-wrap.toml");
  org.humanjourney.core.wrap.safety.ExistingDestination.register(context.getModBusGroup());org.humanjourney.core.wrap.preview.PreviewBackend.register(context.getModBusGroup());
  net.minecraftforge.event.server.ServerAboutToStartEvent.BUS.addListener(e->{org.humanjourney.core.wrap.safety.EarthProtection.start(e.getServer());org.humanjourney.core.wrap.preview.PreviewServer.start(e.getServer());org.humanjourney.core.wrap.completion.CompletionServer.start(e.getServer());org.humanjourney.core.wrap.traversal.TraversalServer.start(e.getServer());});
  net.minecraftforge.event.AddReloadListenerEvent.BUS.addListener(e->e.addListener(new org.humanjourney.core.wrap.traversal.TraversalServer.Reload()));
  net.minecraftforge.event.AddReloadListenerEvent.BUS.addListener(e->e.addListener(new org.humanjourney.core.wrap.completion.CompletionServer.Reload()));
  net.minecraftforge.event.AddReloadListenerEvent.BUS.addListener(e->e.addListener(new org.humanjourney.core.wrap.activation.WrapActivation.Reload()));
  net.minecraftforge.event.AddReloadListenerEvent.BUS.addListener(e->e.addListener(new org.humanjourney.core.wrap.preview.PreviewServer.Reload()));
  TickEvent.ServerTickEvent.Post.BUS.addListener(e->{org.humanjourney.core.wrap.safety.SafetyRuntime.tick(e.getServer());org.humanjourney.core.wrap.activation.WrapActivation.tick();org.humanjourney.core.wrap.preview.PreviewServer.tick(e.getServer());org.humanjourney.core.wrap.completion.CompletionServer.tick(e.getServer());org.humanjourney.core.wrap.traversal.TraversalServer.tick(e.getServer());});
  net.minecraftforge.event.server.ServerStoppingEvent.BUS.addListener(e->{org.humanjourney.core.wrap.traversal.TraversalServer.close();org.humanjourney.core.wrap.completion.CompletionServer.close();org.humanjourney.core.wrap.preview.PreviewServer.close();org.humanjourney.core.wrap.safety.SafetyRuntime.closeAll();});
  ServerStoppedEvent.BUS.addListener(e->{org.humanjourney.core.wrap.traversal.TraversalServer.close();org.humanjourney.core.wrap.preview.PreviewServer.close();org.humanjourney.core.wrap.safety.SafetyRuntime.closeAll();org.humanjourney.core.wrap.safety.EarthProtection.clear();WrapRuntime.clear();org.humanjourney.core.wrap.activation.WrapActivation.clear();});
  RegisterCommandsEvent.BUS.addListener(e->e.getDispatcher().register(Commands.literal("hj").then(Commands.literal("wrap").requires(s->s.hasPermission(2)).then(Commands.literal("status").executes(c->{c.getSource().sendSuccess(()->Component.literal(org.humanjourney.core.wrap.safety.SafetyRuntime.status()),false);return 1;})).then(Commands.literal("diagnostics").executes(c->{c.getSource().sendSuccess(()->Component.literal(org.humanjourney.core.wrap.safety.ExtentDiagnostics.details()+" | "+org.humanjourney.core.wrap.safety.SafetyRuntime.diagnostics()+" | "+org.humanjourney.core.wrap.preview.PreviewServer.diagnostics()+" | "+org.humanjourney.core.wrap.traversal.TraversalServer.status()),false);return 1;})))));
  RegisterCommandsEvent.BUS.addListener(e->e.getDispatcher().register(Commands.literal("hj").then(Commands.literal("wrap").requires(src->src.hasPermission(2)).then(Commands.literal("traversal").then(Commands.literal("status").executes(cmd->{cmd.getSource().sendSuccess(()->Component.literal(org.humanjourney.core.wrap.traversal.TraversalServer.status()),false);return 1;}))))));
  RegisterCommandsEvent.BUS.addListener(e->registerFocusedStatus(e.getDispatcher()));
  RegisterCommandsEvent.BUS.addListener(e->e.getDispatcher().register(Commands.literal("hj").then(Commands.literal("wrap").requires(s->s.hasPermission(2)).then(Commands.literal("completion").then(Commands.literal("prepare").then(Commands.argument("chunk_x",com.mojang.brigadier.arguments.IntegerArgumentType.integer(-768,767)).then(Commands.argument("chunk_z",com.mojang.brigadier.arguments.IntegerArgumentType.integer(-384,383)).executes(c->{
   var source=c.getSource();var pos=new net.minecraft.world.level.ChunkPos(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"chunk_x"),com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"chunk_z"));
   org.humanjourney.core.wrap.completion.CompletionServer.request(source.getLevel(),pos).thenAccept(error->source.getServer().execute(()->{if(error.isEmpty())source.sendSuccess(()->Component.literal("Experimental native completion finished "+pos+"; world data modified."),false);else source.sendFailure(Component.literal(error));}));
   source.sendSuccess(()->Component.literal("Requested existing-only experimental preparation "+pos),false);return 1;
  }))))))));
  if(Boolean.getBoolean("humanjourney.waterSmoke"))WrapSmoke.register(context.getModBusGroup());
  if(Boolean.getBoolean("humanjourney.safetyServer"))try{Class.forName(Boolean.getBoolean("humanjourney.seamCompletionSmoke")?"org.humanjourney.core.wrap.safety.SafetyServerValidationSeamCompletion":Boolean.getBoolean("humanjourney.completionServerSmoke")?"org.humanjourney.core.wrap.safety.SafetyServerValidationCompletion":Boolean.getBoolean("humanjourney.previewServerSmoke")?"org.humanjourney.core.wrap.safety.SafetyServerValidationPreview":Boolean.getBoolean("humanjourney.wrapActivation")?"org.humanjourney.core.wrap.safety.SafetyServerValidationActivation":Boolean.getBoolean("humanjourney.wrapTransfer")?"org.humanjourney.core.wrap.safety.SafetyServerValidationTransfers":"org.humanjourney.core.wrap.safety.SafetyServerValidation").getMethod("register").invoke(null);}catch(ReflectiveOperationException e){throw new IllegalStateException("Isolated safety harness missing (intentionally excluded from runtime JAR)",e);}
 }
 /** Separate registration permits focused Brigadier checks without starting Forge. */
 public static void registerFocusedStatus(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> dispatcher){
  dispatcher.register(Commands.literal("hj").then(Commands.literal("wrap").requires(s->s.hasPermission(2))
   .then(Commands.literal("completion").then(Commands.literal("status").executes(c->{c.getSource().sendSuccess(()->Component.literal(org.humanjourney.core.wrap.completion.CompletionServer.status().describe()),false);return 1;})
    .then(Commands.argument("chunk_x",com.mojang.brigadier.arguments.IntegerArgumentType.integer(-768,767)).then(Commands.argument("chunk_z",com.mojang.brigadier.arguments.IntegerArgumentType.integer(-384,383)).executes(c->{
     var target=new net.minecraft.world.level.ChunkPos(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"chunk_x"),com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c,"chunk_z"));
     c.getSource().sendSuccess(()->Component.literal(org.humanjourney.core.wrap.completion.CompletionServer.attemptStatus(target)),false);return 1;
    })))))
   .then(Commands.literal("preview").then(Commands.literal("status").executes(c->{var p=c.getSource().getPlayer();c.getSource().sendSuccess(()->Component.literal(org.humanjourney.core.wrap.preview.PreviewServer.conciseStatus(p==null?null:p.getUUID())),false);return 1;})))));
 }
 private WrapBootstrap(){}
}
