package org.humanjourney.core.wrap.completion;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;
class RecordProofCacheTest{
 final RecordProofCache.Value value=new RecordProofCache.Value(true,7,28,"");
 @Test void unchangedRecordReusesAccountingWithoutNbt(){var c=new RecordProofCache(2,100);c.put(1,"file-a",0,c.epoch(),value);assertSame(value,c.get(1,"file-a",1));assertEquals(1,c.hits());}
 @Test void sourceRevisionChangeRejectsCachedEvidence(){var c=new RecordProofCache(2,100);c.put(1,"before",0,c.epoch(),value);assertNull(c.get(1,"after",1));}
 @Test void pendingNativeWriteInvalidatesBeforeDiskChanges(){var c=new RecordProofCache(2,100);c.put(1,"same-mtime",0,c.epoch(),value);c.invalidate(1);assertNull(c.get(1,"same-mtime",1));}
 @Test void writeDuringValidationCannotPopulateStaleEvidence(){var c=new RecordProofCache(2,100);long epoch=c.epoch();c.invalidate(1);c.put(1,"same",0,epoch,value);assertNull(c.get(1,"same",1));}
 @Test void evidenceExpiresAndRemainsBounded(){var c=new RecordProofCache(2,100);c.put(1,"a",0,c.epoch(),value);c.put(2,"a",0,c.epoch(),value);c.put(3,"a",0,c.epoch(),value);assertEquals(2,c.size());assertNull(c.get(1,"a",1));assertNull(c.get(3,"a",101));}
 @Test void failuresNeverBecomePositiveProofs(){var c=new RecordProofCache(2,100);c.put(1,"a",0,c.epoch(),new RecordProofCache.Value(false,0,0,"DISK_MISSING"));assertNull(c.get(1,"a",1));}
 @Test void validationStartingInsideWriteSubmissionIsFencedAtReturn(){var c=new RecordProofCache(2,100);c.invalidate(1);long afterHead=c.epoch();c.invalidate(1);c.put(1,"same-disk-mtime",0,afterHead,value);assertNull(c.get(1,"same-disk-mtime",1));}
 @Test void worldSwitchClearsEvidenceAndInFlightToken(){var c=new RecordProofCache(2,100);long epoch=c.epoch();c.put(1,"a",0,epoch,value);c.clear();c.put(1,"a",0,epoch,value);assertEquals(0,c.size());}
}
