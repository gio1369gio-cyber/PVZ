package com.lying.pvz.api.raid;

import net.minecraft.util.RandomSource;

/**
 * 生成 / 奖励数量配置。
 *
 * <p><b>实现契约</b>：{@link #getMinAmount()} 与 {@link #getMaxAmount()} 描述数量范围，
 * 主要用于挑战信息界面显示；{@link #roll(RandomSource)} 才返回实际数量，
 * 两者不必由同一套逻辑推导。内置实现中 {@code count} 返回固定值，
 * {@code random} 在范围内掷数并把负数结果钳到 0。
 *
 * <p>{@link #roll(RandomSource)} 只应在服务端调用（使用世界随机源）。
 */
public interface IAmountDefinition {

    /** JSON 组件类型名（dispatch 的 {@code type} 字段）。 */
    String type();

    /** 数量下限，用于展示。 */
    int getMinAmount();

    /** 数量上限，用于展示。 */
    int getMaxAmount();

    /**
     * 服务端掷一次实际数量；客户端禁止调用。
     */
    int roll(RandomSource random);
}
