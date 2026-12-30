package net.xiaoyu233.mitemod.miteite.trans.world;

import net.minecraft.*;
import net.xiaoyu233.mitemod.miteite.util.IHostileMobSpawningProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldInfoShared.class)
public class WorldInfoSharedTrans implements IHostileMobSpawningProgress {
   private static final String NBT_CRAFT_PROGRESS = "miteite_hostile_mob_spawning_craft_progress";
   private static final String NBT_CRAFT_MILESTONES = "miteite_hostile_mob_spawning_craft_milestones";

   private float hostileMobSpawningCraftProgress;
   private int hostileMobSpawningCraftMilestones;

   @Inject(method = "<init>(Lnet/minecraft/NBTTagCompound;)V", at = @At("RETURN"))
   private void readHostileMobSpawningProgress(NBTTagCompound tagCompound, CallbackInfo ci) {
      if (tagCompound.hasKey(NBT_CRAFT_PROGRESS)) {
         this.hostileMobSpawningCraftProgress = MathHelper.clamp_float(tagCompound.getFloat(NBT_CRAFT_PROGRESS), 0.0F, 1.0F);
      }
      if (tagCompound.hasKey(NBT_CRAFT_MILESTONES)) {
         this.hostileMobSpawningCraftMilestones = tagCompound.getInteger(NBT_CRAFT_MILESTONES);
      }
   }

   @Inject(method = "updateTagCompound(Lnet/minecraft/NBTTagCompound;Lnet/minecraft/NBTTagCompound;)V", at = @At("RETURN"))
   private void writeHostileMobSpawningProgress(NBTTagCompound tagCompound, NBTTagCompound playerTag, CallbackInfo ci) {
      tagCompound.setFloat(NBT_CRAFT_PROGRESS, this.hostileMobSpawningCraftProgress);
      tagCompound.setInteger(NBT_CRAFT_MILESTONES, this.hostileMobSpawningCraftMilestones);
   }

   @Override
   public float getHostileMobSpawningCraftProgress() {
      return this.hostileMobSpawningCraftProgress;
   }

   @Override
   public boolean grantHostileMobSpawningCraftBonus(int milestone, float amount) {
      if (milestone < 0 || milestone >= Integer.SIZE) {
         return false;
      }

      int bit = 1 << milestone;
      if ((this.hostileMobSpawningCraftMilestones & bit) != 0) {
         return false;
      }

      this.hostileMobSpawningCraftMilestones |= bit;
      this.hostileMobSpawningCraftProgress = MathHelper.clamp_float(this.hostileMobSpawningCraftProgress + amount, 0.0F, 1.0F);
      return true;
   }
}
