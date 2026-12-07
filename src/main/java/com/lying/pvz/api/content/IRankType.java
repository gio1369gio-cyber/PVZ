package com.lying.pvz.api.content;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.Optional;

/**
 * 卡片等级（稀有度）。
 *
 * <p>等级决定抽奖权重、拆解收益、交易定价与附魔点数。内置等级由
 * {@code RankTypeBuilder} 构建（{@code RankTypes}），其中 {@code templateCard} 必填，
 * {@code cardTag} / {@code material} 可选。
 */
public interface IRankType extends IPVZType {

	/**
	 * 抽奖权重，值越大越容易抽中。
	 *
	 * <p>{@code EnjoyCardInjector} 把每个可产出体验卡的植物按
	 * {@code getWeight()} 加入 {@code WeightList}，抽取时按权重累加命中区间；
	 * 当前配置中灰/白为 10，绿/蓝为 9，紫为 8，金为 7，红为 6，黑为 5，MEGA 为 1。
	 */
	int getWeight();

	/**
	 * 拆解收益基准，同时也作为体验卡商店的售价基准（{@code EnjoyCardInjector}）。
	 */
	int getValue();

	/**
	 * 交易定价基准，例如信封交易注入器读取它作为商品价格。
	 *
	 * <p>默认复用 {@link #getValue()}；若某等级需要将"拆解价值"与"售价"分离，
	 * 覆写本方法即可。
	 */
	default int getTradePrice() {
		return getValue();
	}

	/**
	 * 卡片自身的附魔能力值（{@code AbstractCardItem#getCardEnchantmentValue}）。
	 * 返回 0 表示不可附魔（当前 MEGA 等级为 0）。
	 */
	int getEnchantPoint();

	/**
	 * 该等级对应的模板卡物品，构建器中必填。
	 */
	Item getTemplateCard();

	/**
	 * 该等级卡片的物品标签；构建器未设置时返回 {@link Optional#empty()}。
	 */
	Optional<TagKey<Item>> getCardTag();

	/**
	 * 该等级卡片拆解产出的材料标签；构建器未设置时返回 {@link Optional#empty()}。
	 */
	Optional<TagKey<Item>> getMaterial();
}