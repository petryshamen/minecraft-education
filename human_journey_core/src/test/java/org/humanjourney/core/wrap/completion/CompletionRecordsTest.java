package org.humanjourney.core.wrap.completion;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;
class CompletionRecordsTest{
 @Test void singleValue(){assertDoesNotThrow(()->CompletionRecords.packed(1,new long[0],4096,4));}
 @Test void legacySingleBlockValue(){assertDoesNotThrow(()->CompletionRecords.packed(1,new long[256],4096,4));}
 @Test void legacySingleBiomeValue(){assertDoesNotThrow(()->CompletionRecords.packed(1,new long[1],64,1));}
 @Test void modernSingleBiomeValue(){assertDoesNotThrow(()->CompletionRecords.packed(1,new long[0],64,1));}
 @Test void truncatedSingletonRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(1,new long[255],4096,4));}
 @Test void oversizedSingletonRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(1,new long[257],4096,4));}
 @Test void nonzeroSingletonRejected(){var a=new long[256];a[255]=1;assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(1,a,4096,4));}
 @Test void nonzeroSingletonPaddingRejected(){var a=new long[]{Long.MIN_VALUE};assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(1,a,64,1));}
 @Test void truncatedMultivalueRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(17,new long[341],4096,4));}
 @Test void emptyPaletteRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(0,new long[0],4096,4));}
 @Test void overlargePaletteRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(4097,new long[0],4096,4));}
 @Test void missingStorageRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(2,new long[0],4096,4));}
 @Test void exactBlockStorage(){assertDoesNotThrow(()->CompletionRecords.packed(2,new long[256],4096,4));}
 @Test void incorrectLengthRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(2,new long[257],4096,4));}
 @Test void invalidIndexRejected(){var a=new long[256];a[17]=3;assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(2,a,4096,4));}
 @Test void biomeStorage(){assertDoesNotThrow(()->CompletionRecords.packed(2,new long[1],64,1));}
 @Test void biomeIndexRejected(){assertThrows(IllegalArgumentException.class,()->CompletionRecords.packed(3,new long[]{-1L,-1L},64,1));}
 @Test void nonCrossingPackedLongs(){assertDoesNotThrow(()->CompletionRecords.packed(17,new long[342],4096,4));}
}
