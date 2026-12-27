package net.xiaoyu233.mitemod.miteite.trans.util;

import net.minecraft.*;
import net.xiaoyu233.mitemod.miteite.item.ArmorModifierTypes;
import net.xiaoyu233.mitemod.miteite.item.GemModifierTypes;
import net.xiaoyu233.mitemod.miteite.item.ItemGuiltyCore;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(PlayerAbilities.class)
public class PlayerAbilitiesTrans {
   @Shadow
   public EntityPlayer player;

   @Inject(method = "getWalkSpeed()F", at = @At(value = "RETURN"), cancellable = true)
   private void modifierBoost(CallbackInfoReturnable<Float> callbackInfoReturnable) {
      int hour_of_day = this.player.worldObj.getHourOfDay();
      float modifier_factor = 1.0F;
      if (this.player.worldObj.isOverworld()) {
         if (hour_of_day < 18 && hour_of_day > 6) {
            ItemStack boots = this.player.getBoots();
            if (boots != null) {
               modifier_factor += ArmorModifierTypes.SUN_AFFINITY.getModifierValue(boots.getTagCompound());
            }
         }
      }
      ItemStack helmet = this.player.getHelmet();
      float boost = 0F;
      if (helmet != null){
         boost = ArmorModifierTypes.NIGHT_AFFINITY.getModifierValue(helmet.getTagCompound());
      }
      if (boost > 0F) {
         int lightValue = this.player.worldObj.getBlockLightValue(player.getBlockPosX(),player.getBlockPosY(),player.getBlockPosZ());
         lightValue = 15 - lightValue;
         modifier_factor += (float) lightValue / 15.0F * ArmorModifierTypes.NIGHT_AFFINITY.getModifierValue(helmet.getTagCompound());
      }
      ItemStack boots = this.player.getBoots();
      if (boots != null){
         boost = ArmorModifierTypes.FLYING_GUARDIAN.getModifierValue(boots.getTagCompound());
      }
      if (this.player.resetAttackMapTimer <= 0 && boost > 0F) {
         modifier_factor += ArmorModifierTypes.FLYING_GUARDIAN.getModifierValue(boots.getTagCompound());
      }
      modifier_factor += this.player.getGemSumNumeric(GemModifierTypes.polish) * (1.0F - this.player.getHealthFraction());
      modifier_factor *= ItemGuiltyCore.modifyMovementSpeed(this.player, 1.0F);
      callbackInfoReturnable.setReturnValue(modifier_factor * callbackInfoReturnable.getReturnValue());
   }

   @Inject(method = "getFlySpeed()F", at = @At(value = "RETURN"), cancellable = true)
   private void modifierBoostFly(CallbackInfoReturnable<Float> callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(ItemGuiltyCore.modifyMovementSpeed(this.player, callbackInfoReturnable.getReturnValue()));
   }
}
