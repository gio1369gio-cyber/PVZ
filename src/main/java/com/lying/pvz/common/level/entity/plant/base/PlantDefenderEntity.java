package com.lying.pvz.common.level.entity.plant.base;

import com.lying.pvz.api.entity.IAlmanacEntry;
import com.lying.pvz.api.entity.ability.ICanAttract;
import com.lying.pvz.api.entity.ability.ICanBeAttracted;
import com.lying.pvz.common.level.entity.ai.goal.misc.PlantAttractGoal;
import com.lying.pvz.common.level.entity.plant.PlantEntity;
import com.lying.pvz.utils.enums.PAZAlmanacs;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

/**
 * 防御型植物基类（如坚果墙、南瓜）。实现 {@link ICanAttract} 标记接口，
 * 吸引逻辑通过自身 public 方法 {@link #canAttract} / {@link #attract} 暴露给
 * {@link PlantAttractGoal}，由其每 {@code 20} tick 在 {@link #getAttractRange()}
 * 范围内吸附周围僵尸。
 *
 * <p>吸引判定 {@link #canAttract(LivingEntity)}：目标需接受吸引
 * （{@link ICanBeAttracted#canBeAttractedBy(ICanAttract)}）且处于视线内。
 * 执行 {@link #attract(LivingEntity)}：普通 Mob 直接把仇恨设为自身，
 * 实现了 {@link ICanBeAttracted} 的实体则回调其 {@code attractBy}。
 *
 * <p>超级模式：进入时把内层防御生命提升到 {@link #getSuperLife()}（见
 * {@link #onSuperStart(boolean)}），持续 20 tick。
 *
 * <p>图鉴额外展示护甲与护甲韧性（{@link #getArmor()} / {@link #getArmorToughness()}）。
 */
public abstract class PlantDefenderEntity extends PlantEntity implements ICanAttract {
    public PlantDefenderEntity(EntityType<? extends PlantEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new PlantAttractGoal(this, this, 20));
    }

    @Override
    public void addAlmanacEntries(List<Pair<IAlmanacEntry, Number>> list) {
        super.addAlmanacEntries(list);
        list.addAll(Arrays.asList(
                Pair.of(PAZAlmanacs.ARMOR, this.getArmor()),
                Pair.of(PAZAlmanacs.ARMOR_TOUGHNESS, this.getArmorToughness())
        ));
    }

    /**
     * 新架构：覆写 {@link #onSuperStart(boolean)}（{@code startSuperMode} 已委托到此处）。
     * 进入 super 时把内层防御生命提升到 {@link #getSuperLife()}。
     */
    @Override
    public void onSuperStart(boolean first) {
        super.onSuperStart(first);
        this.setInnerDefenceLife(this.getSuperLife());
    }

    /**
     * 判断能否吸引 {@code entity}：目标须接受吸引（{@link ICanBeAttracted}），
     * 且与自身有视线（{@code hasLineOfSight}）。
     */
    @Override
    public boolean canAttract(LivingEntity entity) {
        if (entity instanceof ICanBeAttracted attracted && !attracted.canBeAttractedBy(this)) {
            return false;
        }
        return this.getSensing().hasLineOfSight(entity);
    }

    /**
     * 执行吸引：普通 {@link Mob} 且其当前目标不是可被吸引实体时，把仇恨设为自身；
     * 实现了 {@link ICanBeAttracted} 的实体则回调其 {@code attractBy}。
     */
    @Override
    public void attract(LivingEntity target) {
        if (target instanceof Mob mob && !(mob.getTarget() instanceof ICanBeAttracted)) {
            mob.setTarget(this);
        }
        if (target instanceof ICanBeAttracted attracted) {
            attracted.attractBy(this);
        }
    }

    @Override
    public float getAttractRange() {
        return 2.5F;
    }

    @Override
    public int getSuperTimeLength() {
        return 20;
    }

    /**
     * 超级模式下的内层防御生命值。子类覆写返回具体数值。
     */
    public abstract float getSuperLife();
}