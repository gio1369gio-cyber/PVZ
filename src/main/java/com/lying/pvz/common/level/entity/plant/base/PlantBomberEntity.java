package com.lying.pvz.common.level.entity.plant.base;

import com.lying.pvz.api.entity.IAlmanacEntry;
import com.lying.pvz.common.level.entity.plant.PlantEntity;
import com.lying.pvz.utils.enums.PAZAlmanacs;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.List;

/**
 * 一次性炸弹类植物基类。
 *
 * <p>生命周期由 {@link #normalPlantTick()} 驱动：服务端 {@code attackTime} 每 tick 递增，
 * 超过 {@link #getReadyTime()} 时 {@link #startBomb(boolean)} 引爆并 {@code discard}；
 * 客户端在 {@code readyTime - 1} 帧触发一次本地表现（粒子 / 音效），提前一帧以对齐
 * 服务端爆炸时刻。
 *
 * <p>没有超级模式：不覆写 {@code getSuperTimeLength()}，由 {@link PlantEntity} 默认 0，
 * {@code ICanSuperMode#canStartSuperMode()} 自然返回 false。
 *
 * <p>爆炸期间免疫伤害：{@link #isPlantImmuneTo(DamageSource)} 在超级免疫之外，
 * 只要 {@link #canNormalUpdate()} 仍成立（未冻结 / 未黄油 / 未睡眠）即免疫，
 * 使炸弹在蓄力期间不会被提前摧毁。
 */
public abstract class PlantBomberEntity extends PlantEntity {

    /**
     * 是否在 {@link #addAlmanacEntries(List)} 中追加爆炸伤害 / 范围图鉴条目。
     */
    protected boolean hasBombAlmanacs = true;

    public PlantBomberEntity(EntityType<? extends PlantEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void normalPlantTick() {
        super.normalPlantTick();
        final int time = this.getAttackTime();
        if (this.level().isClientSide()) {
            if (time == this.getReadyTime() - 1) {
                this.startBomb(false);
            }
        } else {
            if (time > this.getReadyTime()) {
                this.startBomb(true);
                this.discard();
            }
            this.setAttackTime(time + 1);
        }
    }

    @Override
    public void addAlmanacEntries(List<Pair<IAlmanacEntry, Number>> list) {
        super.addAlmanacEntries(list);
        if (this.hasBombAlmanacs) {
            list.addAll(Arrays.asList(
                    Pair.of(PAZAlmanacs.EXPLODE_DAMAGE, this.getExplodeDamage()),
                    Pair.of(PAZAlmanacs.EXPLODE_RANGE, this.getExplodeRange())
            ));
        }
    }

    /**
     * 引爆伤害（图鉴展示用）。默认 0，子类覆写返回实际数值。
     */
    public float getExplodeDamage() {
        return 0;
    }

    /**
     * 爆炸范围（图鉴展示用）。默认 0，子类覆写返回实际数值。
     */
    public float getExplodeRange() {
        return 0;
    }

    /**
     * 执行爆炸。
     *
     * @param server {@code true} 表示服务端真实爆炸（造成伤害、破坏方块）；
     *               {@code false} 表示客户端仅播放表现特效（粒子 / 音效），不结算伤害
     */
    protected abstract void startBomb(boolean server);

    public abstract int getReadyTime();

    @Override
    public boolean isPlantImmuneTo(DamageSource source) {
        return super.isPlantImmuneTo(source) || this.canNormalUpdate();
    }

    @Override
    public int getSuperTimeLength() {
        return 0;
    }

}