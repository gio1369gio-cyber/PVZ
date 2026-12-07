package com.lying.pvz.api.lookup;

import com.lying.pvz.api.content.IEssenceType;
import com.lying.pvz.api.content.IRankType;
import com.lying.pvz.api.content.paz.IPAZType;
import com.lying.pvz.api.content.paz.IPlantType;
import com.lying.pvz.api.content.paz.IZombieType;
import com.lying.pvz.api.content.skill.ICoolDown;
import com.lying.pvz.api.content.skill.ISkillType;
import net.minecraft.resources.Identifier;

import java.util.Collection;
import java.util.Optional;

/**
 * PVZ 自定义注册表的只读查询视图。
 *
 * <p>实现为 {@code PVZLookupImpl}，由 {@code PVZAPI.bootstrapLookup(...)} 在
 * {@code FMLCommonSetupEvent} 阶段注入；过早调用 {@code PVZAPI.lookup()} 会因未
 * bootstrap 而抛异常。注册表本体由主模组在 {@code NewRegistryEvent} 前经
 * {@code makeRegistry} 创建，条目在 {@code RegisterEvent} 填入。
 *
 * <p><b>返回值语义</b>：集合返回值为不可变列表，每次调用新建一份
 * （实现里逐条复制后用 {@code Collections.unmodifiableList} 包装），修改返回值
 * 不影响注册表；单条查询返回 {@link Optional}，未注册时为空。
 *
 * <p><b>实现细节</b>：{@code Registry} 引用首次访问时从 {@code BuiltInRegistries.REGISTRY}
 * 按 {@code PVZRegistries} 的 key 惰性取得，并缓存在实例的
 * {@code ConcurrentHashMap} 中（非每次调用都查 root registry）；集合本身不缓存。
 *
 * <p>调用方包括数据生成器（配方/标签）、卡片技能结算、图鉴与词条查询等。
 */
public interface IPVZLookup {

    /* ---- PAZ 相关 ---- */

    /**
     * 按 id 在植物表与僵尸表中依次查找；两边都没有才返回 {@link Optional#empty()}。
     * 实现不是查单一注册表，而是先 {@link #plant} 再 {@link #zombie}。
     */
    Optional<IPAZType> paz(Identifier id);

    /** 按 id 查植物类型；id 是 {@code PVZRegistries.PLANT} 中的资源键。 */
    Optional<IPlantType> plant(Identifier id);

    /** 按 id 查僵尸类型；id 是 {@code PVZRegistries.ZOMBIE} 中的资源键。 */
    Optional<IZombieType> zombie(Identifier id);

    /** 植物表 + 僵尸表的合并列表（先植物后僵尸），每次调用新建。 */
    Collection<IPAZType> pazs();

    /** 全部植物类型，每次调用新建不可变列表。 */
    Collection<IPlantType> plants();

    /** 全部僵尸类型，每次调用新建不可变列表。 */
    Collection<IZombieType> zombies();

    /* ---- 技能 / 冷却 / 等级 / 精华 ---- */

    /** 按 id 查技能类型（{@code PVZRegistries.SKILL}）。 */
    Optional<ISkillType> skill(Identifier id);

    /** 按 id 查冷却类型（{@code PVZRegistries.COOL_DOWN}）。 */
    Optional<ICoolDown> coolDown(Identifier id);

    /** 按 id 查稀有度类型（{@code PVZRegistries.RANK}）。 */
    Optional<IRankType> rank(Identifier id);

    /** 按 id 查精华类型（{@code PVZRegistries.ESSENCE}）。 */
    Optional<IEssenceType> essence(Identifier id);

    /** 全部技能类型，每次调用新建不可变列表。 */
    Collection<ISkillType> skills();

    /** 全部冷却类型，每次调用新建不可变列表。 */
    Collection<ICoolDown> coolDowns();

    /** 全部稀有度类型，每次调用新建不可变列表。 */
    Collection<IRankType> ranks();

    /** 全部精华类型，每次调用新建不可变列表。 */
    Collection<IEssenceType> essences();
}