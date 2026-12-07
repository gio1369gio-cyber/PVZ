package com.lying.pvz.api.lottery;

/**
 * 奖池条目的类型，决定中奖后的奖励发放和老虎机 GUI 图标。
 *
 * <p><b>序列化</b>：数据包字段 {@code type} 用小写名称编解码
 * （{@code SlotJson.CODEC}），默认值为 {@link #ITEM}；<b>不持久化 {@code ordinal()}</b>。
 * 重排安全，重命名会让旧数据包加载失败。
 *
 * <p>实际消费方（{@code SlotMachineBlockEntity#genBonusResult} 与
 * {@code SlotMachineScreen#extractSlotMachineContent}）：
 * <ul>
 *   <li>{@link #ITEM}：调用 {@link SlotEntry#createStack()} 构造物品并落地；GUI 画物品图标；</li>
 *   <li>{@link #SUN}：按 {@code sunCost} 生成阳光（单连 3 倍，三连 10 倍）；GUI 画阳光图标；</li>
 *   <li>{@link #JEWEL}：生成宝石实体（单连 2 个，三连 7 个）；GUI 画宝石图标；</li>
 *   <li>{@link #EVENT}：无额外奖励（{@code LotteryEvent} 已统一发布）；GUI 画事件图标；</li>
 *   <li>{@link #TREE_XP} / {@link #COIN}：当前既无发奖分支也无图标，属于预留值。</li>
 * </ul>
 */
public enum SlotKind {
    ITEM,
    SUN,
    JEWEL,
    TREE_XP,
    COIN,
    EVENT
}
