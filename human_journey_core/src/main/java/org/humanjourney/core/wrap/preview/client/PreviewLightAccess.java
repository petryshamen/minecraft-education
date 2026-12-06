package org.humanjourney.core.wrap.preview.client;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;import net.minecraft.world.level.chunk.LevelChunk;
public interface PreviewLightAccess{void hjPreview$light(int x,int z,ClientboundLightUpdatePacketData data,boolean dirty);void hjPreview$enable(LevelChunk chunk,int x,int z);}
