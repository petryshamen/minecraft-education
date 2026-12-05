package org.humanjourney.core.wrap;
import net.minecraftforge.common.ForgeConfigSpec;

public final class WrapConfig {
 public static final ForgeConfigSpec SPEC;
 public static final ForgeConfigSpec.BooleanValue ENABLED,LOG_CROSSINGS,PROTECTION;
 public static final ForgeConfigSpec.IntValue ARRIVAL_INSET;
 static{
  var b=new ForgeConfigSpec.Builder();b.push("world_wrap");
  ENABLED=b.comment("Legacy activation field: ignored in production since 0.19.0. Use the validated datapack manifest and local Earth trust.",
   "Requires active verified Earth protection; loads only existing complete destination data. Desired Earth interval [-12288,12288).")
   .define("enabled",false);
  LOG_CROSSINGS=b.comment("Log successful crossings. Deferred/failing groups are rate-limited independently.").define("log_crossings",true);
  ARRIVAL_INSET=b.comment("Legacy inset field for isolated fixtures. Production arrival_inset_blocks comes from the datapack manifest.").defineInRange("arrival_inset_blocks",0,0,64);
  b.pop();b.push("earth_protection");
  PROTECTION=b.comment("Legacy activation field: ignored in production since 0.19.0. Protection is coupled to verified manifest activation and latched for the session.").define("enabled",false);
  b.pop();SPEC=b.build();
 }
 private WrapConfig(){}
}
