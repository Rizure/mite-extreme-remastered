package net.xiaoyu233.mitemod.miteite.util;

/**
 * 世界级的敌对生物生成进度。
 *
 * 原版进度只由世界天数决定；这里的额外进度由玩家制作关键道具推进。
 */
public interface IHostileMobSpawningProgress {
   int MILESTONE_FLINT_HATCHET = 0;
   int MILESTONE_COPPER_PICKAXE = 1;
   int MILESTONE_IRON_ANVIL = 2;

   float getHostileMobSpawningCraftProgress();

   /**
    * 记录一个一次性里程碑。
    *
    * @return 本次是否首次完成该里程碑
    */
   boolean grantHostileMobSpawningCraftBonus(int milestone, float amount);
}
