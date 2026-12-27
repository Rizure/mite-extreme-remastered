package net.xiaoyu233.mitemod.miteite.trans.world;

import net.minecraft.*;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(World.class)
public abstract class WorldTrans {

   @Shadow
   public static int getDayOfWorld(long unadjusted_tick) {
      return 0;
   }

   @Shadow
   @Final
   public boolean isWithinBlockDomain(int x, int z) {
      return false;
   }

   @Shadow
   protected IChunkProvider chunkProvider;

   public int getDayOfOverworld() {
      return getDayOfWorld(this.worldInfo.getWorldTotalTime(0));
   }

   @Shadow
   public WorldData worldInfo;

   @ModifyConstant(method = "generateWeatherEvents(I)Ljava/util/List;", constant = @Constant(longValue = 6000L, ordinal = 3))
   private long earlierStormInBloodMoon(long time){
      return 5000L;
   }

   @ModifyConstant(method = "generateWeatherEvents(I)Ljava/util/List;", constant = @Constant(intValue = 13000))
   private int longerStormInBloodMoon(int duration){
      return 14000;
   }

   @Overwrite
   public final int getBlockId(int x, int y, int z) {
      Chunk chunk = null;
      try {
         if (!this.isWithinBlockDomain(x, z) || (y & 0xFFFFFF00) != 0) {
            return 0;
         }

         chunk = this.chunkProvider.provideChunk(x >> 4, z >> 4);
         if (chunk == null || chunk.isEmpty()) {
            return 0;
         }
         return chunk.getBlockID(x, y, z);
      } catch (Throwable var8) {
         CrashReport var6 = CrashReport.makeCrashReport(var8, "Exception getting block type in world");
         CrashReportSystemDetails var7 = var6.makeCategory("Requested block coordinates");
         var7.addCrashSection("Found chunk", chunk == null);
         var7.addCrashSection("Location", CrashReportSystemDetails.getLocationInfo(x, y, z));
         throw new ReportedException(var6);
      }
   }

}
