package com.lying.pvz.api.entity.ability;

/**
 * 可被伞叶击退的实体。
 *
 * <p>调用方是 {@code UmbrellaLeafEntity}：范围内实现本接口的实体
 * （当前为 {@code BungeeZombieEntity}，蹦极僵尸）被其 {@code pushBack()}
 * 强制驱离，避免直接空中降落偷袭植物。三叶草的吹飞不走本接口。
 */
public interface ICanPushBack {

    /** 由伞叶触发，实体自行执行退场 / 被驱离逻辑。 */
    void pushBack();
}