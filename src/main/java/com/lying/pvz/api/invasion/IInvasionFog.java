package com.lying.pvz.api.invasion;

/**
 * 迷雾入侵策略（数据驱动，随入侵快照同步到客户端）。
 *
 * <p>实现固定为 {@code common.invasion.type.InvasionFog} record，由入侵类型 JSON 的
 * {@code fog} 字段反序列化。当前只有两个字段有真实读取方：
 * <ul>
 *   <li>{@link #strength()}：经 {@code InvasionSnapshot} 同步后，由
 *       {@code PvZOverlayEvents} 在客户端叠加视觉雾；</li>
 *   <li>{@link #hideRaiders()}：由 {@code Invasion#applyFogHiding()} 每 20 tick 判定，
 *       对未被路灯花照亮、且未贴近友方植物的入侵怪物施加雾隐与隐身效果。</li>
 * </ul>
 * 其余字段虽会被编解码与网络同步，但目前没有消费方。
 *
 * <p><b>第三方模组不应实现本接口</b>——签名将在未来版本扩展；且快照同步只识别内置的
 * {@code InvasionFog} 实现，自定义实现不会把视觉雾送到客户端。
 */
public interface IInvasionFog {

    /** 视觉雾不透明度，0~1；客户端会 clamp 后叠加。数据包默认 0.85。 */
    float strength();

    /** 可视近界：该距离内无雾。当前无消费方；数据包默认 8。 */
    int nearDistance();

    /** 雾区半径 / 可视远界：该距离外完全遮蔽。当前无消费方；数据包默认 32。 */
    int farDistance();

    /** 持续 tick；小于等于 0 表示整场入侵常驻。当前无消费方；数据包默认 0。 */
    int duration();

    /** 结束时淡出 tick。当前无消费方；数据包默认 200。 */
    int fadeTicks();

    /** 是否雾隐入侵刷出的怪物。默认 true；本字段当前有实际读取方。 */
    boolean hideRaiders();

    /** 是否雾隐植物。默认 false（自己种的植物可见）；当前无消费方。 */
    boolean hidePlants();
}
