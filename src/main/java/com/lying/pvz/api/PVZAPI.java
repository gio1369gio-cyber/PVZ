package com.lying.pvz.api;

import com.lying.pvz.api.client.IClientLookup;
import com.lying.pvz.api.invasion.IInvasionAPI;
import com.lying.pvz.api.lookup.IPVZLookup;
import com.lying.pvz.api.raid.IRaidAPI;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * PVZ 模组对外 API 的全局入口，持有四个子系统的单例引用。
 *
 * <p><b>bootstrap 时机</b>：{@link #lookup()} / {@link #raid()} / {@link #invasion()}
 * 由 {@code RegistryHandler.bootstrapAPI()} 在 {@code FMLCommonSetupEvent} 阶段注入；
 * {@link #client()} 由客户端 {@code PVZClientSetup} 另行注入。专用服务端（dedicated server）
 * 不会执行客户端 bootstrap，因此在服务端调用 {@code client()} 同样会抛异常。
 *
 * <p><b>未 bootstrap 时</b>：各 getter 通过 {@link #require} 抛
 * {@link NullPointerException}，消息提示"called before bootstrap"。这属于调用时机错误，
 * 应在 {@code RegisterEvent} 之后再访问 API。
 *
 * <p>四个引用用 {@link AtomicReference} 持有，bootstrap 方法只做单次 set（无幂等保护，
 * 重复调用会覆盖），读取方无需自行缓存。
 */
public final class PVZAPI {

    private static final AtomicReference<@Nullable IPVZLookup> LOOKUP     = new AtomicReference<>();
    private static final AtomicReference<@Nullable IRaidAPI>    RAID       = new AtomicReference<>();
    private static final AtomicReference<@Nullable IClientLookup> CLIENT   = new AtomicReference<>();
    private static final AtomicReference<@Nullable IInvasionAPI> INVASION  = new AtomicReference<>();

    private PVZAPI() {
    }

    /** 注册表只读查询入口；未 bootstrap 时抛 {@link NullPointerException}。 */
    public static IPVZLookup lookup() {
        return require(LOOKUP, "lookup");
    }

    /** 挑战（ raid ）查询/创建入口；未 bootstrap 时抛 {@link NullPointerException}。 */
    public static IRaidAPI raid() {
        return require(RAID, "raid");
    }

    /** 入侵查询与控制入口；未 bootstrap 时抛 {@link NullPointerException}。 */
    public static IInvasionAPI invasion() {
        return require(INVASION, "invasion");
    }

    /**
     * 客户端模型/纹理查询入口。仅客户端 bootstrap 后可用；
     * 专用服务端或未 bootstrap 时抛 {@link NullPointerException}。
     */
    public static IClientLookup client() {
        return require(CLIENT, "client");
    }

    private static <T> T require(AtomicReference<@Nullable T> ref, String name) {
        return Objects.requireNonNull(
                ref.get(),
                () -> "PVZAPI." + name + "() called before bootstrap. "
                        + "Ensure your access happens after the PVZ mod's RegisterEvent stage.");
    }

    /* bootstrap 系列：参数本身在 @NullMarked 包内即为 @NonNull，直接 set 即可 */

    /** 注入注册表查询实现；由 {@code RegistryHandler.bootstrapAPI()} 调用。 */
    public static void bootstrapLookup(IPVZLookup lookup) {
        LOOKUP.set(lookup);
    }

    /** 注入挑战 API 实现；由 {@code RegistryHandler.bootstrapAPI()} 调用。 */
    public static void bootstrapRaid(IRaidAPI raid) {
        RAID.set(raid);
    }

    /** 注入入侵 API 实现；由 {@code RegistryHandler.bootstrapAPI()} 调用。 */
    public static void bootstrapInvasion(IInvasionAPI invasion) {
        INVASION.set(invasion);
    }

    /** 注入客户端查询实现；仅由客户端 {@code PVZClientSetup} 调用。 */
    public static void bootstrapClient(IClientLookup client) {
        CLIENT.set(client);
    }
}