package org.humanjourney.core.wrap.completion;
import java.util.*;import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import net.minecraft.commands.CommandSourceStack;import com.mojang.brigadier.CommandDispatcher;import net.minecraft.network.chat.Component;import org.humanjourney.core.wrap.WrapBootstrap;import org.humanjourney.core.wrap.preview.PreviewServer;
class CompletionStatusTest{
 @BeforeAll static void nativeBootstrap(){try(var loader=mockStatic(net.minecraftforge.fml.ModLoader.class)){loader.when(net.minecraftforge.fml.ModLoader::get).thenReturn(mock(net.minecraftforge.fml.ModLoader.class));net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}}
 @AfterEach void reset(){CompletionServer.close();}
 @Test void retainedCompletionFieldsAreReadable(){var s=new CompletionServer.Status(true,true,"none",0,1,2,"[-740, 0]","COMPLETION_MEMORY_ESTIMATE_BUDGET",268727332L,Map.of("minecraft:features",1),3).describe();for(var part:List.of("enabled=true","hooks_ready=true","last_target=[-740, 0]","COMPLETION_MEMORY_ESTIMATE_BUDGET","268727332","301989888","minecraft:features=1","observed_block_changes=3"))assertTrue(s.contains(part),part);}
 @Test void idleStatusIsSafe(){var s=CompletionServer.status();assertEquals("none",s.activeTarget());assertEquals("none",s.lastTarget());assertEquals(0,s.estimatedBytes());assertTrue(s.describe().contains("last_failure=none"));}
 @Test void stageSnapshotIsDetached(){var stages=new HashMap<String,Integer>();stages.put("minecraft:features",1);var s=new CompletionServer.Status(false,false,"none",0,0,0,"none","",0,stages,0);stages.clear();assertEquals(1,s.stages().size());assertThrows(UnsupportedOperationException.class,()->s.stages().clear());}
 @Test void previewWithoutClientReportSaysUnknown(){var s=PreviewServer.conciseStatus(UUID.randomUUID());assertTrue(s.contains("ready=0 rejected=0 preparing=0"));assertTrue(s.contains("cache=unknown meshes=unknown"));assertTrue(s.contains("scope=self"));}
 @Test void previewConsoleIsSupported(){assertTrue(PreviewServer.conciseStatus(null).contains("scope=all"));}
 @Test void commandPathsAndPermissionAreRegistered(){
  var d=new CommandDispatcher<CommandSourceStack>();WrapBootstrap.registerFocusedStatus(d);var wrap=d.getRoot().getChild("hj").getChild("wrap");
  assertNotNull(wrap.getChild("completion").getChild("status").getCommand());assertNotNull(wrap.getChild("preview").getChild("status").getCommand());
  var source=mock(CommandSourceStack.class);when(source.hasPermission(2)).thenReturn(false);assertFalse(wrap.canUse(source));when(source.hasPermission(2)).thenReturn(true);assertTrue(wrap.canUse(source));
 }
 @Test void statusCommandsExecuteReadOnly()throws Exception{
  var d=new CommandDispatcher<CommandSourceStack>();WrapBootstrap.registerFocusedStatus(d);
  var source=mock(CommandSourceStack.class);when(source.hasPermission(2)).thenReturn(true);
  assertEquals(1,d.execute("hj wrap completion status",source));assertEquals(1,d.execute("hj wrap preview status",source));
  verify(source,times(2)).sendSuccess(any(),eq(false));verify(source,never()).getLevel();verify(source,never()).getServer();assertFalse(CompletionServer.busy());
 }
 @Test void statusRegistrationMergesExistingPrepareAndDiagnostics(){
  var d=new CommandDispatcher<CommandSourceStack>();d.register(net.minecraft.commands.Commands.literal("hj").then(net.minecraft.commands.Commands.literal("wrap").then(net.minecraft.commands.Commands.literal("completion").then(net.minecraft.commands.Commands.literal("prepare").executes(c->7))).then(net.minecraft.commands.Commands.literal("diagnostics").executes(c->8))));
  WrapBootstrap.registerFocusedStatus(d);var source=mock(CommandSourceStack.class);when(source.hasPermission(2)).thenReturn(true);
  assertDoesNotThrow(()->{assertEquals(7,d.execute("hj wrap completion prepare",source));assertEquals(8,d.execute("hj wrap diagnostics",source));});
 }
}
