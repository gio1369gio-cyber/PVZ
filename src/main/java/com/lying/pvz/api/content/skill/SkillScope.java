package com.lying.pvz.api.content.skill;

/**
 * 技能作用面。决定技能等级从卡片传导到实体的路径。
 *
 * <p>{@code ICardType#getSkillsForPlant(stack)} 按该枚举过滤卡片技能：
 * 只有非 {@link #CARD} 的技能会随召唤进入实体；
 * {@code AbstractPAZProjectile#shootFrom(...)} 再从实体技能中挑出
 * {@link #PROJECTILE} 项交给弹药。枚举本身不参与持久化。
 */
public enum SkillScope {

    /**
     * 只作用于卡片：如 {@code FAST_CD} / {@code LESS_SUN}，在
     * {@code getSkillsForPlant(...)} 中被过滤掉，不进入实体。
     */
    CARD,

    /**
     * 召唤时传导给植物 / 僵尸实体，由实体自身消费。
     */
    PLANT,

    /**
     * 召唤时同样传导并暂存在实体上，发射弹药时再传给弹药实体
     * （{@code AbstractPAZProjectile.projectileSkills}）。
     */
    PROJECTILE
}