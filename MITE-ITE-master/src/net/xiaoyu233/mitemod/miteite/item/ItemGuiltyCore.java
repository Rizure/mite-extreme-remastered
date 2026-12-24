package net.xiaoyu233.mitemod.miteite.item;

import net.minecraft.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
   关于七罪饰品的详细内容：
   所有饰品在满耐久时进行对应的行动时会清空耐久，并触发一次特殊效果
   佩戴3种七罪饰品时所有饰品增加耐久时的数量翻倍
   佩戴5种七罪饰品时所有饰品特殊效果提供的增益数值翻倍、减益时长减半
   佩戴7种七罪饰品时所有饰品为自身增加耐久时会同步为饰品栏内的其他七罪饰品增加同样的耐久
   以下的内容格式为：增加耐久的方式；增加耐久点数；默认时最大减益效果；触发式效果
   嫉妒diane：挖掘方块；+4；-30%攻击伤害；下次挖掘*非金属块/非宝石块/非人工放置的矿石*的方块时，触发额外一轮掉落（佩戴5种罪饰品时再触发一轮）
   傲慢escanor：受伤；+5；+40%受到伤害；下次受伤立即回复25%最大血量（佩戴5种罪饰品时回复量更改为50%最大血量）
   贪婪ban：攻击怪物；+1；-30%挖掘速度；下次击杀怪物（必须是IMonster接口的）额外判定其一次掉落（佩戴5种罪饰品时再触发一轮）
   色欲gowther：玩家生命值变化（回血/受伤）；+5；受伤时获得6秒缓慢1（固定）；下次生命值变化时为周围8格的怪物附加10秒缓慢4（佩戴5种罪饰品时变为10秒缓慢8）
   懒惰king：0.5秒内没有移动输入；+1；-20%移动速度；玩家生命值不满时立即回复2点生命值，并对周围8格的所有怪物施加一次持续6秒的虚弱3效果。（佩戴5种罪饰品时回复4点、施加的效果改为6秒虚弱6）
   愤怒meliodas：攻击怪物；+1；+60%攻击伤害；下次攻击立即为玩家附加一次持续8秒的缓慢7效果（佩戴5种罪饰品时变为4秒缓慢7）
   暴食merlin：进食；进食与上次食物相同时-25并获得15秒饥饿，进食与上次食物不同时+25；下次进食时跳过耐久判定并为玩家提供60秒生命恢复3效果（佩戴5种罪饰品时变为60秒生命恢复6）
 */
public class ItemGuiltyCore extends Item implements IDamageableItem {
   public static final String DIANE = "diane";
   public static final String ESCANOR = "escanor";
   public static final String BAN = "ban";
   public static final String GOWTHER = "gowther";
   public static final String KING = "king";
   public static final String MELIODAS = "meliodas";
   public static final String MERLIN = "merlin";
   private static final String NBT_LAST_FOOD = "guilty_core_last_food";

   private Material reinforcement_material;
   public boolean upgraded;
   private final String guiltName;

   ItemGuiltyCore(int id, Material material, String guiltName, boolean upgraded) {
      super(id, material, "guilt_core");
      this.upgraded = upgraded;
      this.reinforcement_material = material;
      this.guiltName = guiltName;
      this.setCreativeTab(CreativeModeTab.tabTools);
      this.setMaxDamage(this.getMultipliedDurability());
   }

   public String getGuiltName() {
      return this.guiltName;
   }

   public boolean isUpgraded() {
      return this.upgraded;
   }

   public boolean isHarmedByAcid() {
      return false;
   }

   public boolean isHarmedByFire() {
      return false;
   }

   public boolean isHarmedByLava() {
      return false;
   }

   public final int getMultipliedDurability() {
      return upgraded ? 125 : 200;
   }

   @Override
   public int getNumComponentsForDurability() {
      return 25;
   }

   @Override
   public int getRepairCost() {
      return 25;
   }

   public Material getMaterialForDurability() {
      return this.reinforcement_material;
   }

   public Material getMaterialForRepairs() {
      return this.reinforcement_material;
   }

