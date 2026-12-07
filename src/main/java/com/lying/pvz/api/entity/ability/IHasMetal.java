package com.lying.pvz.api.entity.ability;

/**
 * 携带金属覆层（如梯子、铁门、铁桶、头盔）。
 *
 * <p>由 {@code IPAZEntity} 继承；当前实现把它当作<b>布尔状态</b>而非可叠加层数：
 * {@code PlantEntity} 用 {@code PAZState.METAL} 表示植物身上的梯子，
 * {@code PVZZombieEntity} 默认无金属，具体僵尸子类各自覆写。
 * 磁铁菇会读取 {@link #getMetalType()} 并把金属吸走（调用
 * {@link #decreaseMetal()} 后按类型生成掉落物）。
 */
public interface IHasMetal {

    /** 当前是否带金属覆层。 */
    boolean hasMetal();

    /** 添加覆层；内置实现把状态位置为 true。 */
    void increaseMetal();

    /** 移除覆层；内置实现把状态位置为 false。 */
    void decreaseMetal();

    /** 覆层类型；无覆层时返回 {@link MetalTypes#EMPTY}。 */
    MetalTypes getMetalType();
}