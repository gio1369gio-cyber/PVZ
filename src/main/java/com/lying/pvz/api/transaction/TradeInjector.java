package com.lying.pvz.api.transaction;

import com.lying.pvz.common.level.entity.npc.AbstractDaveEntity;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

import java.util.function.Consumer;

/**
 * 商店刷新时的动态商品注入器。
 *
 * <p>与 {@link TransactionType#goods()} 中的静态候选不同，注入器由代码生成商品，
 * 在常规候选抽取完成后调用，通过 {@link Context#sink()} 把商品追加进本次刷新结果。
 * 追加的商品不受 {@code goodCount} 与权重池限制。实现需注册到 {@code TransactionCodecs}，
 * 其 {@link #id()} 与数据包 {@code injectors} 列表中的标识符按字符串匹配。
 */
public interface TradeInjector {

    /** 注册与查找用的标识符，对应数据包 {@code injectors} 中列出的 id。 */
    Identifier id();

    /** 向本次刷新结果追加商品；可追加任意件，内置实现按各自权重抽取若干件。 */
    void inject(Context ctx);

    /**
     * 注入上下文，由 {@code TransactionManager} 在刷新时构造。
     *
     * @param owner      发起本次刷新的 Dave 实体
     * @param random     本次刷新使用的随机源
     * @param registries 注册表访问器，供需要物品/注册表的注入器使用
     * @param sink       追加商品的接收器
     */
    record Context(
            AbstractDaveEntity owner,
            RandomSource random,
            HolderLookup.Provider registries,
            Consumer<GoodType> sink
    ) {}
}