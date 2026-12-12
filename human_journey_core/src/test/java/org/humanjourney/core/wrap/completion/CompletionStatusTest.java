package org.humanjourney.core.wrap.completion;
import java.util.*;import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;
import net.minecraft.commands.CommandSourceStack;import com.mojang.brigadier.CommandDispatcher;import net.minecraft.network.chat.Component;import org.humanjourney.core.wrap.WrapBootstrap;import org.humanjourney.core.wrap.preview.PreviewServer;
class CompletionStatusTest{
 @BeforeAll static void nativeBootstrap(){try(var loader=mockStatic(net.minecraftforge.fml.ModLoader.class)){loader.when(net.minecraftforge.fml.ModLoader::get).thenReturn(mock(net.minecraftforge.fml.ModLoader.class));net.minecraft.SharedConstants.tryDetectVersion();net.minecraft.server.Bootstrap.bootStrap();}}
 @AfterEach void reset(){CompletionServer.close();}
 @Test void retainedCompletionFieldsAreReadable(){var s=new CompletionServer.Status(true,true,"none",0,1,2,"[-740, 0]","COMPLETION_MEMORY_ESTIMATE_BUDGET",268727332L,Map.of("minecraft:features",1),3).describe();for(var part:List.of("enabled=true","hooks_ready=true","last_target=[-740, 0]","COMPLETION_MEMORY_ESTIMATE_BUDGET","268727332","301989888","minecraft:features=1","observed_block_changes=3"))assertTrue(s.contains(part),part);}
 @Test void completedAttemptRetainsMemoryAndFailureAfterRelease()throws Exception{
  var type=Class.forName("org.humanjourney.core.wrap.completion.CompletionServer$Job");
  var constructor=type.getDeclaredConstructors()[0];constructor.setAccessible(true);var job=constructor.newInstance(mock(net.minecraft.server.level.ServerLevel.class),new net.minecraft.world.level.ChunkPos(-740,0));
  var estimate=type.getDeclaredField("estimate");estimate.setAccessible(true);estimate.setLong(job,268727332L);
  var finish=CompletionServer.class.getDeclaredMethod("finish",type,String.class);finish.setAccessible(true);finish.invoke(null,job,"TEST_REJECTION");
  var status=CompletionServer.status();assertEquals("[-740, 0]",status.lastTarget());assertEquals(268727332L,status.estimatedBytes());assertEquals("TEST_REJECTION",status.lastFailure());assertEquals(1,status.rejected());assertFalse(CompletionServer.busy());
 }
 @Test void previewCountsAndNativeRejectionAreReported()throws Exception{
  var id=UUID.randomUUID();var player=mock(net.minecraft.server.level.ServerPlayer.class);
  var type=Class.forName("org.humanjourney.core.wrap.preview.PreviewServer$Session");var constructor=type.getDeclaredConstructors()[0];constructor.setAccessible(true);var session=constructor.newInstance(player);
  var cells=type.getDeclaredField("cells");cells.setAccessible(true);cells.set(session,Set.of(new org.humanjourney.core.wrap.preview.PreviewPolicy.Cell(-768,0,768),new org.humanjourney.core.wrap.preview.PreviewPolicy.Cell(-767,0,769),new org.humanjourney.core.wrap.preview.PreviewPolicy.Cell(-766,0,770)));
  var pool=new org.humanjourney.core.wrap.preview.PreviewPool(new org.humanjourney.core.wrap.preview.PreviewPool.Backend(){
   public java.util.concurrent.CompletableFuture<String> prove(org.humanjourney.core.wrap.preview.PreviewPool.Key k){return k.x()==-766?new java.util.concurrent.CompletableFuture<>():java.util.concurrent.CompletableFuture.completedFuture(k.x()==-767?"INCOMPLETE":"");}
   public void acquire(org.humanjourney.core.wrap.preview.PreviewPool.Key k){}public boolean ready(org.humanjourney.core.wrap.preview.PreviewPool.Key k){return true;}public byte[] snapshot(org.humanjourney.core.wrap.preview.PreviewPool.Key k){return new byte[]{1};}public void release(org.humanjourney.core.wrap.preview.PreviewPool.Key k){}
  });
  pool.reconcile(List.of(Set.of(new org.humanjourney.core.wrap.preview.PreviewPool.Key(-768,0),new org.humanjourney.core.wrap.preview.PreviewPool.Key(-767,0),new org.humanjourney.core.wrap.preview.PreviewPool.Key(-766,0))),0);pool.tick(0);
  var report=type.getDeclaredField("report");report.setAccessible(true);report.set(session,new org.humanjourney.core.wrap.preview.PreviewNetwork.Report(UUID.randomUUID(),0,true,0,1,1,0,17,""));
  var sessions=PreviewServer.class.getDeclaredField("sessions");sessions.setAccessible(true);var map=(Map<UUID,Object>)sessions.get(null);map.put(id,session);var field=PreviewServer.class.getDeclaredField("pool");field.setAccessible(true);field.set(null,pool);
  try{var text=PreviewServer.conciseStatus(id);assertTrue(text.contains("ready=1 rejected=1 preparing=1"));assertTrue(text.contains("cache=1 meshes=17"));assertTrue(text.contains("last_failure=INCOMPLETE"));}
  finally{PreviewServer.close();}
 }
 private static Object job(int x,int z,long input,long estimate)throws Exception{
  var type=Class.forName("org.humanjourney.core.wrap.completion.CompletionServer$Job");var constructor=type.getDeclaredConstructors()[0];constructor.setAccessible(true);
  var j=constructor.newInstance(mock(net.minecraft.server.level.ServerLevel.class),new net.minecraft.world.level.ChunkPos(x,z));
  for(var pair:Map.of("input",input,"estimate",estimate).entrySet()){var field=type.getDeclaredField(pair.getKey());field.setAccessible(true);field.setLong(j,pair.getValue());}return j;
 }
 private static void finish(Object j,String reason)throws Exception{var method=CompletionServer.class.getDeclaredMethod("finish",j.getClass(),String.class);method.setAccessible(true);method.invoke(null,j,reason);}
 @Test void automaticAttemptCannotOverwriteManualTargetHistory()throws Exception{
  finish(job(-740,0,33952774L,291819544L),"MANUAL_FAILURE");finish(job(756,27,100,200),"AUTOMATIC_FAILURE");
  var manual=CompletionServer.attemptStatus(new net.minecraft.world.level.ChunkPos(-740,0));
  assertTrue(manual.contains("target=[-740, 0]"));assertTrue(manual.contains("33952774"));assertTrue(manual.contains("291819544"));assertTrue(manual.contains("MANUAL_FAILURE"));assertFalse(manual.contains("AUTOMATIC_FAILURE"));
 }
 @Test void activeMeasurementsCannotInheritPreviousFailure()throws Exception{
  finish(job(-740,0,33952774L,291819544L),"OLD_FAILURE");var next=job(756,27,123,456);
  var field=CompletionServer.class.getDeclaredField("active");field.setAccessible(true);field.set(null,next);
  var status=CompletionServer.status();assertEquals("[756, 27]",status.lastTarget());assertEquals(456,status.estimatedBytes());assertEquals("",status.lastFailure());assertFalse(status.describe().contains("OLD_FAILURE"));
 }
 @Test void perAttemptLimitsAndCountersAreRetained()throws Exception{
  finish(job(-740,0,33952774L,291819544L),"");var a=CompletionServer.status().attempt();
  assertEquals(36L*1048576,a.inputLimit());assertEquals(288L*1048576,a.estimateLimit());assertTrue(a.id()>0);
 }
 @Test void historyIsBounded()throws Exception{
  for(int i=0;i<40;i++)finish(job(-740,i,1,2),"TEST");
  assertTrue(CompletionServer.attemptStatus(new net.minecraft.world.level.ChunkPos(-740,0)).startsWith("NO_RECORDED_ATTEMPT"));assertTrue(CompletionServer.attemptStatus(new net.minecraft.world.level.ChunkPos(-740,39)).contains("target=[-740, 39]"));
 }
 @Test void targetStatusCommandIsReadOnly()throws Exception{
  var d=new CommandDispatcher<CommandSourceStack>();WrapBootstrap.registerFocusedStatus(d);var source=mock(CommandSourceStack.class);when(source.hasPermission(2)).thenReturn(true);
  assertEquals(1,d.execute("hj wrap completion status -740 0",source));verify(source).sendSuccess(any(),eq(false));verify(source,never()).getLevel();verify(source,never()).getServer();
 }
 @Test void idleStatusIsSafe(){var s=CompletionServer.status();assertEquals("none",s.activeTarget());assertEquals("none",s.lastTarget());assertEquals(0,s.estimatedBytes());assertTrue(s.describe().contains("failure=none"));}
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
