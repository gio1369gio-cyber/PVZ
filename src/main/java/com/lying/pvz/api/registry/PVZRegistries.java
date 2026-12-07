package com.lying.pvz.api.registry;

import com.lying.pvz.PvZMod;
import com.lying.pvz.api.content.IEssenceType;
import com.lying.pvz.api.content.IRankType;
import com.lying.pvz.api.content.paz.IPlantType;
import com.lying.pvz.api.content.paz.IZombieType;
import com.lying.pvz.api.content.skill.ICoolDown;
import com.lying.pvz.api.content.skill.ISkillType;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * PVZ 提供的所有自定义 {@link Registry} 键。
 *
 * <p>附属模组通过 {@link PVZRegistration} 工厂方法创建
 * {@link net.neoforged.neoforge.registries.DeferredRegister}，再 {@code register(bus)} 完成注册。
 *
 * <p>本类常量是 {@link ResourceKey}，可直接用于
 * {@code level.registryAccess().registryOrThrow(key)} 等查询。
 *
 * <p><b>生命周期</b>：registry 由主模组 {@code PVZRegistryBootstrap} 在 mod 构造器内、
 * {@code NewRegistryEvent} 触发之前通过 {@code makeRegistry} 创建（一次性）；
 * 之后 {@code NewRegistryEvent} 把它们挂到 root registry，{@code RegisterEvent}
 * 填入 deferred 条目，此时本类的 key 才能用于查询。
 *
 * <p>六个 key 的命名空间固定为 {@link #NAMESPACE}（即 {@code PvZMod.MOD_ID}），
 * 路径分别为 {@code plant_type / zombie_type / skill / cool_down / rank / essence}。
 */
public final class PVZRegistries {

    /** 所有 PVZ registry 的命名空间（等于主模组 modid）。 */
    public static final String NAMESPACE = PvZMod.MOD_ID;

    public static final ResourceKey<Registry<IPlantType>>  PLANT     = key("plant_type");
    public static final ResourceKey<Registry<IZombieType>> ZOMBIE    = key("zombie_type");
    public static final ResourceKey<Registry<ISkillType>>  SKILL     = key("skill");
    public static final ResourceKey<Registry<ICoolDown>>   COOL_DOWN = key("cool_down");
    public static final ResourceKey<Registry<IRankType>>   RANK      = key("rank");
    public static final ResourceKey<Registry<IEssenceType>> ESSENCE  = key("essence");

    private PVZRegistries() {
    }

    private static <T> ResourceKey<Registry<T>> key(String path) {
        return ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(NAMESPACE, path));
    }
}