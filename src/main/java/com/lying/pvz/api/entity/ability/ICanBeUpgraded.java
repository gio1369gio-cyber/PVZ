package com.lying.pvz.api.entity.ability;

import com.lying.pvz.api.content.paz.IPlantType;
import com.lying.pvz.api.entity.plant.IPlantEntity;

/**
 * 可被升级的植物。内层升级 = 旧植物被新植物替换，旧植物的技能、附魔、外层传递到新植物。
 *
 * <p>与"外层叠加"区分：外层走 {@link ICanPlaceOuter}，不换实体；
 * 内层升级走本接口，产生新实体并 {@code discard} 旧实体。
 *
 * <p>接口提供的默认 {@link #canBeUpgraded()} 只检查"自己是植物且类型有
 * {@link IPlantType#getUpgradeTo()}"；{@code PlantEntity} 直接委托该默认实现，
 * 特殊植物可覆写加额外条件。卡片侧是否走升级路径还取决于目标类型的
 * {@code getUpgradeFrom()} 是否包含宿主类型。
 */
public interface ICanBeUpgraded {

    /** 当前类型是否具备升级目标（不含卡片侧的前置匹配检查）。 */
    default boolean canBeUpgraded() {
        if (!(this instanceof IPlantEntity plant)) {
            return false;
        }
        return plant.getPAZType() instanceof IPlantType plantType
                && !plantType.getUpgradeTo().isEmpty();
    }

    /**
     * 执行升级：把 {@code newPlant} 作为新实体，本实体的数据合并到新实体后
     * {@code discard} 自身。
     *
     * <p>继承 {@code PlantEntity} 的子类覆写时应先调 {@code super.onUpgrade(newPlant)}，
     * 以完成技能 / 附魔 / 外层 / 生命等数据合并。
     */
    void onUpgrade(IPlantEntity newPlant);
}