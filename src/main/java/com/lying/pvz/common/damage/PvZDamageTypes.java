package com.lying.pvz.common.damage;

import com.lying.pvz.utils.StringUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

import javax.annotation.Nullable;

/**
 * PVZ 通用伤害类型 {@code pvz:generic} 的 key 与 holder 缓存。
 *
 * <p>类型本体由 {@code PvZDamageType#bootstrap} 注册到原版 {@code damage_type} registry；
 * 本类只持有 key 与从 registry 解析出的 {@link Holder}，供 {@link PvZEntityDamageSource}
 * 在无实体可查 registry 时构造伤害源。
 *
 * <p>绑定由 {@code PVZServerEvents} 在 {@code ServerStartedEvent}（服务端）与
 * {@code LevelEvent.Load}（按 {@code level.isClientSide()} 分流）中完成，双端各存一个
 * volatile 引用，重复 bind 覆盖旧值。
 */
public class PvZDamageTypes {

    private PvZDamageTypes() {}

    /**
     * damage type 的 registry key（{@code pvz:generic}）。
     * 由 {@code PvZDamageType#bootstrap} 注册，对应数据包文件
     * {@code data/pvz/damage_type/generic.json}；改名需同步改数据包路径。
     */
    public static final ResourceKey<DamageType> PVZ_GENERIC =
            ResourceKey.create(Registries.DAMAGE_TYPE, StringUtil.id("generic"));

    /** 服务端 registry 的 holder，供服务端构造 DamageSource。 */
    private static volatile Holder<DamageType> serverHolder;
    /** 客户端 registry 的 holder，仅客户端本地使用。 */
    private static volatile Holder<DamageType> clientHolder;

    /**
     * 无实体构造时的回退 holder。
     *
     * <p>优先返回服务端 holder；服务端尚未 bind 时回退客户端 holder（避免类加载期崩溃）。
     * 两端都未 bind 则抛 {@link IllegalStateException}；异常文案中的 bind 指
     * {@link #bind(HolderLookup.Provider, boolean)}。
     */
    public static Holder<DamageType> genericHolder() {
        Holder<DamageType> h = serverHolder;
        if (h != null) {
            return h;
        }
        h = clientHolder;
        if (h != null) {
            return h;
        }
        throw new IllegalStateException(
                "[PVZ] PvZDamageTypes.PVZ_GENERIC holder 尚未绑定 registry。"
                        + "请确认在 ServerStartedEvent / 服务端 LevelEvent.Load 中调用 "
                        + "PvZDamageTypes.bind(..., false)");
    }

    /**
     * 从 registry 解析 {@link #PVZ_GENERIC} 的 holder 并注入缓存。
     *
     * <p>{@code registries=null} 时静默返回（不清理已有 holder）。解析失败由
     * {@code lookupOrThrow}/{@code getOrThrow} 直接抛异常。重复调用以最后一次为准。
     *
     * @param registries registry 访问器，null 时跳过
     * @param clientSide true 写客户端 holder，false 写服务端 holder
     */
    public static void bind(@Nullable HolderLookup.Provider registries, boolean clientSide) {
        if (registries == null) {
            return;
        }
        Holder<DamageType> holder = registries.lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(PVZ_GENERIC);
        if (clientSide) {
            clientHolder = holder;
        } else {
            serverHolder = holder;
        }
    }
}