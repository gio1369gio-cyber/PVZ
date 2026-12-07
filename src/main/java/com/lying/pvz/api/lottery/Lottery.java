package com.lying.pvz.api.lottery;

import com.lying.pvz.utils.others.WeightList;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * 已加载的奖池定义，来自数据包 {@code data/<ns>/lotterys/*.json}。
 *
 * <p>由 {@code LotteryImpl#from} 构建；{@code LotteryTypeLoader} 每次重载整体替换持有者，
 * 同一份实例在两次重载之间不变。
 *
 * <p>各字段用途：
 * <ul>
 *   <li>{@code id}：数据包路径标识符，写入老虎机 BlockEntity 的 {@code lottery_type} NBT / 网络数据；</li>
 *   <li>{@code kind}：见 {@link LotteryKind}，决定自动生成哪些卡片条目；</li>
 *   <li>{@code sunCost}：启动一次老虎机消耗的阳光（默认 25）；</li>
 *   <li>{@code tradePrice} / {@code tradeWeight}：{@code SlotMachineInjector} 生成可交易老虎机时的
 *       价格与抽取权重；</li>
 *   <li>{@code slotCount}：滚轮选项池长度（JSON {@code slot_count}，缺省 {@code entries.size()}）；</li>
 *   <li>{@code entries}：全部条目，顺序即索引；索引被 BlockEntity 的 {@code slot_i_j} 持久化；</li>
 *   <li>{@code weightedTable}：按 {@code entries} 顺序建立的权重表。</li>
 * </ul>
 *
 * <p><b>注意</b>：{@code entries} 在紧凑构造器中被 {@code List.copyOf}，
 * 但 {@code weightedTable} 没有复制，仍是构建时的可变 {@code WeightList}；
 * 外部不应修改它（尤其不要调用 {@code clear()} / {@code setTotal()}）。
 * 条目权重之和必须大于 0，否则 {@link #getRandomEntryIndex(RandomSource)} 内部的
 * {@code RandomSource#nextInt(int)} 会抛异常。
 *
 * @param id           奖池标识符
 * @param kind         奖池类型
 * @param sunCost      单次抽奖消耗阳光
 * @param tradePrice   交易价格
 * @param tradeWeight  交易抽取权重
 * @param slotCount    滚轮选项池长度
 * @param entries      全部条目，顺序即索引
 * @param weightedTable 权重表
 */
public record Lottery(
        Identifier id,
        LotteryKind kind,
        int sunCost,
        int tradePrice,
        int tradeWeight,
        int slotCount,
        List<SlotEntry> entries,
        WeightList<SlotEntry> weightedTable
) {

    public Lottery {
        entries = List.copyOf(entries);
    }

    /**
     * 按索引取条目。
     *
     * <p>越界返回 {@code null}。常见于：
     * <ul>
     *   <li>{@code /reload} 后 {@code entries.size()} 变小，而 BlockEntity 缓存的
     *       {@code slotIndices} 仍是旧值；</li>
     *   <li>旧存档里的 {@code slot_i_j} 来自更早版本、条目更少的奖池；</li>
     *   <li>{@code slotCount} 大于 {@code entries.size()} 时，直接对前者取随机索引
     *       （如 {@code JackBoxItem}）。</li>
     * </ul>
     * 调用方（老虎机 BlockEntity、JackBoxItem、SlotMachineScreen）都会判 {@code null}。
     */
    @Nullable
    public SlotEntry getSlotType(int index) {
        if (index < 0 || index >= this.entries.size()) return null;
        return this.entries.get(index);
    }

    /**
     * 条目数量（{@code entries.size()}），用于索引边界校验；不等于 {@link #slotCount()}。
     */
    public int getSize() {
        return this.entries.size();
    }

    /**
     * 按权重抽一个条目，返回其在 {@code entries} 中的索引。
     *
     * <p>通过 {@code entries::indexOf} 反查索引，因此内容相等的重复条目只会返回第一个索引；
     * 权重表返回空 {@code Optional} 时返回 {@link Optional#empty()}。
     * 权重表 {@code total <= 0} 会由 {@code WeightList} 抛异常，不属于本方法的返回值语义。
     */
    public Optional<Integer> getRandomEntryIndex(RandomSource rand) {
        return this.weightedTable.getRandomItem(rand)
                .map(this.entries::indexOf)
                .filter(i -> i >= 0);
    }
}