   public void addInformation(ItemStack item_stack, EntityPlayer player, List info, boolean extended_info, Slot slot) {
      if (extended_info) {
         info.add(" ");
         info.add(EnumChatFormat.BROWN + Translator.get("这是禁止事项，不是任务清单"));
         info.add(EnumChatFormat.BLUE + Translator.get("在满耐久时获得一次特殊正面效果"));
         info.add(EnumChatFormat.BLUE + Translator.get("佩戴时会获得一定的负面效果"));
         info.add(EnumChatFormat.BLUE + Translator.get("多个同类饰品叠加来获得更强的组合效果"));
      }
   }

   /**
    * 返回当前饰品栏中生效的七罪饰品。
    *
    * 每个罪名只取一件：基础恶环与升级罪环同时佩戴时，优先使用升级后的罪环；
    * 3/5/7 件套的件数按不同罪名计算。
    */
   public static List<ItemStack> getActiveGuiltyCores(EntityPlayer player) {
      List<ItemStack> active = new ArrayList<>();
      if (player == null || player.inventory == null || player.inventory.jewelryInventory == null) {
         return active;
      }

      Map<String, ItemStack> byName = new LinkedHashMap<>();
      for (ItemStack stack : player.inventory.jewelryInventory) {
         if (stack == null || !(stack.getItem() instanceof ItemGuiltyCore)) {
            continue;
         }

         ItemGuiltyCore core = (ItemGuiltyCore) stack.getItem();
         ItemStack current = byName.get(core.guiltName);
         if (current == null || (!((ItemGuiltyCore) current.getItem()).upgraded && core.upgraded)) {
            byName.put(core.guiltName, stack);
         }
      }
      active.addAll(byName.values());
      return active;
   }

   private static ItemStack getActiveCore(List<ItemStack> activeCores, String guiltName) {
      for (ItemStack stack : activeCores) {
         if (((ItemGuiltyCore) stack.getItem()).guiltName.equals(guiltName)) {
            return stack;
         }
      }
      return null;
   }

   private static int getRemainingDurability(ItemStack stack) {
      return stack.getMaxDamage() - stack.getItemDamage();
   }

   public static float getDurabilityPercent(ItemStack stack) {
      int maxDamage = stack.getMaxDamage();
      if (maxDamage <= 1) {
         return 1.0F;
      }
      return MathHelper.clamp_float((float) getRemainingDurability(stack) / (float) maxDamage, 0.0F, 1.0F);
   }

   private static boolean isFull(ItemStack stack) {
      return getRemainingDurability(stack) >= stack.getMaxDamage();
   }

   private static void setRemainingDurability(ItemStack stack, int remaining) {
      int maxDamage = stack.getMaxDamage();
      if (maxDamage <= 1) {
         return;
      }
      int clamped = Math.max(1, Math.min(remaining, maxDamage));
      stack.setItemDamage(maxDamage - clamped);
   }

   /**
    * 修改剩余耐久并返回实际变化量。不会触发满耐久特效。
    */
   private static int addDurability(ItemStack stack, int amount) {
      int maxDamage = stack.getMaxDamage();
      if (maxDamage <= 1) {
         return 0;
      }
      int current = getRemainingDurability(stack);
      int next = Math.max(1, Math.min(maxDamage, current + amount));
      int delta = next - current;
      if (delta != 0) {
         stack.setItemDamage(maxDamage - next);
      }
      return delta;
   }

   /**
    * 饰品通过自己的行动获得耐久。
    *
    * @return 源饰品实际增加的耐久
    */
   private static int applyActionGain(EntityPlayer player, List<ItemStack> activeCores, ItemStack source, int baseAmount) {
      if (source == null || baseAmount <= 0) {
         return 0;
      }

      int count = activeCores.size();
      int requested = count >= 3 ? baseAmount * 2 : baseAmount;
      int added = addDurability(source, requested);

      if (added > 0 && count >= 7) {
         for (ItemStack other : activeCores) {
            if (other != source) {
               addDurability(other, added);
            }
         }
      }

      return added;
   }

