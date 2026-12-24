package org.humanjourney.core.wrap.completion;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;import com.google.gson.*;import java.util.*;import net.minecraft.world.level.ChunkPos;
class CompletionPolicyTest{
 static JsonObject policy(){return JsonParser.parseString("{\"schema_version\":1,\"enabled\":true,\"development_test_world\":true,\"world_data_modifying_acknowledged\":true,\"policy\":\"no_decoration_existing_only\"}").getAsJsonObject();}
 @Test void explicitOptIn(){assertTrue(CompletionPolicy.parse(policy()).enabled());assertFalse(CompletionPolicy.off().enabled());}
 @Test void activationRequiresPreviewManifestAndProtection(){var p=CompletionPolicy.parse(policy());assertTrue(CompletionPolicy.eligible(p,true,true,true));assertFalse(CompletionPolicy.eligible(p,false,true,true));assertFalse(CompletionPolicy.eligible(p,true,false,true));assertFalse(CompletionPolicy.eligible(p,true,true,false));}
 @Test void absenceAndDisabledRemainOff(){var p=policy();p.addProperty("enabled",false);assertFalse(CompletionPolicy.eligible(CompletionPolicy.parse(p),true,true,true));}
 @Test void rejectUnacknowledgedWorldMutation(){var p=policy();p.addProperty("world_data_modifying_acknowledged",false);assertThrows(IllegalArgumentException.class,()->CompletionPolicy.parse(p));}
 @Test void rejectProductionFlag(){var p=policy();p.addProperty("development_test_world",false);assertThrows(IllegalArgumentException.class,()->CompletionPolicy.parse(p));}
 @Test void rejectOtherPolicy(){var p=policy();p.addProperty("policy","ordinary");assertThrows(IllegalArgumentException.class,()->CompletionPolicy.parse(p));}
 @Test void rejectUnknownOrMissingFields(){var p=policy();p.addProperty("unknown",1);assertThrows(IllegalArgumentException.class,()->CompletionPolicy.parse(p));p.remove("unknown");p.remove("policy");assertThrows(IllegalArgumentException.class,()->CompletionPolicy.parse(p));}
 @Test void rejectSchema(){var p=policy();p.addProperty("schema_version",2);assertThrows(IllegalArgumentException.class,()->CompletionPolicy.parse(p));}
 @Test void rejectCoercedBoolean(){var p=policy();p.addProperty("enabled","true");assertThrows(IllegalArgumentException.class,()->CompletionPolicy.parse(p));}
 @Test void faultIsClosed(){assertFalse(CompletionPolicy.eligible(new CompletionPolicy(true,"invalid"),true,true,true));}
 @Test void reportedEarthEstimateFitsNewBudget(){assertTrue(CompletionPolicy.withinMemoryBudget(36L*1048576,268727332L));}
 @Test void exactEstimateLimitAllowed(){assertTrue(CompletionPolicy.withinMemoryBudget(0,352L*1048576));}
 @Test void estimateOverLimitStillRejected(){assertFalse(CompletionPolicy.withinMemoryBudget(0,352L*1048576+1));}
 @Test void inputCapStillRejected(){assertFalse(CompletionPolicy.withinMemoryBudget(48L*1048576+1,1));}
 @Test void negativeAccountingRejected(){assertFalse(CompletionPolicy.withinMemoryBudget(-1,1));assertFalse(CompletionPolicy.withinMemoryBudget(1,-1));}
 @Test void measuredEarthFootprintPassesBothCaps(){assertEquals("",CompletionPolicy.budgetFailure(33952774L,291819544L));}
 @Test void oldInputFailureWasNotEstimateFailure(){assertTrue(33558870L>32L*1048576);assertTrue(288474456L<CompletionPolicy.MAX_ESTIMATE);assertEquals("",CompletionPolicy.budgetFailure(33558870L,288474456L));}
 @Test void distinctInputFailure(){assertEquals("COMPLETION_INPUT_BUDGET",CompletionPolicy.budgetFailure(CompletionPolicy.MAX_INPUT+1,287381208L));}
 @Test void distinctEstimateFailure(){assertEquals("COMPLETION_MEMORY_ESTIMATE_BUDGET",CompletionPolicy.budgetFailure(1,CompletionPolicy.MAX_ESTIMATE+1));}
 @Test void invalidAccountingIsDistinct(){assertEquals("COMPLETION_INVALID_MEMORY_ACCOUNTING",CompletionPolicy.budgetFailure(-1,1));}
 @Test void queueAndMemoryBounds(){assertEquals(8,CompletionPolicy.MAX_QUEUE);assertEquals(529,CompletionPolicy.MAX_RECORDS);assertEquals(48L*1048576,CompletionPolicy.MAX_INPUT);assertEquals(352L*1048576,CompletionPolicy.MAX_ESTIMATE);}
 @Test void measuredSeamTargetsFit(){assertEquals("",CompletionPolicy.budgetFailure(34497338L,293997800L));assertEquals("",CompletionPolicy.budgetFailure(34515561L,294070692L));}
 @Test void measuredPreviouslyBlockedRouteFitsNewBoundedCaps(){assertEquals("",CompletionPolicy.budgetFailure(48882696L,351957024L));}
 @Test void runtimeHeadroomAllowsMeasuredRouteWithResources(){assertEquals("",CompletionPolicy.runtimeFailure(351957024L,2L*1024*1048576,1024L*1048576));}
 @Test void insufficientHeapFailsBeforeNativeWork(){assertTrue(CompletionPolicy.runtimeFailure(351957024L,1024L*1048576,100L*1048576).startsWith("COMPLETION_HEAP_LIMIT"));}
 @Test void heapHeadroomIsIndependentOfProofCap(){assertTrue(CompletionPolicy.runtimeFailure(351957024L,2L*1024*1048576,1800L*1048576).startsWith("COMPLETION_HEAP_HEADROOM"));}
 @Test void headroomBoundaryIsInclusive(){long estimate=351957024L,max=2L*1024*1048576,required=estimate*2+128L*1048576;assertEquals("",CompletionPolicy.runtimeFailure(estimate,max,max-required));assertFalse(CompletionPolicy.runtimeFailure(estimate,max,max-required+1).isEmpty());}
 @Test void invalidRuntimeAccountingRejects(){assertFalse(CompletionPolicy.runtimeFailure(-1,1,1).isEmpty());assertFalse(CompletionPolicy.runtimeFailure(1,2,3).isEmpty());}
}

