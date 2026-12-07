package com.lying.pvz.api.entity.projectile;

/**
 * 弹药变体接口（<b>预留</b>，当前无实现类）。
 *
 * <p>全项目检索：没有任何类实现本接口，也没有字段 / 方法以 {@link IVariant} 声明；
 * 当前实际变体方案是 {@code BulletKind.VariantDef}（record）+ {@code VariantTable}（id → 定义，
 * 以及"当前变体 + 触发器 → 新变体"的转移表），由 {@code ShotSpec.variant(int)} 选用。
 *
 * <p>若未来实现本接口，{@link #id()} 应返回稳定整数 ID（0 号为默认 / 兜底变体），
 * 与 {@code VariantTable} 的约定保持一致。
 */
public interface IVariant {

    /**
     * 变体的稳定整数 ID。{@code VariantTable} 要求 0 号变体存在作为默认与兜底；
     * 当前实际由 {@code BulletKind.VariantDef#id()} 承担该职责。
     */
    int id();
}
