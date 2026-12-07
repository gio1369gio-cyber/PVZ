package com.lying.pvz.api.client.model;

import com.lying.pvz.api.entity.IBodyEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;

/**
 * 僵尸模型接口。
 *
 * <p><b>加载约束</b>：本接口 import 客户端专用类型，<b>禁止服务端引用</b>。
 * 由客户端 {@code ClientModelRegistry} 按 {@code IZombieType.getID()} 持有工厂
 * （工厂接收 {@code EntityModelSet}，返回本接口实例）。
 *
 * <p><b>1.21 渲染系统</b>：{@code EntityModel<T>} 的 {@code T} 是
 * {@link EntityRenderState} 的子类（渲染状态），不再是实体类型；
 * 本接口用通配符返回，避免绑定具体的渲染状态实现。
 *
 * <p>本接口除本体模型外，还承担断肢渲染：{@code ZombieBodyRender} 用同一个
 * 模型实例先 {@link #tickPartAnim} 摆姿态，再 {@link #renderBody} 提交绘制。
 */
public interface IZombieModel {

    /**
     * 更新断肢姿态。仅用于渲染掉落肢体实体，不用于本体。
     *
     * <p>数据来源是 {@link IBodyEntity}（实际为 {@code ZombieDropBodyRenderState}），
     * 包含身体部位、旋转、动画刻等快照；调用方随后用同一部位的 ModelPart
     * 执行 {@link #renderBody}。
     *
     * @param ageInTicks 掉落肢体的动画刻，控制翻滚 / 摆动
     */
    void tickPartAnim(IBodyEntity entity, float limbSwing, float limbSwingAmount,
                      float ageInTicks, float netHeadYaw, float headPitch);

    /**
     * 渲染断肢。仅用于渲染掉落肢体实体，不用于本体。
     *
     * <p>1.21 走 collector 管线：调用方先在 {@link #tickPartAnim} 里摆好 ModelPart，
     * 再由本方法把 ModelPart 逐块提交到 {@link SubmitNodeCollector}，不直接调用
     * {@code EntityModel.renderToBuffer}。
     *
     * @param renderType 已由调用方通过 {@code getZombieModel().renderType(texture)} 算好
     */
    void renderBody(IBodyEntity entity, PoseStack stack, SubmitNodeCollector collector,
                    RenderType renderType, int packedLight, int packedOverlay);

    /**
     * 返回本体模型，renderer 用它取 {@code RenderType} 并渲染完整实体。
     */
    EntityModel<? extends EntityRenderState> getZombieModel();
}