package com.lying.pvz.api.content.skill;

import com.lying.pvz.api.content.IPVZType;

/**
 * 召唤卡冷却定义。
 *
 * <p>内置实现由 {@code CoolDownTypeBuilder} 用函数（{@code IntUnaryOperator}）描述，
 * 便于在等级跨度较大时避免写成长数组；未配置时默认恒为 50 tick。
 * 显示文本由 {@link IPVZType#getText()} 提供，不是技能描述文本。
 */
public interface ICoolDown extends IPVZType {

    /**
     * 指定技能等级下的冷却 tick 数。
     *
     * <p>实际调用方 {@code AbstractCardItem#computeCoolDown(...)} 传入的是卡片上
     * {@code FAST_CD} 技能的等级（未学习为 0），之后还会应用兴奋药水的递减修正。
     * {@code AbstractPAZEntity} 展示图鉴数值时固定取 {@code getCD(0)}。
     *
     * @param level FAST_CD 技能等级，从 0 开始
     */
    int getCD(int level);
}