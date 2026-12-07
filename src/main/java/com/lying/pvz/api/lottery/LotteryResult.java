package com.lying.pvz.api.lottery;

import org.jspecify.annotations.Nullable;

/**
 * 老虎机一次判定的结果。
 *
 * <p>{@code count} 表示连中次数：0 为未中奖（此时 {@code entry} 为 {@code null}），
 * 1 为三个滚轮中有两个相同，3 为三个全相同。当前实现<b>不会产出 2</b>，
 * 2 只是 API 预留值。
 *
 * <p>本 record 只做数据载体，不校验 {@code entry} 与 {@code count} 的一致性；
 * {@link #win()} 仅以 {@code entry} 是否为 {@code null} 判定。
 */
public record LotteryResult(@Nullable SlotEntry entry, int count) {

    /**
     * 是否中奖，即 {@code entry != null}。不检查 {@code count}。
     */
    public boolean win() {
        return this.entry != null;
    }

    /**
     * 未中奖结果，等价于 {@code new LotteryResult(null, 0)}。
     */
    public static LotteryResult miss() {
        return new LotteryResult(null, 0);
    }

    /**
     * 构造中奖结果。调用方应保证 {@code entry} 非 {@code null}、
     * {@code count} 为 1 或 3（2 为预留值）；本方法不做校验。
     *
     * @param entry 中奖条目
     * @param count 连中次数
     */
    public static LotteryResult win(SlotEntry entry, int count) {
        return new LotteryResult(entry, count);
    }
}
