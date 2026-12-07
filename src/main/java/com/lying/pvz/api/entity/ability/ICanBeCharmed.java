package com.lying.pvz.api.entity.ability;

import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

/**
 * 可被魅惑（阵营反转）。由 {@code IPAZEntity} 继承。
 *
 * <p>被魅惑后 {@code getEntityGroupType()} 翻转：植物归入 {@link GroupType#ZOMBIES}，
 * 僵尸归入 {@link GroupType#PLANTS}。状态和渲染颜色同步，升级 / 跨版本转换时
 * 会由 {@code PlantUtil} / {@code ZombieUtil} 复制魅惑状态。
 * 是否允许被魅惑由 {@code IPAZEntity#canBeCharmed()} 单独判定，
 * 本接口只负责施加与查询。
 */
public interface ICanBeCharmed {

    /** 当前是否已被魅惑。 */
    boolean isCharmed();

    /**
     * 施加魅惑（实际是切换状态）。{@code AbstractPAZEntity} 会先检查
     * {@code canBeCharmed()}；具体植物 / 僵尸子类再翻转自己的阵营。
     *
     * @param entity 施加魅惑的来源；{@code null} 表示手动反转（如模仿者卡）
     */
    void onCharmedBy(@Nullable LivingEntity entity);
}