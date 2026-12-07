package com.lying.pvz.api.content;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.Optional;

/**
 * 精华类型（如阳光精华、寒冰精华）。
 *
 * <p>每种精华关联一个精华物品与一个精华矿方块：矿石的战利品表产出精华物品，
 * 精华物品又作为精华祭坛合成材料。除此之外，可声明一组"可被辐射的方块"：
 * {@code OriginBlock} 在附近随机 tick 时把它们转化为本类型的精华矿。
 *
 * <p>内置类型由 {@code EssenceTypeBuilder} 构建，{@code essenceItem} /
 * {@code essenceOre} 必填，两个辐射源可选且可以同时存在。
 */
public interface IEssenceType extends IPVZType {

	/**
	 * 精华物品：矿石掉落物，也是精华祭坛的配方材料。
	 */
	Item getEssenceItem();

	/**
	 * 精华矿方块，也是辐射转化的目标方块。
	 */
	Block getEssenceOre();

	/**
	 * 单一方块形式的辐射源；未配置时为空。
	 */
	Optional<Block> getRadiationBlock();

	/**
	 * 标签形式的辐射源（一次覆盖多个方块）；未配置时为空。
	 */
	Optional<TagKey<Block>> getRadiationBlockTag();
}