   // ---------------------------------------------------------------------
   // 基于耐久的被动效果
   // ---------------------------------------------------------------------

   public static float modifyOutgoingFinalDamage(Entity responsibleEntity, float damage) {
      if (!(responsibleEntity instanceof EntityPlayer)) {
         return damage;
      }

      for (ItemStack stack : getActiveGuiltyCores((EntityPlayer) responsibleEntity)) {
         ItemGuiltyCore core = (ItemGuiltyCore) stack.getItem();
         float percent = getDurabilityPercent(stack);
         if (DIANE.equals(core.guiltName)) {
            damage *= 1.0F - 0.30F * percent;
         } else if (MELIODAS.equals(core.guiltName)) {
            damage *= 1.0F + 0.60F * percent;
         }
      }

      return damage;
   }

   public static float modifyIncomingFinalDamage(Entity target, float damage) {
      if (!(target instanceof EntityPlayer)) {
         return damage;
      }

      for (ItemStack stack : getActiveGuiltyCores((EntityPlayer) target)) {
         ItemGuiltyCore core = (ItemGuiltyCore) stack.getItem();
         if (ESCANOR.equals(core.guiltName)) {
            damage *= 1.0F + 0.40F * getDurabilityPercent(stack);
         }
      }

      return damage;
   }

   public static float modifyMiningSpeed(EntityPlayer player, float speed) {
      if (player == null) {
         return speed;
      }

      for (ItemStack stack : getActiveGuiltyCores(player)) {
         ItemGuiltyCore core = (ItemGuiltyCore) stack.getItem();
         if (BAN.equals(core.guiltName)) {
            speed *= 1.0F - 0.30F * getDurabilityPercent(stack);
         }
      }

      return Math.max(0.0F, speed);
   }

   public static float modifyMovementSpeed(EntityPlayer player, float speed) {
      if (player == null) {
         return speed;
      }

      for (ItemStack stack : getActiveGuiltyCores(player)) {
         ItemGuiltyCore core = (ItemGuiltyCore) stack.getItem();
         if (KING.equals(core.guiltName)) {
            speed *= 1.0F - 0.20F * getDurabilityPercent(stack);
         }
      }

      return Math.max(0.0F, speed);
   }

   // ---------------------------------------------------------------------
   // 行动入口
   // ---------------------------------------------------------------------

   /**
    * 玩家受伤后的处理：gowther 被动、escanor 充能与满耐久回血。
    * 应在玩家确实损失生命值之后调用。
    */
   public static void onPlayerDamaged(EntityPlayer player) {
      if (player == null || !player.onServer()) {
         return;
      }

      List<ItemStack> activeCores = getActiveGuiltyCores(player);
      if (activeCores.isEmpty()) {
         return;
      }

      ItemStack gowther = getActiveCore(activeCores, GOWTHER);
      if (gowther != null) {
         player.addPotionEffect(new MobEffect(MobEffectList.moveSlowdown.id, 120, 0));
      }

      ItemStack escanor = getActiveCore(activeCores, ESCANOR);
      if (escanor != null) {
         if (isFull(escanor)) {
            applyEscanorFull(player, activeCores);
            setRemainingDurability(escanor, 1);
         } else {
            applyActionGain(player, activeCores, escanor, 5);
            if (isFull(escanor)) {
               applyEscanorFull(player, activeCores);
               setRemainingDurability(escanor, 1);
            }
         }
      }
   }

   /**
    * 玩家攻击怪物前调用。ban 在这里充能；如果在本次攻击中达到满耐久，
    * 同一次击杀就可以触发 ban 的额外掉落。
    */
   public static void onAttackStart(EntityPlayer player, Entity target) {
      if (player == null || !player.onServer() || !isMonster(target)) {
         return;
      }

      List<ItemStack> activeCores = getActiveGuiltyCores(player);
      ItemStack ban = getActiveCore(activeCores, BAN);
      if (ban != null && !isFull(ban)) {
         applyActionGain(player, activeCores, ban, 1);
      }
   }

