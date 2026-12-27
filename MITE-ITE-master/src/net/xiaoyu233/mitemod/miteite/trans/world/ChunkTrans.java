package net.xiaoyu233.mitemod.miteite.trans.world;

import net.minecraft.Chunk;
import net.minecraft.ChunkSection;
import net.minecraft.NibbleArray;
import net.xiaoyu233.mitemod.miteite.util.Configs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;

import java.util.Random;

@Mixin(Chunk.class)
public class ChunkTrans {
   @Shadow
   private final boolean is_empty;
   @Shadow
   public ChunkSection[] storageArrays;

   public ChunkTrans(boolean isEmpty) {
      is_empty = isEmpty;
   }

   @Redirect(method = "<init>(Lnet/minecraft/World;[BII)V", at = @At(value = "INVOKE", target = "Ljava/util/Random;nextInt(I)I"),
           slice = @Slice(
                   from = @At(value = "FIELD", target = "Lnet/minecraft/ChunkProviderUnderworld;bedrock_strata_4_bump_noise:[D"),
                   to = @At(value = "FIELD", target = "Lnet/minecraft/Block;mantleOrCore:Lnet/minecraft/BlockMantleOrCore;", ordinal = 1)))
   private int redirectRandomBedrockNum(Random caller, int bound) {
      //In fact this is the height of the mantle blocks
      return Configs.wenscConfig.underworldMantleBlockOffset.ConfigValue;
   }

   @Overwrite
   public final int getBlockIDOptimized(int xz_index, int y) {
      int section_y = y >> 4;
      if (section_y < 0 || section_y >= this.storageArrays.length) {
         return 0;
      }

      ChunkSection section = this.storageArrays[section_y];
      if (section == null) {
         return 0;
      }

      int index = ((y & 15) << 8) | xz_index;
      int block_id = section.blockLSBArray[index] & 255;

      NibbleArray msb = section.blockMSBArray;
      if (msb != null) {
         int data = msb.data[index >> 1];
         block_id |= ((index & 1) == 0 ? data & 15 : (data >> 4) & 15) << 8;
      }

      return block_id;
   }

   @Overwrite
   public final int getBlockID(int x, int y, int z) {
      if (this.is_empty) {
         return 0;
      }

      int section_y = y >> 4;
      if (section_y < 0 || section_y >= this.storageArrays.length) {
         return 0;
      }

      ChunkSection section = this.storageArrays[section_y];
      if (section == null) {
         return 0;
      }

      int index = ((y & 15) << 8) | ((z & 15) << 4) | (x & 15);
      int block_id = section.blockLSBArray[index] & 255;

      NibbleArray msb = section.blockMSBArray;
      if (msb != null) {
         int data = msb.data[index >> 1];
         block_id |= ((index & 1) == 0 ? data & 15 : (data >> 4) & 15) << 8;
      }

      return block_id;
   }
}
