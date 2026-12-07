package com.lying.pvz.api.content.card;

import net.minecraft.world.level.block.state.BlockState;

/**
 * 卡片放置规则：判断给定方块状态是否可作为放置基座。
 *
 * <p>接口只有 {@link #canPlaceOnBlockState(BlockState)} 一个方法，接收实际点击位置的
 * {@link BlockState}（不是默认状态），因此规则可以按方块状态、流体或标签判断。
 * 内置规则见 {@code Placements}（如 {@code COMMON} / {@code WATER} / {@code GOLD}）。
 *
 * <p><b>调用方</b>：{@code CardPlacementService} 在普通放置路径上检查该规则；
 * 带"无土"附魔时会跳过检查。水生 / 外层植物走各自的水面 / 附着流程，
 * 其放置规则通常由构建器推导为 {@code Placements.NONE}。
 */
public interface ICardPlacement {

    /**
     * 判断该方块状态是否可作为放置基座。
     *
     * @param state 被点击位置的方块状态，调用方保证非空
     * @return 可作为基座时返回 true
     */
    boolean canPlaceOnBlockState(BlockState state);
}