   /**
    * 玩家攻击怪物后调用。meliodas 在这里充能并处理满耐久缓慢效果。
    */
   public static void onAttackEnd(EntityPlayer player, Entity target) {
      if (player == null || !player.onServer() || !isMonster(target)) {
         return;
      }

      List<ItemStack> activeCores = getActiveGuiltyCores(player);
      ItemStack meliodas = getActiveCore(activeCores, MELIODAS);
      if (meliodas == null) {
         return;
      }

      if (isFull(meliodas)) {
         applyMeliodasFull(player, activeCores);
         setRemainingDurability(meliodas, 1);
      } else {
         applyActionGain(player, activeCores, meliodas, 1);
         if (isFull(meliodas)) {
            applyMeliodasFull(player, activeCores);
            setRemainingDurability(meliodas, 1);
         }
      }
   }

   /**
    * 玩家 tick 入口。
    *
    * @param lastHealth 上一 tick 的生命值；首次 tick 传负数以跳过比较
    */
   public static void onPlayerTick(EntityPlayer player, float lastHealth) {
      if (player == null || !player.onServer()) {
         return;
      }

      List<ItemStack> activeCores = getActiveGuiltyCores(player);
      if (activeCores.isEmpty()) {
         return;
      }

      ItemStack gowther = getActiveCore(activeCores, GOWTHER);
      if (gowther != null && lastHealth >= 0.0F && player.getHealth() != lastHealth) {
         if (isFull(gowther)) {
            applyGowtherFull(player, activeCores);
            setRemainingDurability(gowther, 1);
         } else {
            applyActionGain(player, activeCores, gowther, 5);
            if (isFull(gowther)) {
               applyGowtherFull(player, activeCores);
               setRemainingDurability(gowther, 1);
            }
         }
      }

      ItemStack king = getActiveCore(activeCores, KING);
      if (king != null && player.moveForward == 0.0F && player.moveStrafing == 0.0F) {
         if (isFull(king) && !player.hasFullHealth()) {
            applyKingFull(player, activeCores);
            setRemainingDurability(king, 1);
         } else {
            applyActionGain(player, activeCores, king, 1);
            if (isFull(king) && !player.hasFullHealth()) {
               applyKingFull(player, activeCores);
               setRemainingDurability(king, 1);
            }
         }
      }
   }

   /**
    * 玩家完成进食时调用（在食物自身的 onEaten 之前）。只处理 ItemFood。
    */
   public static void onFoodEaten(EntityPlayer player, ItemStack foodStack) {
      if (player == null || !player.onServer() || foodStack == null) {
         return;
      }

      List<ItemStack> activeCores = getActiveGuiltyCores(player);
      ItemStack merlin = getActiveCore(activeCores, MERLIN);
      if (merlin == null) {
         return;
      }

      NBTTagCompound tagCompound = merlin.getTagCompound();
      if (tagCompound == null) {
         tagCompound = new NBTTagCompound();
         merlin.setTagCompound(tagCompound);
      }

      int previousFoodId = tagCompound.hasKey(NBT_LAST_FOOD) ? tagCompound.getInteger(NBT_LAST_FOOD) : -1;

      if (isFull(merlin)) {
         applyMerlinFull(player, activeCores);
         setRemainingDurability(merlin, 1);
         tagCompound.setInteger(NBT_LAST_FOOD, foodStack.itemID);
         return;
      }

      if (previousFoodId == foodStack.itemID) {
         player.addPotionEffect(new MobEffect(MobEffectList.hunger.id, 300, 0));
         addDurability(merlin, -25);
      } else {
         applyActionGain(player, activeCores, merlin, 25);
         // 这次进食达到满耐久时，按“下一次进食”触发满耐久效果。
      }

      tagCompound.setInteger(NBT_LAST_FOOD, foodStack.itemID);
   }

