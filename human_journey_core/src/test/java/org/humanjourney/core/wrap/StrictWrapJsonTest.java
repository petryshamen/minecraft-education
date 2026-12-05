package org.humanjourney.core.wrap;
import org.junit.jupiter.api.*;import static org.junit.jupiter.api.Assertions.*;
import org.humanjourney.core.wrap.activation.StrictJson;
class StrictWrapJsonTest {
 @Test void duplicateFieldsRejected(){assertThrows(IllegalArgumentException.class,()->StrictJson.parse("{\"mode\":\"OFF\",\"mode\":\"PHYSICAL\"}"));}
 @Test void trailingDocumentRejected(){assertThrows(Exception.class,()->StrictJson.parse("{} {}"));}
 @Test void nestedObjectParsed()throws Exception{assertEquals(1,StrictJson.parse("{\"v\":[true,1,null]}").getAsJsonObject().getAsJsonArray("v").get(1).getAsInt());}
 @Test void boundedArrayAndNesting(){assertThrows(IllegalArgumentException.class,()->StrictJson.parse("["+"0,".repeat(128)+"0]"));assertThrows(IllegalArgumentException.class,()->StrictJson.parse("[".repeat(18)+"0"+"]".repeat(18)));}
}
