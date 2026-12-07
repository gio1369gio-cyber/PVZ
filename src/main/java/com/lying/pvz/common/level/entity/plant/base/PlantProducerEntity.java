package com.lying.pvz.common.level.entity.plant.base;

import com.lying.pvz.api.entity.IAlmanacEntry;
import com.lying.pvz.common.level.entity.drop.SunEntity;
import com.lying.pvz.common.level.entity.plant.PlantEntity;
import com.lying.pvz.utils.EntityUtil;
import com.lying.pvz.utils.enums.PAZAlmanacs;
import com.mojang.datafixers.util.Pair;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

/**
 * 生产型植物基类（阳光、金币等）。
 *
 * <p>复用 {@code attackTime} 作为生产倒计时：构造时初始化为 {@code 200}，
 * 由内部 AI {@link ProducerGenGoal} 每 tick 递减，归零时调用 {@link #genSomething()}
 * 产出并重置为 {@link #getGenCD()}。
 *
 * <p>超级模式：不走常规倒计时，而是在 {@code getSuperTime()} 归 1 时触发一次
 * {@link #genSuper()}（见 {@link ProducerGenGoal#tick()}），随后自然退出超级状态。
 *
 * <p>是否处于生产动画由 {@link #isPlantInGen()} 判断：常规生产倒计时末尾
 * （{@code attackTime <= 10}）或超级模式末尾（{@code superTime < 10}）。
 */
public abstract class PlantProducerEntity extends PlantEntity {
    public PlantProducerEntity(EntityType<? extends PlantEntity> type, Level worldIn) {
        super(type, worldIn);
        this.setAttackTime(200);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new ProducerGenGoal(this));
    }

    @Override
    public void addAlmanacEntries(List<Pair<IAlmanacEntry, Number>> list) {
        super.addAlmanacEntries(list);
        list.addAll(Arrays.asList(Pair.of(PAZAlmanacs.GEN_CD, this.getGenCD())));
    }

    /**
     * 生成 {@code num} 份阳光（每份 {@code num / cnt}），并在实体位置播放拾取音效。
     */
    protected void genSun(int num, int cnt) {
        SunEntity.spawnSunsByAmount(this.level(), this.blockPosition(), num, num / cnt, 2);
        EntityUtil.playSound(this, SoundEvents.EXPERIENCE_ORB_PICKUP);
    }

    /**
     * 常规生产回调。由 {@link ProducerGenGoal} 在倒计时归零时调用。
     */
    protected abstract void genSomething();

    /**
     * 超级模式生产回调。由 {@link ProducerGenGoal} 在超级模式结束时调用一次。
     */
    protected abstract void genSuper();

    /**
     * 生产冷却（tick）。
     */
    public abstract int getGenCD();

    /**
     * 生产动画时长（tick）。默认 20，用于动画 / 音效同步。
     */
    public int getAnimGenCD() {
        return 20;
    }

    @Override
    public int getSuperTimeLength() {
        return 30;
    }

    /**
     * 是否处于生产动画阶段：常规生产倒计时末尾（{@code attackTime <= 10}），
     * 或超级模式末尾（{@code superTime < 10}）。
     */
    public boolean isPlantInGen() {
        return this.getAttackTime() <= 10
                || (this.isPlantInSuperMode() && this.getSuperTime() < 10);
    }

    /**
     * 生产型植物的核心 AI：驱动生产倒计时与超级模式产出。
     *
     * <p>每 tick 逻辑——非超级模式：{@code attackTime} 递减，归零时 {@link #genSomething()}
     * 并重置为 {@link #getGenCD()}；超级模式：在 {@code getSuperTime() == 1} 时触发一次
     * {@link #genSuper()}。{@link #canNormalUpdate()} 不成立（冻结 / 黄油 / 睡眠）时跳过。
     */
    static class ProducerGenGoal extends Goal {

        private final PlantProducerEntity producer;

        public ProducerGenGoal(PlantProducerEntity entity) {
            this.producer = entity;
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return true;
        }

        @Override
        public void stop() {
        }

        @Override
        public void tick() {
            if (!this.producer.canNormalUpdate()) {
                return;
            }
            if (this.producer.isPlantInSuperMode()) {
                if (this.producer.getSuperTime() == 1) {
                    this.producer.genSuper();
                }
                return;
            }
            final int time = this.producer.getAttackTime();
            if (time <= 1) {
                this.producer.genSomething();
                this.producer.setAttackTime(this.producer.getGenCD());
            } else {
                this.producer.setAttackTime(Math.max(0, time - 1));
            }
        }
    }
}