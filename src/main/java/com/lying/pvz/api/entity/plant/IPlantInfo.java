package com.lying.pvz.api.entity.plant;

import com.lying.pvz.api.content.paz.IPlantType;
import net.minecraft.nbt.CompoundTag;

/**
 * 植物信息（内层 / 外层）的数据契约。
 *
 * <p>每颗植物持有独立的内层信息与（可选）外层信息。
 * {@link IPlantType#getOuterPlantInfo()} 每次返回新实例，本接口即该新实例的类型。
 *
 * <p>本接口是纯数据载体，不是实体、不参与 tick。默认实现为 {@code PlantInfo}，
 * 外层植物（南瓜 / 钢南瓜）再以子类覆写 {@link #placeOn} / {@link #onSuper} / {@link #onHeal}
 * 维护外层防御生命。
 *
 * <p>NBT 序列化：植物实体通过 {@code CompoundTag.CODEC} 包装后调用
 * {@link #read(CompoundTag)} / {@link #write(CompoundTag)}；外层实例在读档时由
 * {@link IPlantType#getOuterPlantInfo()} 重新创建（见 {@code PlantInfo#read} 静态方法）。
 */
public interface IPlantInfo {

    /**
     * 从 NBT 读取本信息。
     *
     * <p>注意：植物类型（{@code plant_type}）不由本方法解析，而是由
     * {@code PlantInfo#read(IPlantInfo, CompoundTag, String)} 静态方法先行查表、
     * 创建新实例并 {@link #setType} 后才调用本方法；这里只读其余字段。
     */
    void read(CompoundTag nbt);

    /**
     * 把本信息写入 NBT。默认实现写 {@code plant_type} / {@code sun_cost} /
     * {@code super_state}；{@code type} 为 {@code null} 时跳过类型键。
     */
    void write(CompoundTag nbt);

    /**
     * 放置到指定植物实体上：记录阳光花费并触发宿主侧初始化（如放置音效）。
     *
     * <p>外层植物（南瓜 / 钢南瓜）覆写以设置外层防御生命、置 {@code PAZState.PUMPKIN}
     * 状态位。由 {@code PlantEntity#placeOuter} 放置外层时调用，升级合并外层时也会
     * 重新绑定到新宿主。
     *
     * @param plant   宿主植物
     * @param sunCost 召唤此植物花费的阳光
     */
    void placeOn(IPlantEntity plant, int sunCost);

    /**
     * 外层植物进入超级模式时回调。
     *
     * <p>由 {@code PlantEntity#makeSuper()} 在宿主带外层且外层尚未超级化时调用
     * （外层优先语义）。实现类应在此把外层防御生命由 NORMAL 提升到 SUPER，
     * 并 {@link #markSuper()} 标记；宿主内层不因此进入超级模式。
     *
     * @param plant 宿主植物
     */
    void onSuper(IPlantEntity plant);

    /**
     * 该植物信息是否已进入超级模式。
     *
     * <p>用于外层植物（南瓜壳）：外层先强化一次后，下一次 {@code PlantEntity#makeSuper()}
     * 会转而强化内层植物。实现类在 {@link #onSuper} 中调用 {@link #markSuper()}
     * 标记状态。
     */
    default boolean isSuper() {
        return false;
    }

    /**
     * 标记该植物信息已进入超级模式。
     */
    default void markSuper() {
    }

    /**
     * 外层植物被治疗时回调（由 {@code PlantEntity#onHealBy} 在类型带
     * {@link com.lying.pvz.api.content.paz.PlantTrait#OUTER} 时调用）。
     *
     * <p>默认空实现；南瓜 / 钢南瓜覆写为按 {@code 当前外层生命 * (1 + percent)} 提升，
     * 并按当前阶段（NORMAL / SUPER）的上限 clamp。
     *
     * @param plant   宿主植物
     * @param percent 恢复比例（乘数；如 {@code 0.5} 表示当前生命提升 50%）
     */
    void onHeal(IPlantEntity plant, float percent);

    /**
     * 本信息对应的植物类型；{@code read} 之后应非 {@code null}。
     */
    IPlantType getType();

    /**
     * 设置植物类型，由 {@code PlantEntity#placeOuter} / 静态 {@code PlantInfo#read} 在绑定时调用。
     */
    void setType(IPlantType type);

    /**
     * 召唤此植物花费的阳光。
     */
    int getSunCost();

    /**
     * 设置花费的阳光，由 {@link #placeOn} 与 {@code PlantEntity#onSpawnedByPlayer} 写入。
     */
    void setSunCost(int cost);
}