   /**
    * 玩家挖掘完一个方块后调用（正常掉落已经结算）。
    */
   public static void onBlockHarvested(EntityPlayer player, BlockBreakInfo info) {
      if (player == null || !player.onServer() || info == null) {
         return;
      }

      List<ItemStack> activeCores = getActiveGuiltyCores(player);
      ItemStack diane = getActiveCore(activeCores, DIANE);
      if (diane == null) {
         return;
      }

      if (isFull(diane)) {
         if (!BitHelper.isBitSet(info.getMetadata(), 1) &&
                 !info.block.blockMaterial.isMetal() &&
                 !info.block.blockMaterial.isCrystal() &&
                 !info.block.isPortable(null,null,0,0,0)
         ) {
            int repeats = activeCores.size() >= 5 ? 2 : 1;
            for (int i = 0; i < repeats; i++) {
               if (info.wasSilkHarvested()) {
                  info.block.dropBlockAsItself(info);
               } else {
                  info.block.dropBlockAsEntityItem(info);
               }
            }
            setRemainingDurability(diane, 1);
         }
      } else {
         applyActionGain(player, activeCores, diane, 4);
         // 本次挖掘达到满耐久时，留到下一次天然方块挖掘触发。
      }
   }

   /**
    * 怪物被玩家杀死时调用。返回需要额外结算的掉落次数；同时把 ban 重置为 1。
    */
   public static int consumeBanKillDrop(EntityPlayer player) {
      if (player == null || !player.onServer()) {
         return 0;
      }

      List<ItemStack> activeCores = getActiveGuiltyCores(player);
      ItemStack ban = getActiveCore(activeCores, BAN);
      if (ban == null || !isFull(ban)) {
         return 0;
      }

      int repeats = activeCores.size() >= 5 ? 2 : 1;
      setRemainingDurability(ban, 1);
      return repeats;
   }

   // ---------------------------------------------------------------------
   // 满耐久特效
   // ---------------------------------------------------------------------

   private static void applyEscanorFull(EntityPlayer player, List<ItemStack> activeCores) {
      int repeats = activeCores.size() >= 5 ? 2 : 1;
      float amount = player.getMaxHealth() * 0.25F;
      for (int i = 0; i < repeats; i++) {
         player.heal(amount);
      }
   }

   private static void applyGowtherFull(EntityPlayer player, List<ItemStack> activeCores) {
      int amplifier = activeCores.size() >= 5 ? 7 : 3;
      applyEffectToNearbyMonsters(player, MobEffectList.moveSlowdown.id, 200, amplifier);
   }

   private static void applyMeliodasFull(EntityPlayer player, List<ItemStack> activeCores) {
      int duration = activeCores.size() >= 5 ? 80 : 160;
      player.addPotionEffect(new MobEffect(MobEffectList.moveSlowdown.id, duration, 6));
   }

   private static void applyMerlinFull(EntityPlayer player, List<ItemStack> activeCores) {
      int amplifier = activeCores.size() >= 5 ? 5 : 2;
      player.addPotionEffect(new MobEffect(MobEffectList.regeneration.id, 400, amplifier));
   }

   private static void applyKingFull(EntityPlayer player, List<ItemStack> activeCores) {
      int repeats = activeCores.size() >= 5 ? 2 : 1;
      for (int i = 0; i < repeats; i++) {
         player.heal(2.0F);
      }
      int amplifier = activeCores.size() >= 5 ? 5 : 2;
      applyEffectToNearbyMonsters(player, MobEffectList.weakness.id, 120, amplifier);
   }

   private static void applyEffectToNearbyMonsters(EntityPlayer player, int effectId, int duration, int amplifier) {
      List entities = player.getNearbyEntities(8.0F, 8.0F);
      for (Object object : entities) {
         if (object instanceof EntityLiving) {
            EntityLiving living = (EntityLiving) object;
            if (living instanceof IMonster && living.isEntityAlive()) {
               living.addPotionEffect(new MobEffect(effectId, duration, amplifier));
            }
         }
      }
   }

   public static boolean isMonster(Entity target) {
      if (target == null) {
         return false;
      }
      if (target instanceof EntityComplexPart) {
         IComplex complex = ((EntityComplexPart) target).entityDragonObj;
         return complex instanceof IMonster;
      }
      return target instanceof IMonster;
   }
}
