package com.lying.pvz.api.entity.ability;

/**
 * 阵营信息。由 {@code IPAZEntity} 继承，NPC / 生物也用它覆盖
 * {@code EntityGroupHander} 按实体类别推导的默认分组。
 */
public interface IHasGroup {

    /**
     * 当前阵营。植物 / 僵尸在被魅惑时会翻转到对立阵营，
     * 弹药发射时也把它作为 {@code ownerGroup} 快照用于友军判定。
     */
    GroupType getEntityGroupType();
}