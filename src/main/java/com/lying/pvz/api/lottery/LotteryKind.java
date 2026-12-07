package com.lying.pvz.api.lottery;

/**
 * 奖池类型。决定数据包加载时是否自动把某类卡片填入奖池。
 *
 * <p><b>序列化</b>：数据包字段 {@code type} 用小写名称编解码
 * （{@code LotteryCore.CODEC}），<b>不持久化 {@code ordinal()}</b>。
 * 因此可以安全地重排 / 追加常量；但重命名或删除已有常量会让旧数据包加载失败。
 *
 * <p>实际行为（{@code LotteryImpl#from}）：
 * <ul>
 *   <li>{@link #ALL_PLANT_CARDS}：自动加入所有 {@code isEnjoy()} 的植物卡，权重 10；</li>
 *   <li>{@link #ALL_SUMMON_CARDS}：自动加入所有 {@code isEnjoy()} 的模仿者卡，权重 10；</li>
 *   <li>{@link #NORMAL}（默认值）与 {@link #ALL_ZOMBIE_CARDS}：不自动生成条目，
 *       条目只来自数据包的 {@code items} 数组。</li>
 * </ul>
 * 自动生成的条目放在前面，{@code items} 中声明的条目追加在后面；
 * 最终没有任何条目时该奖池会被跳过。
 */
public enum LotteryKind {
    NORMAL,
    ALL_PLANT_CARDS,
    ALL_ZOMBIE_CARDS,
    ALL_SUMMON_CARDS
}
