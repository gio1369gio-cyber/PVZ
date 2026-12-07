package com.lying.pvz.api.raid;

import com.mojang.datafixers.util.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 挑战组件的配置数据，由数据包 JSON 反序列化得到。
 *
 * <p>内置实现是 {@code DefaultChallengeDefinition}，其 {@code type} 为 {@code "default"}。
 * 运行时由 {@code ChallengeTypeLoader} 解析并交给 {@code ChallengeManager} 持有；
 * 通过 {@link IRaidAPI#definitions()} / {@link IRaidAPI#getDefinition(Identifier)} 查询。
 *
 * <p>波次相关方法的 {@code wavePos} 均为 0-based；内置实现会把越界值钳到最后一波。
 */
public interface IChallengeDefinition {

    /** JSON 组件类型名（dispatch 的 {@code type} 字段）。 */
    String type();

    /**
     * 本定义在注册表中的 key，即数据包文件路径。
     * 由 loader 解析后、注册前注入；目前只有内置 {@code DefaultChallengeDefinition}
     * 会被注入，自定义实现需自行保证该方法可用。
     */
    Identifier getDefinitionId();

    /**
     * 显示名称的默认翻译键：{@code challenge.<namespace>.<path>.name}。
     * 用于挑战信封等条目展示，与 {@link #getTitle()}（Boss 栏标题）不是一回事。
     */
    default MutableComponent getName() {
        final Identifier id = this.getDefinitionId();
        return Component.translatable(
                "challenge." + id.getNamespace() + "." + id.getPath() + ".name");
    }

    /** 指定波次的准备阶段时长（tick）。 */
    int getPrepareCD(int wavePos);

    /** 指定波次的持续上限（tick）。 */
    int getLastDuration(int wavePos);

    /** 波次总数，必须至少为 1。 */
    int getTotalWaveCount();

    /** 胜利后停留在 VICTORY 状态的 tick 数，到时移除实例。 */
    int getWinTick();

    /** 失败后停留在 LOSS 状态的 tick 数，到时移除实例。 */
    int getLossTick();

    /** 推荐等级。困难模式下按玩家树等级高出该值的差值，给刷出的 PAZ 实体随机技能。 */
    int getRecommendLevel();

    /** 是否作为可交易的挑战信封出现。 */
    boolean canTrade();

    /** 交易信封的抽取权重，越大越容易被抽中。 */
    int getTradeWeight();

    /** 交易信封的价格。 */
    int getTradePrice();

    /**
     * 指定波次是否已经刷完所有条目。实际进入下一波还要求场上 raider 为空。
     *
     * @param wavePos  波次序号，0-based
     * @param spawnPos 当前刷怪条目游标，0-based
     */
    boolean isWaveFinish(int wavePos, int spawnPos);

    /** 指定波次的刷怪条目列表。 */
    List<ISpawnDefinition> getSpawns(int wavePos);

    /** 全部波次。 */
    List<IWaveDefinition> getWaves();

    /**
     * 指定波次的刷怪位置配置；返回 {@code null} 时回退到挑战定义级的 placement。
     */
    IPlacementDefinition getPlacement(int wavePos);

    /** 是否带有指定标签。 */
    boolean hasTag(String tag);

    /** 是否在指定维度可创建。内置实现的空列表表示不限制维度。 */
    boolean isSuitableDimension(ResourceKey<Level> type);

    /** 进入新一波时是否向玩家发送回合标题。 */
    boolean showRoundTitle();

    /** 刷出的生物是否被强制拉回挑战中心附近。 */
    boolean shouldCloseToCenter();

    /** 作者列表，来自 JSON {@code authors}。 */
    List<String> getAuthors();

    /** 胜利奖励列表，按配置顺序依次发放。 */
    List<IRewardDefinition> getRewards();

    /** Boss 栏默认标题。 */
    Component getTitle();

    /** 胜利时追加在 Boss 栏标题后的文本。 */
    Component getWinTitle();

    /** 失败时追加在 Boss 栏标题后的文本。 */
    Component getLossTitle();

    /** Boss 栏颜色。 */
    BossEvent.BossBarColor getBarColor();

    /** 首次 tick 播放的准备音效；可为 {@code null}。 */
    SoundEvent getPrepareSound();

    /** 每波开始时播放的音效；可为 {@code null}。 */
    SoundEvent getStartWaveSound();

    /** 胜利音效；可为 {@code null}。 */
    SoundEvent getWinSound();

    /** 失败音效；可为 {@code null}。 */
    SoundEvent getLossSound();

    /**
     * 挑战说明文本，元素为（文本，颜色整数）对，由 {@code ChallengeDescriptionScreen} 逐行渲染。
     * 内置实现在未配置 {@code messages} 时回退到 6 条翻译键
     * {@code challenge.<namespace>.<path>.msg1..6}。
     */
    List<Pair<MutableComponent, Integer>> getDescription();

    /**
     * 标签列表。<b>当前内置定义未覆写本方法</b>，即使 JSON 配置了 {@code tags} 也返回空列表；
     * 实际判定请走 {@link #hasTag(String)}。
     */
    default List<String> getTags() {
        return List.of();
    }

    /**
     * 可用维度列表。<b>当前内置定义未覆写本方法</b>，即使 JSON 配置了 {@code dimensions}
     * 也返回空列表；实际判定请走 {@link #isSuitableDimension(ResourceKey)}。
     */
    default List<Identifier> getDimensions() {
        return List.of();
    }
}
