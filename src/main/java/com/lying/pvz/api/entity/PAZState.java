package com.lying.pvz.api.entity;

/**
 * 植物与僵尸共用的运行时状态位（int 位掩码）。
 *
 * <p>每个状态的 bit 由 {@code ordinal()} 决定（{@code 1 << ordinal}），当前共 12 个值，
 * 占用 bit 0..11。{@link #isSet(int)} / {@link #apply(int, boolean)} 只操作传入的整数，
 * 由 {@code IPAZEntity#setState(PAZState, boolean)} 负责写回实体同步数据。
 *
 * <p>本枚举只放<b>运行时状态</b>，不放类型属性（如“是不是蘑菇”）。
 * 类型属性属于 {@code IPlantType} / {@code IZombieType} 的 trait。
 *
 * <p><b>持久化警告</b>：整个掩码以 NBT 键 {@code paz_states} 持久化，
 * 同时经同步数据发往客户端。<b>新状态只能追加在末尾</b>，
 * 不能在中间插入或重排，否则已存档的位语义会错位。
 */
public enum PAZState {

    /**
     * 魅惑：阵营翻转。植物被魅惑归僵尸阵营，僵尸被魅惑归植物阵营。
     * 植物与僵尸都会读取本状态位。
     */
    CHARMED,

    /**
     * 睡眠：蘑菇白天睡觉，咖啡豆唤醒。由 {@code PlantEntity} 按 {@code shouldSleepNow()} 置位 / 清除。
     */
    SLEEPING,

    /**
     * 金属覆层 / 梯子。植物置位后不可被弹药命中或作为攻击目标（{@code hasMetal()}），
     * 磁铁菇可吸走覆层；僵尸默认不置位。
     */
    METAL,

    /**
     * 迷你化。僵尸被缩小后的状态，影响模型与行为；由 {@code ICanBeMini} 流程置位。
     */
    MINI,

    /** 掉手（僵尸）。 */
    LOST_HAND,

    /** 掉头（僵尸）。 */
    LOST_HEAD,

    /** 南瓜壳等外层植物已包裹（植物）。 */
    PUMPKIN,

    /** 超级模式进行中（植物）；倒计时结束后由 {@code PlantEntity} 清除。 */
    SUPER,

    /** 从地里升起中（僵尸）；升起期间不可被弹药命中。 */
    RISING,

    /**
     * 加速状态。<b>预留</b>：当前无任何读写方。
     */
    BOOSTED,

    /**
     * 地雷就绪。<b>预留</b>：当前无任何读写方。
     */
    MINE_READY,

    /**
     * 地雷升起中。<b>预留</b>：当前无任何读写方。
     */
    MINE_RISING;

    private final int bit;

    PAZState() {
        this.bit = 1 << ordinal();
    }

    /** 状态对应的 bit 值（{@code 1 << ordinal()}）。 */
    public int bit() {
        return this.bit;
    }

    /** 读取 {@code state} 掩码中是否置位本状态。 */
    public boolean isSet(int state) {
        return (state & this.bit) != 0;
    }

    /**
     * 在 {@code state} 掩码上设置或清除本状态，返回新值。
     * 本方法不修改传入值，调用方负责写回。
     */
    public int apply(int state, boolean on) {
        return on ? (state | this.bit) : (state & ~this.bit);
    }
}
