package com.lying.pvz.api.event.card;

import com.lying.pvz.api.card.CardContent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

/**
 * 召唤卡成功使用事件（服务端，不可取消）。
 *
 * <p>在卡片完成生效后发布：此时阳光已扣除、冷却已写入（非创造模式）、
 * 植物实体或植物方块已生成，监听方只能观察，无法回滚。
 *
 * <p>两条路径都会发布本事件：
 * <ul>
 *   <li>{@code AbstractCardItem#commitUse}：实体型卡片（含模仿者卡）；</li>
 *   <li>{@code CardPlacementService#doPlace}：放置方块形态的植物。</li>
 * </ul>
 * 两者都先调用 {@code onUsedSuccessfully}（扣阳光 / 写冷却 / 消耗一次性卡），
 * 再发布本事件。创造模式下不扣阳光、不写冷却，但事件仍会发布。
 */
public class SummonCardUseEvent extends Event {

    private final Player player;
    private final ItemStack heldStack;
    private final CardContent content;

    /**
     * @param player    使用卡片的玩家
     * @param heldStack 玩家手持的卡片物品栈（模仿者卡时为模仿者卡本身）
     * @param content   解析后的卡片内容；{@link CardContent#effectiveStack()} 为内部卡
     */
    public SummonCardUseEvent(Player player, ItemStack heldStack, CardContent content) {
        this.player = player;
        this.heldStack = heldStack;
        this.content = content;
    }

    /**
     * 使用卡片的玩家。
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * 玩家手持的卡片物品栈。普通卡即卡片本身；模仿者卡为外部模仿者卡，
     * 需要实际生效的内部卡时用 {@link #getContent()} 的 {@code effectiveStack()}。
     */
    public ItemStack getHeldStack() {
        return this.heldStack;
    }

    /**
     * 解析后的卡片内容。{@link CardContent#effectiveStack()} 为实际生效的内部卡
     * （普通卡 = 自身，模仿者卡 = 内部卡）。
     */
    public CardContent getContent() {
        return this.content;
    }
}
