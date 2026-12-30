package net.xiaoyu233.mitemod.miteite.trans.world;

import net.minecraft.*;
import net.xiaoyu233.mitemod.miteite.util.IHostileMobSpawningProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(WorldData.class)
public abstract class WorldDataTrans implements IHostileMobSpawningProgress {
   @Shadow
   private WorldInfoShared shared;

   @Override
   public float getHostileMobSpawningCraftProgress() {
      return ((IHostileMobSpawningProgress) this.shared).getHostileMobSpawningCraftProgress();
   }

   @Override
   public boolean grantHostileMobSpawningCraftBonus(int milestone, float amount) {
      return ((IHostileMobSpawningProgress) this.shared).grantHostileMobSpawningCraftBonus(milestone, amount);
   }
}
