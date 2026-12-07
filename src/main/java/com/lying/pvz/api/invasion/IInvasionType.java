package com.lying.pvz.api.invasion;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Optional;

/**
 * 入侵类型配置视图（数据包 JSON 反序列化结果）。
 *
 * <p>实现为 {@code common.invasion.type.InvasionType}，ID 由数据包加载器的 map key 提供。
 * 通过 {@code IInvasionAPI#invasionTypes()} 查询；同 ID 的数据包定义会覆盖 API 注册的定义。
 */
public interface IInvasionType {

    /**
     * 唯一标识，{@code namespace:path} 形式。
     */
    Identifier getID();

    /**
     * 显示名称，由翻译键 {@code invasion.<namespace>.<path>.name} 生成，
     * 并套用 {@link #getDisplayColor()} 样式。
     */
    MutableComponent getName();

    /**
     * 是否为辅助入侵。辅助类型不单独启动，而是在主入侵开始时另行抽取加入。
     */
    boolean isAssist();

    /**
     * 触发权重，默认 10。两种抽取路径语义不同：
     * <ul>
     *   <li>主入侵：按本值加权抽取（内部下限 1），值越大越容易选中；</li>
     *   <li>辅助入侵：逐类型独立判定 {@code random.nextInt(max(1, 本值)) == 0}，值越大反而越难入选。</li>
     * </ul>
     */
    int getTriggerChance();

    /**
     * 玩家需要的最低树等级。数据包未显式配置时，取所有刷怪条目
     * {@link ISpawnType#getInvasionLevel()} 的最小值；无刷怪条目时为 0。
     */
    int getRequireLevel();

    /**
     * 刷怪条目列表，不可变。
     */
    List<ISpawnType> getSpawns();

    /**
     * 波次总数，等于配置中 {@code waves} 的条数。
     */
    int getTotalWaveCount();

    /**
     * 每波触发时刻（相对本次入侵开始的 tick）。长度等于 {@link #getTotalWaveCount()}，
     * 返回的是副本。空数组表示未配置波次，运行时改用按玩家等级滚动的默认波次。
     */
    int[] getWaveTimes();

    /**
     * 每波刷怪量（用于团队生成上限）。长度等于 {@link #getTotalWaveCount()}，返回的是副本。
     */
    int[] getWaveSpawnCounts();

    /**
     * 迷雾策略。无雾时返回 {@code null}。
     */
    IInvasionFog getFog();

    /**
     * 奖励资源 ID。无奖励时返回空。
     *
     * <p><b>当前无消费方</b>：该字段会被编解码，但运行时没有读取点，属于预留配置。
     */
    Optional<Identifier> getBonus();

    /**
     * 显示颜色。不返回 {@code null}，数据包未配置时默认白色。
     */
    TextColor getDisplayColor();
}
