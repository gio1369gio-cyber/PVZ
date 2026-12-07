package com.lying.pvz.common.damage;

import com.lying.pvz.common.level.entity.plant.assist.FodderBushEntity;
import com.lying.pvz.common.level.entity.plant.electric.MagnifyingGrassEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * PVZ 统一伤害源，直接继承原版 {@link DamageSource}（不实现 {@code IPVZDamageSource}，
 * 该 API 标记接口当前零实现）。
 *
 * <p>所有实例共用 {@link PvZDamageTypes#PVZ_GENERIC} 这一个 damage type；差异用
 * {@code name}（死亡消息后缀）与一组布尔标志表达，供各实体按语义判断免疫、外层防御、
 * 状态效果与音效。标志由 {@link #normal}/{@link #eat}/{@link #explode} 等工厂与
 * {@code setXxx} 链式设置；{@code BulletKinds} 在构造弹丸伤害源时按弹种追加标志。
 *
 * <p>主要消费方：{@code LivingEventHandler}（效果 / 音效 / 伤害上限）、
 * {@code AbstractPAZEntity} / {@code PVZZombieEntity}（受击清除无敌帧、isMustHurt 穿透免疫）、
 * {@code PVZHealthPartEntity}（isThroughDamage 决定是否走外层防御吸收）、
 * {@code SquashEntity} / {@code PlantCloserEntity}（{@link #isEnforceDamage} 扩展免疫）。
 *
 * <p>不序列化、不参与网络同步：通常每次伤害新建，仅无实体的 {@link #plantWilt()} /
 * {@link #chomperPlant()} 两个 DCL 单例复用（调用方不应修改其标志，否则会污染后续命中）。
 */
public class PvZEntityDamageSource extends DamageSource {

    private final List<MobEffectInstance> effects = new ArrayList<>();
    private final String msgId;
    private boolean isAppease = false;
    private boolean isParabola = false;
    private boolean isIceDamage = false;
    private boolean isFlameDamage = false;
    private boolean isExplosionDamage = false;
    private boolean isEatDamage = false;
    private boolean isCrushDamage = false;
    private boolean isThroughDamage = false;
    private boolean isThornDamage = false;
    private boolean isDefended = false;
    private boolean mustHurt = false;
    private int damageCount = 0;

    // 懒加载单例：DCL + volatile 保证多线程下唯一
    private static volatile PvZEntityDamageSource plantWilt;
    private static volatile PvZEntityDamageSource chomperPlant;

    /**
     * 构造无实体的伤害源（如枯萎），holder 由 {@link #resolveGenericType} 回退到缓存。
     *
     * @param name 死亡消息后缀，对应 {@code death.attack.pvz.<name>}
     */
    public PvZEntityDamageSource(String name) {
        this(name, null, null);
    }

    /**
     * 构造直接实体与致害实体相同的伤害源。
     *
     * @param name 死亡消息后缀
     * @param attacker 直接 / 致害实体
     */
    public PvZEntityDamageSource(String name, @Nullable Entity attacker) {
        this(name, attacker, attacker);
    }

    /**
     * 构造完整伤害源。
     *
     * @param name 死亡消息后缀
     * @param directEntity 直接命中的实体（弹丸 / 部件），可为 null
     * @param causingEntity 归属的致害实体，可为 null
     */
    public PvZEntityDamageSource(String name, @Nullable Entity directEntity, @Nullable Entity causingEntity) {
        super(resolveGenericType(directEntity, causingEntity),
                directEntity, causingEntity, null);
        this.msgId = name;
    }

    // ==================== 单例 ====================

    /**
     * 植物枯萎伤害源（{@code death.attack.pvz.plant_wilt}）。
     *
     * <p>DCL 懒加载单例：无实体、无附加标志。
     */
    public static PvZEntityDamageSource plantWilt() {
        PvZEntityDamageSource local = plantWilt;
        if (local == null) {
            synchronized (PvZEntityDamageSource.class) {
                local = plantWilt;
                if (local == null) {
                    local = new PvZEntityDamageSource("plant_wilt");
                    plantWilt = local;
                }
            }
        }
        return local;
    }

    /**
     * 食人花类植物的吞噬伤害源（{@code death.attack.pvz.chomper_plant}），带 {@code isEatDamage}。
     *
     * <p>DCL 懒加载单例，无 source entity：{@code PVZZombieEntity#isZombieInvulnerableTo}
     * 会因「来源实体无效且非魔法伤害」直接免疫。对僵尸请用 {@link #eat(Entity)}（带实体）。
     */
    public static PvZEntityDamageSource chomperPlant() {
        PvZEntityDamageSource local = chomperPlant;
        if (local == null) {
            synchronized (PvZEntityDamageSource.class) {
                local = chomperPlant;
                if (local == null) {
                    local = new PvZEntityDamageSource("chomper_plant").setEatDamage();
                    chomperPlant = local;
                }
            }
        }
        return local;
    }

    // ==================== Holder 解析 ====================

    /**
     * 解析 {@code pvz:generic} 的 {@link Holder.Reference}。
     *
     * <p>有实体 → 用 {@code entity.level().registryAccess()}（服务端 / 客户端各自 registry 正确）。
     * <p>无实体 → 回退到 {@link PvZDamageTypes#genericHolder()}（需先在 level 加载事件里 bind）。
     */
    private static Holder<DamageType> resolveGenericType(@Nullable Entity directEntity,
                                                         @Nullable Entity causingEntity) {
        Entity any = directEntity != null ? directEntity : causingEntity;
        if (any != null && !any.isRemoved()) {
            // 1.21.x: RegistryAccess 使用 lookupOrThrow，Registry 使用 getOrThrow
            return any.level().registryAccess()
                    .lookupOrThrow(Registries.DAMAGE_TYPE)
                    .getOrThrow(PvZDamageTypes.PVZ_GENERIC);
        }
        try {
            return PvZDamageTypes.genericHolder();
        } catch (IllegalStateException e) {
            throw new IllegalStateException(
                    "[PVZ] 构造无实体 PvZEntityDamageSource 时 PvZDamageTypes 尚未 bind。"
                            + "请确保 PvZDamageTypes.bind(..., false) 先于任何 "
                            + "plantWilt() / chomperPlant() / 静态初始化调用。", e);
        }
    }

    // ==================== 工厂方法 ====================

    /** 普通伤害（{@code normal}），不附加任何标志；弹丸与致害者可分别指定。 */
    public static PvZEntityDamageSource normal(Entity projectile, Entity attacker) {
        return new PvZEntityDamageSource("normal", projectile, attacker);
    }
    /** 普通伤害，直接实体与致害者相同。 */
    public static PvZEntityDamageSource normal(Entity attacker) {
        return normal(attacker, attacker);
    }

    /**
     * 啃咬伤害（{@code eat}），置 {@code isEatDamage}。
     *
     * <p>触发 {@code CHOMP} 音效，并被大蒜 / 饲料灌木 / 催眠菇等按啃咬语义响应。
     */
    public static PvZEntityDamageSource eat(Entity projectile, Entity attacker) {
        return new PvZEntityDamageSource("eat", projectile, attacker).setEatDamage();
    }
    /** 啃咬伤害，直接实体与致害者相同。 */
    public static PvZEntityDamageSource eat(Entity attacker) {
        return eat(attacker, attacker);
    }

    /**
     * 爆炸伤害（{@code explosion}），同时置 {@code isMustHurt} 与 {@code isExplosionDamage}。
     *
     * <p>{@code isMustHurt} 穿透僵尸 {@code isInvulnerableTo}；辣椒等额外叠加 {@code setExplosion()}
     * 的火焰来源属同一语义族。
     */
    public static PvZEntityDamageSource explode(Entity projectile, Entity shooter) {
        return new PvZEntityDamageSource("explosion", projectile, shooter)
                .setMustHurt().setExplosion();
    }
    /** 爆炸伤害，直接实体与致害者相同。 */
    public static PvZEntityDamageSource explode(Entity attacker) {
        return explode(attacker, attacker);
    }

    /** 必中伤害（{@code deadly}），只置 {@code isMustHurt}，穿透僵尸常规免疫。 */
    public static PvZEntityDamageSource causeDeadlyDamage(Entity projectile, Entity shooter) {
        return new PvZEntityDamageSource("deadly", projectile, shooter).setMustHurt();
    }
    /** 必中伤害，直接实体与致害者相同。 */
    public static PvZEntityDamageSource causeDeadlyDamage(Entity attacker) {
        return causeDeadlyDamage(attacker, attacker);
    }

    /** 碾压伤害（{@code crush}）：地刺类实体按 {@code isCrushDamage} 响应。 */
    public static PvZEntityDamageSource causeCrushDamage(Entity attacker) {
        return new PvZEntityDamageSource("crush", attacker).setCrushDamage();
    }

    /**
     * 地刺反伤（{@code thorn}），同时置 {@code isThornDamage} 与 {@code isThroughDamage}。
     *
     * <p>{@code through} 使 {@code PVZHealthPartEntity} 跳过外层防御吸收分支，直击宿主。
     */
    public static PvZEntityDamageSource causeThornDamage(Entity projectile, Entity shooter) {
        return new PvZEntityDamageSource("thorn", projectile, shooter).setThornDamage().setThroughDamage();
    }
    /** 地刺反伤，直接实体与致害者相同。 */
    public static PvZEntityDamageSource causeThornDamage(Entity attacker) {
        return causeThornDamage(attacker, attacker);
    }

    /** 冰伤害（{@code ice}）；飞行僵尸等按 {@code isIceDamage} 做额外判定。 */
    public static PvZEntityDamageSource causeIceDamage(Entity projectile, Entity shooter) {
        return new PvZEntityDamageSource("ice", projectile, shooter).setIceDamage();
    }
    /** 冰伤害，直接实体与致害者相同。 */
    public static PvZEntityDamageSource causeIceDamage(Entity attacker) {
        return causeIceDamage(attacker, attacker);
    }

    /** 火焰伤害（{@code flame}）：命中时移除目标寒冷 / 冻结效果，安抚类还播火焰命中音效。 */
    public static PvZEntityDamageSource causeFlameDamage(Entity projectile, Entity shooter) {
        return new PvZEntityDamageSource("flame", projectile, shooter).setFlameDamage();
    }
    /** 火焰伤害，直接实体与致害者相同。 */
    public static PvZEntityDamageSource causeFlameDamage(Entity attacker) {
        return causeFlameDamage(attacker, attacker);
    }

    /** 棱镜草 laser 伤害源（{@code magnifying_grass}），无附加标志，直接实体为棱镜草自身。 */
    public static PvZEntityDamageSource magnifyingGrass(MagnifyingGrassEntity entity, Entity shooter) {
        return new PvZEntityDamageSource("magnifying_grass", entity, shooter);
    }

    /** 饲料灌木伤害源（{@code bush}），置 {@code isEatDamage + isThroughDamage}（穿透外层防御）。 */
    public static PvZEntityDamageSource bush(FodderBushEntity bush, Entity shooter) {
        return new PvZEntityDamageSource("bush", bush, shooter).setEatDamage().setThroughDamage();
    }
    // ==================== 判定 ====================

    /**
     * 判定「普通直伤」——不携带 PVZ 特殊伤害标志、也不带原版弹射物 / 火 / 爆炸等标签的伤害。
     *
     * <p><b>注意：方法名与语义相反。</b>实现是排除法：PVZ 伤害源只有在 appease / parabola /
     * flame / explosion / eat / crush / mustHurt <em>全部为 false</em> 时才返回 {@code true}；
     * 非 PVZ 伤害源只有在不属于原版弹射物 / 女巫抗性 / 火 / 爆炸标签时才返回 {@code true}。
     * 因此这里的 {@code true} 表示「常规可被植物视为目标的攻击」，不是"穿透免疫的强制伤害"。
     *
     * <p>两个调用方（{@code SquashEntity}、{@code PlantCloserEntity}）都把本方法返回
     * {@code true} 作为 {@code isPlantImmuneTo} 追加免疫的条件；上述被排除的特殊类型
     * （含真正穿透免疫的 {@code isMustHurt}）反而可以打到它们。
     *
     * <p>{@code through}（穿透外层防御）与 {@code thorn}（地刺反伤）不参与本判定，
     * 由 {@code PVZHealthPartEntity} / {@code BalloonZombieEntity} 等调用方独立处理。
     */
    public static boolean isEnforceDamage(DamageSource source) {
        if (source instanceof PvZEntityDamageSource pds) {
            return !pds.isAppease() && !pds.isParabola()
                    && !pds.isFlameDamage() && !pds.isExplosionDamage()
                    && !pds.isEatDamage() && !pds.isCrushDamage()
                    && !pds.isMustHurt();
        }
        return !source.is(DamageTypeTags.IS_PROJECTILE)
                && !source.is(DamageTypeTags.WITCH_RESISTANT_TO)
                && !source.is(DamageTypeTags.IS_FIRE)
                && !source.is(DamageTypeTags.IS_EXPLOSION);
    }

    /**
     * 是否为直接伤害：直接实体与致害实体为同一实体。
     *
     * <p>本类额外要求直接实体非 null，因此无实体来源（如 {@link #plantWilt()}）恒为 false。
     */
    @Override
    public boolean isDirect() {
        return this.getDirectEntity() != null
                && this.getDirectEntity() == this.getEntity();
    }

    // ==================== 死亡消息 ====================

    /**
     * 与原版 DamageSource 一致的参数补全：
     * <ul>
     *   <li>无实体 + 有 killCredit → {@code death.attack.pvz.<id>.player}(victim, credit)</li>
     *   <li>有实体 + 手持自定义名物品 → {@code death.attack.pvz.<id>.item}(victim, name, item)</li>
     *   <li>其它 → {@code death.attack.pvz.<id>}(victim[, name])</li>
     * </ul>
     */
    @Override
    public Component getLocalizedDeathMessage(LivingEntity victim) {
        String key = "death.attack.pvz." + this.msgId;
        Entity causing = this.getEntity();
        Entity direct = this.getDirectEntity();

        if (causing == null && direct == null) {
            LivingEntity credit = victim.getKillCredit();
            return credit != null
                    ? Component.translatable(key + ".player",
                    victim.getDisplayName(), credit.getDisplayName())
                    : Component.translatable(key, victim.getDisplayName());
        }

        Component name = causing != null ? causing.getDisplayName() : direct.getDisplayName();
        ItemStack held = causing instanceof LivingEntity living
                ? living.getMainHandItem()
                : ItemStack.EMPTY;

        if (!held.isEmpty() && held.has(DataComponents.CUSTOM_NAME)) {
            return Component.translatable(key + ".item",
                    victim.getDisplayName(), name, held.getDisplayName());
        }
        return Component.translatable(key, victim.getDisplayName(), name);
    }

    @Override
    public String toString() {
        return "PvZEntityDamageSource (" + this.msgId + ")";
    }

    // ==================== 扩展字段 ====================

    /**
     * 设置保龄球等连续命中累计的命中次数。
     *
     * <p>仅 {@code WallNutBowlingEntity} / {@code GiantNutBowlingEntity} 写入；
     * {@code AbstractPAZEntity#die} 读取它抑制已结算的重复掉落。
     */
    public PvZEntityDamageSource setCount(int cnt) { this.damageCount = cnt; return this; }
    /** 连续命中次数，默认 0。 */
    public int getDamageCount() { return this.damageCount; }

    /** 添加命中后施加的状态效果；{@code LivingEventHandler#handleHurtEffects} 在未被防御时消费。 */
    public void addEffect(MobEffectInstance instance) {
        this.effects.add(Objects.requireNonNull(instance, "effect"));
    }
    /** 附带状态效果列表（内部可变引用，调用方只应遍历）。 */
    public List<MobEffectInstance> getEffects() { return this.effects; }

    /**
     * 标记伤害已被外层防御吸收。
     *
     * <p>由 {@code PVZHealthPartEntity#hurtServer} 在命中防御部件且非穿透时置 true；
     * {@code LivingEventHandler#handleHurtEffects} 据此跳过效果施加与火焰解冻。
     */
    public void setDefended(boolean is) { this.isDefended = is; }
    /** 是否已被外层防御吸收。 */
    public boolean isDefended() { return this.isDefended; }

    /** 安抚类（豌豆 / 星星 / 孢子 / 金属弹）标志：气球 / 挖矿僵尸据此免疫。 */
    public boolean isAppease() { return isAppease; }
    /** 置安抚类标志，由 {@code BulletKinds} 在弹丸伤害源上调用。 */
    public PvZEntityDamageSource setAppease() { this.isAppease = true; return this; }

    /** 抛物线投掷类（卷心菜 / 玉米 / 西瓜等）标志：气球 / 挖矿 / 标靶僵尸据此免疫。 */
    public boolean isParabola() { return isParabola; }
    /** 置抛物线标志，由 {@code BulletKinds} 调用。 */
    public PvZEntityDamageSource setParabola() { this.isParabola = true; return this; }

    /** 冰属性标志。 */
    public boolean isIceDamage() { return isIceDamage; }
    /** 置冰属性标志。 */
    public PvZEntityDamageSource setIceDamage() { this.isIceDamage = true; return this; }

    /** 火属性标志：命中时清除目标寒冷 / 冻结效果。 */
    public boolean isFlameDamage() { return isFlameDamage; }
    /** 置火属性标志。 */
    public PvZEntityDamageSource setFlameDamage() { this.isFlameDamage = true; return this; }

    /** 爆炸标志。 */
    public boolean isExplosionDamage() { return isExplosionDamage; }
    /** 置爆炸标志（仅设标志，不自动置 mustHurt；工厂 {@link #explode} 两者都设）。 */
    public PvZEntityDamageSource setExplosion() { this.isExplosionDamage = true; return this; }

    /** 啃咬标志：触发 CHOMP 音效，并被大蒜 / 饲料灌木 / 催眠菇响应。 */
    public boolean isEatDamage() { return isEatDamage; }
    /** 置啃咬标志。 */
    public PvZEntityDamageSource setEatDamage() { this.isEatDamage = true; return this; }

    /** 碾压标志：地刺 / 模仿者据此判定。 */
    public boolean isCrushDamage() { return isCrushDamage; }
    /** 置碾压标志。 */
    public PvZEntityDamageSource setCrushDamage() { this.isCrushDamage = true; return this; }

    /** 穿透标志：命中外层防御部件时不标记 defended，直击宿主。 */
    public boolean isThroughDamage() { return isThroughDamage; }
    /** 置穿透标志。 */
    public PvZEntityDamageSource setThroughDamage() { this.isThroughDamage = true; return this; }

    /** 地刺反伤标志：气球僵尸等据此判定。 */
    public boolean isThornDamage() { return isThornDamage; }
    /** 置反伤标志。 */
    public PvZEntityDamageSource setThornDamage() { this.isThornDamage = true; return this; }

    /** 必中标志：穿透 {@code PVZZombieEntity#isInvulnerableTo} 的常规免疫判定。 */
    public boolean isMustHurt() { return mustHurt; }
    /** 置必中标志。 */
    public PvZEntityDamageSource setMustHurt() { this.mustHurt = true; return this; }

}