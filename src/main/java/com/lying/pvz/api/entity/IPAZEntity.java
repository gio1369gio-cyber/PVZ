package com.lying.pvz.api.entity;

import com.lying.pvz.api.content.paz.IPAZType;
import com.lying.pvz.api.content.skill.SkillLevels;
import com.lying.pvz.api.entity.ability.ICanBeAttracted;
import com.lying.pvz.api.entity.ability.ICanBeCharmed;
import com.lying.pvz.api.entity.ability.IHasGroup;
import com.lying.pvz.api.entity.ability.IHasMetal;
import com.lying.pvz.api.entity.ability.IHasOwner;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.Entity;

import java.util.List;

/**
 * 植物与僵尸的共同实体契约。
 *
 * <p>由 {@code AbstractPAZEntity} 统一实现：技能等级与 {@link PAZState} 位掩码走同步数据，
 * 内外层防御生命分别持久化；类型元数据通过 {@link #getPAZType()} 读取。
 * 阵营、拥有者、魅惑状态 / 回调、吸引、金属覆层由父接口声明；本接口补上
 * “是否允许魅惑”的查询。
 *
 * <p>本接口只定义跨植物 / 僵尸的公共能力；植物专属扩展见
 * {@code com.lying.pvz.api.entity.plant.IPlantEntity}，
 * 僵尸专属扩展见 {@code com.lying.pvz.api.entity.zombie.IZombieEntity}。
 */
public interface IPAZEntity
        extends IHasOwner, IHasGroup, ICanBeCharmed, ICanBeAttracted, IHasMetal {

    /**
     * 对应类型元数据。植物返回 {@code IPlantType}，僵尸返回 {@code IZombieType}。
     */
    IPAZType getPAZType();

    /* ---- 状态 ---- */

    /** 读取状态位是否置位；实现层通过 {@link PAZState#isSet(int)} 判断。 */
    boolean hasState(PAZState state);

    /** 设置 / 清除状态位并写回同步数据；实现层用 {@link PAZState#apply(int, boolean)} 生成新掩码。 */
    void setState(PAZState state, boolean value);

    /* ---- 能力查询 ---- */

    /**
     * 是否可被施加“寒冷”效果。基础实现由类型配置决定，部分僵尸（如冲刺中的橄榄球）覆写关闭。
     * {@code BulletImpacts} 与实体自身在施加 COLD_EFFECT 前检查本方法。
     */
    boolean canBeCold();

    /**
     * 是否可被施加“冰冻”效果。除类型配置外，基础实现在实体处于液体 / 岩浆中时返回 {@code false}。
     */
    boolean canBeFrozen();

    /**
     * 是否可被施加“黄油”效果。基础实现由类型配置决定，部分僵尸（如气球、撑杆跳）覆写关闭。
     */
    boolean canBeButtered();

    /**
     * 是否允许迷你化。基础实现默认 {@code true}；{@code PVZZombieEntity} 在迷你化前检查本方法。
     */
    boolean canBeMini();

    /**
     * 是否可被隐形。基础实现返回类型配置值，但当前全项目无读取方，属预留能力。
     */
    boolean canBeInvisible();

    /**
     * 是否可被蹦极僵尸偷取。{@code BungeeZombieEntity} 选目标时检查本方法。
     */
    boolean canBeStealByBungee();

    /**
     * 是否允许被魅惑（能力查询）。
     *
     * <p>与 {@link ICanBeCharmed#isCharmed()} 不同：后者查询 {@link PAZState#CHARMED}
     * 是否已置位，本方法决定是否允许触发魅惑。
     */
    boolean canBeCharmed();

    /* ---- 内外层防御生命 ---- */

    /**
     * 外层防御生命（属性 {@code OUTER_DEFENCE_HP}）。受伤时先扣外层，归零触发外层破碎回调；
     * 本值随实体持久化。
     */
    double getOuterDefenceLife();

    /** 设置外层防御生命（写回属性基础值）。 */
    void setOuterDefenceLife(double life);

    /**
     * 内层防御生命（属性 {@code INNER_DEFENCE_HP}）。与普通生命相加得到当前总生命，
     * 外层耗尽后才轮到它承伤；本值随实体持久化。
     */
    double getInnerDefenceLife();

    /** 设置内层防御生命（写回属性基础值）。 */
    void setInnerDefenceLife(double life);

    /* ---- 技能数据 ---- */

    /**
     * 当前实体携带的技能等级，存于同步数据；读档与技能变化都会更新它。
     */
    SkillLevels getSkillLevels();

    /**
     * 替换技能等级并调用 {@code initAttributes()} 立即刷新受技能影响的属性
     * （生命上限、伤害、速度等由具体实现决定）。直接写同步数据不会刷新属性。
     */
    void applySkillLevels(SkillLevels skills);

    /* ---- 弹药可命中性 ---- */

    /**
     * 本实体能否被 {@code source} 弹药命中。
     *
     * <p>弹药侧两步判定：先比 {@link IHasGroup#getEntityGroupType()} 是否同阵营，
     * 再调本方法。默认返回 {@code true}，即任何非友方弹药都可命中。
     *
     * <p>子类覆写：植物仅在带金属覆层 / 梯子时返回 {@code false}
     * （{@code PlantEntity#canBeHitBy}），僵尸在升起动画中返回 {@code false}
     * （{@code PVZZombieEntity#canBeHitBy}）。南瓜壳等外层生命走外层防御管线，
     * 不通过本方法屏蔽。
     */
    default boolean canBeHitBy(Entity source) {
        return true;
    }

    /* ---- 图鉴 ---- */

    /**
     * 向给定列表追加图鉴条目；实现方应先调 {@code super} 再追加自己的条目。
     * 调用方 {@code AlmanacScreen} 每帧重建列表，因此这里可以包含运行时动态数据（如击杀数）。
     */
    void addAlmanacEntries(List<Pair<IAlmanacEntry, Number>> list);
}
