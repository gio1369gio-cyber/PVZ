package com.lying.pvz.api.entity;

import com.lying.pvz.api.content.paz.IZombieType;
import com.lying.pvz.api.entity.ability.BodyType;

/**
 * 掉落肢体（断手 / 断头 / 躯干）的只读渲染数据视图。
 *
 * <p>两个实现：服务端实体 {@code ZombieDropBodyEntity}（保存同步数据）与客户端
 * {@code ZombieDropBodyRenderState}（由前者快照而来）。二者共同供
 * {@code IZombieModel#tickPartAnim / renderBody} 读取，按模型分支绘制手 / 头 / 躯干。
 *
 * <p>与 {@code IHasMultiPart} 的“主实体附属碰撞箱”不同，本接口描述的是已脱离僵尸本体的
 * 独立掉落部件。僵尸类型、部位、迷你状态在掉落时从宿主快照，之后不再随宿主变化；
 * {@link #getAnimTime()} 是部件自身的存活计时。
 */
public interface IBodyEntity {

    /** 来源僵尸类型；渲染器据此取模型 / 贴图，解析失败回退普通僵尸。 */
    IZombieType getZombieType();

    /** 掉落部位；模型据此选择绘制分支。 */
    BodyType getBodyType();

    /** 是否附带手部防御模型（如铁门 / 盾），模型用它显示或隐藏防御部件。 */
    boolean hasHandDefence();

    /** 是否为迷你部件；掉落时从宿主 {@code isMiniZombie()} 快照，可能与本体后续状态不同。 */
    boolean isMini();

    /** 存活 tick 数；既驱动落地动画曲线，也用于 60 tick 寿命到期后销毁实体。 */
    int getAnimTime();
}
