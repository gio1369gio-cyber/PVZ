package com.lying.pvz.api.raid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Optional;

/**
 * 挑战（raid）子系统的对外 API，实现为 {@code ChallengeManager}。
 *
 * <p><b>集合返回值语义</b>：{@link #definitions()} 返回的是内部 map 的<b>只读视图</b>
 * （{@code Collections.unmodifiableMap} 包装），不是数据副本：每次调用都会得到新的包装对象，
 * 但内容会随数据包重载而变化。调用方不应长期持有并假定内容不变。
 */
public interface IRaidAPI {

    /* 组件类型注册（mod bus 阶段一次） */

    /**
     * 注册一种数量组件。参数 {@code name} 对应 JSON 的 {@code type} 字段，
     * 注册到全局静态表；同名会覆盖，应在数据包加载前完成。
     */
    void registerAmount(String name, MapCodec<? extends IAmountDefinition> codec);

    /** 注册一种生成位置组件，语义同 {@link #registerAmount(String, MapCodec)}。 */
    void registerPlacement(String name, MapCodec<? extends IPlacementDefinition> codec);

    /** 注册一种挑战定义组件，语义同 {@link #registerAmount(String, MapCodec)}。 */
    void registerChallenge(String name, MapCodec<? extends IChallengeDefinition> codec);

    /** 注册一种波次组件，语义同 {@link #registerAmount(String, MapCodec)}。 */
    void registerWave(String name, MapCodec<? extends IWaveDefinition> codec);

    /** 注册一种刷怪条目组件，语义同 {@link #registerAmount(String, MapCodec)}。 */
    void registerSpawn(String name, MapCodec<? extends ISpawnDefinition> codec);

    /** 注册一种奖励组件，语义同 {@link #registerAmount(String, MapCodec)}。 */
    void registerReward(String name, MapCodec<? extends IRewardDefinition> codec);

    /* 运行时 */

    /**
     * 尝试创建一个挑战实例。
     *
     * <p>下列情况返回 {@code false}：ID 未加载、维度不满足
     * {@link IChallengeDefinition#isSuitableDimension(net.minecraft.resources.ResourceKey)}、
     * 或 {@code pos} 附近已有挑战（逐轴距离严格小于配置的 raidRange）。
     *
     * <p>成功时先把实例登记到当前维度的 {@code ChallengeData}，再发布
     * {@code RaidStartEvent}；该事件不可取消，取消不会撤销实例。
     *
     * @param owner 发起玩家，可为 {@code null}（其 UUID 仅作记录）
     */
    boolean create(ServerLevel level, Identifier raidID, BlockPos pos, @Nullable ServerPlayer owner);

    /**
     * 实体是否属于某个正在运行的挑战。只检查刷出的 raider 集合，
     * 不检查参与者或已经死亡的玩家。
     */
    boolean isRaider(ServerLevel level, Entity entity);

    /**
     * 查询实体所属的挑战。逐个检查各挑战的 raider 集合，找不到返回 {@link Optional#empty()}。
     */
    Optional<IChallenge> getChallenge(ServerLevel level, Entity entity);

    /**
     * 查询坐标附近的挑战。判定是逐轴 {@code abs(delta) < raidRange()}，
     * 不是球形或平方距离；命中第一个即返回。
     */
    Optional<IChallenge> getNearByRaid(ServerLevel level, BlockPos pos);

    /**
     * 已加载的全部挑战定义，<b>只读视图</b>（见类级说明）。
     */
    Map<Identifier, IChallengeDefinition> definitions();

    /**
     * 按 ID 查挑战定义；未加载返回 {@link Optional#empty()}。
     */
    Optional<IChallengeDefinition> getDefinition(Identifier id);
}
