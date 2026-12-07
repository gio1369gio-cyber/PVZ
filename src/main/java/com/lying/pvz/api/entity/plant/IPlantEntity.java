package com.lying.pvz.api.entity.plant;

import com.lying.pvz.api.content.skill.SkillLevels;
import com.lying.pvz.api.entity.IPAZEntity;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * 植物实体契约。
 *
 * <p>在 {@link IPAZEntity} 的通用能力之上，补充植物特有的两件事：
 * <b>外层（南瓜壳）状态标记</b>与<b>卡片数据（技能 + 附魔）注入</b>。
 *
 * <p>唯一实现为 {@code com.lying.pvz.common.level.entity.plant.PlantEntity}；
 * 植物其余行为（枯萎、睡眠、超级模式、放置外层、升级等）由
 * {@code com.lying.pvz.api.entity.ability} 下的能力接口表达。
 */
public interface IPlantEntity extends IPAZEntity {

    /**
     * 设置或清除 {@code PAZState.PUMPKIN} 状态位，标记本植物是否被外层植物（南瓜壳）包裹。
     *
     * <p>本方法<b>只改状态位</b>，不创建 / 移除 {@code IPlantInfo}：真正的放置走
     * {@code PlantEntity#placeOuter(com.lying.pvz.api.content.paz.IPlantType, int)}，
     * 移除外层走 {@code PlantEntity#removeOuter()}。南瓜 / 钢南瓜的
     * {@code IPlantInfo#placeOn(IPlantEntity, int)} 覆写会在绑定外层信息后调用本方法置位。
     *
     * @param placed {@code true} 表示存在外层植物，{@code false} 表示已移除
     */
    void setPumpkin(boolean placed);

    /**
     * 把卡片上的技能与附魔注入植物实体。
     *
     * <p>实现会替换技能等级并立即刷新受技能影响的属性（见 {@link IPAZEntity#applySkillLevels}）；
     * {@code enchantments} 为 {@code null} 时按 {@code ItemEnchantments.EMPTY} 处理。
     *
     * <p>调用方不只有种植流程：卡片种植（{@code CardPlacementService} / {@code AbstractCardItem}）、
     * 卡片数据复制（{@code PlantUtil#copyPlantData}）、以及弹药命中生成植物（{@code BulletImpacts}）
     * 都会调用。其中：
     * <ul>
     *   <li>{@code skills} 由 {@code ICardType#getSkillsForPlant} 导出（已排除 {@code SkillScope.CARD} 面）</li>
     *   <li>{@code enchantments} 由 {@code ICardType#getEnchantmentsForPlant} 导出（已排除卡片专属 tag）</li>
     * </ul>
     */
    void applyCardData(SkillLevels skills, ItemEnchantments enchantments);
}