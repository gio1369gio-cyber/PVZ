package com.lying.pvz.api.transaction;

import com.lying.pvz.api.raid.IAmountDefinition;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * 商店的一次"交易类型"定义，由 {@code data/<namespace>/transaction/<id>.json} 加载。
 *
 * <p>它描述刷新时如何生成商品：{@link #goods()} 提供候选池，
 * 其中 {@code must} 商品必定入选，其余按权重无放回抽取 {@link #goodCount()} 件；
 * 随后再调用 {@link #injectors()} 指定的注入器在代码侧追加商品。
 * 运行时由 {@code TransactionManager} 消费本 record 并维护实际商品列表。
 *
 * <p>构造时两个列表均转为不可变副本，避免数据包加载后定义被外部改动。
 *
 * @param id         本定义的标识符（数据包文件名）
 * @param goodCount  非必出商品的抽取数量（掷出后钳到非负）
 * @param goods      候选商品定义
 * @param injectors  刷新时额外调用的商品注入器标识符
 */
public record TransactionType(
        Identifier id,
        IAmountDefinition goodCount,
        List<GoodType> goods,
        List<Identifier> injectors
) {
    public TransactionType {
        goods = List.copyOf(goods);
        injectors = List.copyOf(injectors);
    }
}