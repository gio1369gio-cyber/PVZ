package com.lying.pvz.api.invasion;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * 刷怪条目配置，即入侵类型数据包中 {@code spawns} 数组的一个元素。
 *
 * <p>实现为 {@code common.invasion.type.SpawnType} record，Codec 字段名为
 * {@code entity_type} / {@code nbt} / {@code spawn_weight} / {@code invasion_level} /
 * {@code placement}。
 */
public interface ISpawnType {

    /**
     * 要生成的实体类型。
     */
    EntityType<?> getEntityType();

    /**
     * 生成时附加的 NBT。实现构造时会复制一份，但本方法返回内部引用，
     * 调用方不应修改。
     */
    CompoundTag getNbt();

    /**
     * 抽取权重，越大越常被选中；数据包缺省值 100。
     *
     * <p>仅当 {@link #getInvasionLevel()} 不高于「玩家树等级 + 30」的条目才参与抽取。
     */
    int getWeight();

    /**
     * 该条目的基准等级。只有不高于「玩家树等级 + 30」时才参与抽取；
     * 入侵类型未显式配置 {@code require_level} 时，取所有条目本值的最小值作为默认值。
     */
    int getInvasionLevel();

    /**
     * 生成位置要求的地形类型。
     */
    PlaceType getPlaceType();

    /**
     * 检查候选位置是否满足该地形类型。所有类型都要求目标位置可见天空；
     * 具体差异见 {@link PlaceType} 各常量说明。
     *
     * @param level 服务端世界
     * @param pos   候选生成位置
     */
    boolean checkPos(Level level, BlockPos pos);

    /**
     * 生成位置类型。
     *
     * <p><b>持久化警告</b>：本枚举通过 {@link #getSerializedName()} 序列化，
     * 字符串名即持久化标识。<b>已有名字不得更改</b>，新增只能追加。
     */
    enum PlaceType implements StringRepresentable {

        /** 下方为实心且无流体，且露天。 */
        LAND("land"),
        /** 下方有流体，且露天。 */
        WATER("water"),
        /** 下方为雪 / 雪块，且露天。 */
        SNOW("snow"),
        /** 仅要求露天。 */
        SKY("sky"),
        /** 同 {@link #LAND} 或 {@link #SNOW}，且露天（数据包默认值）。 */
        SNOW_LAND("snow_land");

        public static final Codec<PlaceType> CODEC = StringRepresentable.fromEnum(PlaceType::values);

        private final String name;

        PlaceType(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
