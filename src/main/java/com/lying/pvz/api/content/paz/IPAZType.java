package com.lying.pvz.api.content.paz;

import com.lying.pvz.api.content.IEssenceType;
import com.lying.pvz.api.content.IPVZType;
import com.lying.pvz.api.content.IRankType;
import com.lying.pvz.api.content.skill.ICoolDown;
import com.lying.pvz.api.content.skill.ISkillType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Optional;
import java.util.Set;

/**
 * 植物与僵尸的共同类型元数据。
 *
 * <p>由 {@code PlantTypeBuilder} / {@code ZombieTypeBuilder} 构建，实例通过 NeoForge
 * 注册表持有，{@code PVZAPI.lookup()} 按 {@link #getID()} 查询。渲染相关数据
 * （模型 / 贴图 / 缩放）不在本接口；由客户端 {@code IClientPAZInfo} 按同一 ID 提供。
 */
public interface IPAZType extends IPVZType {

    /**
     * 基础阳光消耗。卡片实际消耗还受 {@code LESS_SUN} 与技能
     * {@code getExtraSun()} 影响，见 {@code AbstractCardItem#getBasisSunCost(...)}。
     */
    int getSunCost();

    /**
     * 解锁该类型所需的玩家等级（图鉴解锁、卡片使用检查）。
     */
    int getRequiredLevel();

    /**
     * 击杀该类型实体时玩家获得的 TREE_XP 数量。
     */
    int getXpPoint();

    /**
     * 卡片冷却定义；实际 tick 由 {@code getCD(fastCdLevel)} 计算。
     */
    ICoolDown getCoolDown();

    /** 卡片稀有度等级，决定权重、收益、附魔点数等。 */
    IRankType getRank();

    /** 关联的精华类型，用于祭坛合成与辐射转化。 */
    IEssenceType getEssence();

    /**
     * 该类型可携带的技能集合。
     *
     * <p>内置实现（{@code PazInfoBase}）首次调用时解析 Supplier 列表并缓存为
     * 不可变 {@code LinkedHashSet}，因此应在注册完成后调用；
     * 这里只描述"可携带哪些技能"，具体等级保存在卡片 / 实体 / 弹药的
     * {@code SkillLevels} 中。
     */
    Set<ISkillType> getSkills();

    /** 分类显示名，由图鉴 / 搜索界面使用。 */
    String getCategoryName();

    /**
     * 图鉴搜索列表中的排序索引。{@code SearchOption#get(...)} 直接以它为下标，
     * 因此必须是有效索引（构建时按注册顺序分配）。
     */
    int getSortPriority();

    /** 类型绑定的战利品表键；未配置时为空。 */
    Optional<ResourceKey<LootTable>> getLootTable();

    /** 对应的实体类型；未配置时为空。 */
    Optional<EntityType<? extends Mob>> getEntityType();

    /** 召唤卡物品；未配置时为空（如图鉴条目没有对应卡片）。 */
    Optional<Item> getSummonCard();

    /** 体验卡物品；未配置时为空。 */
    Optional<Item> getEnjoyCard();
}