package com.lying.pvz.api.content.paz;

/**
 * 植物特征标记。替代旧版零散布尔（如 {@code isShroomPlant()} / {@code isWaterPlant()}）。
 *
 * <p>与 {@link PlantCategory} / {@link PlantCombatStyle} 正交：特征描述"是什么"，
 * 分类描述"干什么"。一朵蘑菇可以是 {@link PlantCategory#RANGED} 也可以是
 * {@link PlantCategory#SPECIAL}。
 *
 * <p><b>当前被读取的特征</b>：
 * {@link #SHROOM} 影响白天睡眠与放置规则推导；{@link #WATER} 走水面/水盆放置流程并免疫溺水；
 * {@link #OUTER} 阻止直接作为普通卡放置，并用于外层信息工厂；
 * {@link #GOLD_PLACEABLE} 参与放置规则推导；{@link #IMMUNE_TO_WILT} 由
 * {@code PlantEntity#isImmuneToWeak()} 读取。{@link #CAN_RIDE} 与
 * {@link #NO_PLANT_COLLISION} 目前只声明、无读取方，属于预留标记。
 *
 * <p>本枚举的 {@code ordinal()} <b>不</b>被持久化——它只是编译期元数据。
 */
public enum PlantTrait {

    /**
     * 蘑菇：白天睡觉（{@code PlantEntity#shouldSleepNow()}），可用咖啡豆唤醒；
     * 未显式指定 placement 时推导为 {@code Placements.SHROOM}。
     */
    SHROOM,

    /**
     * 水生植物：{@code CardPlacementService} 走水面 / 水盆放置流程，
     * 在水中不会溺水；未显式指定 placement 时推导为 {@code Placements.NONE}。
     */
    WATER,

    /**
     * 外层植物：南瓜壳、梯子、睡莲等附着在外层的植物。
     * 不能作为普通卡直接放置，信息由 {@code IPlantType#getOuterPlantInfo()} 提供；
     * 未显式指定 placement 时推导为 {@code Placements.NONE}。
     */
    OUTER,

    /**
     * 仅可放置于金块 / 金地砖（黄金叶）；参与 placement 推导。
     */
    GOLD_PLACEABLE,

    /**
     * 预留标记：可被坐骑 / 咖啡豆类植物附着。当前代码没有读取该 trait。
     */
    CAN_RIDE,

    /**
     * 免疫枯萎（如怪猫）；由 {@code PlantEntity#isImmuneToWeak()} 读取。
     */
    IMMUNE_TO_WILT,

    /**
     * 预留标记：不参与植物间推挤。当前代码没有读取该 trait。
     */
    NO_PLANT_COLLISION
}