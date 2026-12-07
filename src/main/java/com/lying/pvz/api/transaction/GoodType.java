package com.lying.pvz.api.transaction;

import com.lying.pvz.common.transaction.TransactionCodecs;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * 商店中的一条商品定义：一个 {@link GoodKind} 加上价格、权重、库存等通用字段。
 *
 * <p>数据包里由 {@link #CODEC} 读取（{@code "type"} 决定 kind，其余字段有默认值），
 * 运行时由 {@code TransactionManager} 刷新：{@code must} 商品直接入选，其余按
 * {@code weight} 无放回抽样，每售出一次把 {@code limit} 减一。
 *
 * @param kind   商品种类，决定图标、描述、资格校验与交付方式
 * @param price  价格；{@code > 0} 时购买扣这么多货币，{@code <= 0} 视为免费
 * @param weight 加权抽样权重（仅非必出商品使用），负值按 {@code 0} 处理
 * @param limit  剩余可购次数；减到 0 后非必出商品不再展示与购买
 * @param must   是否必出：每次刷新无条件加入，且不受 {@code limit} 限制
 */
public record GoodType(
        GoodKind kind,
        int price,
        int weight,
        int limit,
        boolean must
) {

    /** 通用字段。与 kind 的 dispatch 字段合并成 MapCodec。 */
    private record Extra(int price, int weight, int limit, boolean must) {}

    private static final MapCodec<Extra> EXTRA_MC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.optionalFieldOf("price", 1000).forGetter(Extra::price),
            Codec.INT.optionalFieldOf("weight", 100).forGetter(Extra::weight),
            Codec.INT.optionalFieldOf("limit", 10).forGetter(Extra::limit),
            Codec.BOOL.optionalFieldOf("must", false).forGetter(Extra::must)
    ).apply(i, Extra::new));

    /**
     * "type" 走 {@link GoodKind} dispatch，其余字段由 {@link #EXTRA_MC} 消费。
     * 缺省值：price=1000、weight=100、limit=10、must=false。
     */
    public static final Codec<GoodType> CODEC = Codec.mapPair(
            TransactionCodecs.goodKindMapCodec(),
            EXTRA_MC
    ).xmap(
            p -> new GoodType(p.getFirst(),
                    p.getSecond().price(), p.getSecond().weight(),
                    p.getSecond().limit(), p.getSecond().must()),
            gt -> Pair.of(gt.kind(),
                    new Extra(gt.price(), gt.weight(), gt.limit(), gt.must()))
    ).codec();

    /** 返回仅 {@code limit} 变更为 {@code newLimit} 的新实例（售出后扣库存用）。 */
    public GoodType withLimit(int newLimit) {
        return new GoodType(kind, price, weight, newLimit, must);
    }

    /**
     * 仅按 {@link #kind} 与 {@link #price} 判定相等；weight、limit、must 不参与。
     * 这样即使库存耗尽后 {@link #withLimit} 生成了新实例，仍可按内容找回对应商品。
     */
    @Override
    public boolean equals(Object o) {
        return o instanceof GoodType g
                && this.kind.equals(g.kind)
                && this.price == g.price;
    }

    @Override
    public int hashCode() {
        return this.kind.hashCode() * 31 + this.price;
    }
}