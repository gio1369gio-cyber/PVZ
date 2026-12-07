package com.lying.pvz.api.entity.ability;

import java.util.Optional;
import java.util.UUID;

/**
 * 拥有者信息。由 {@code IPAZEntity} 继承，{@code AbstractOwnerEntity} / 掉落物等也实现。
 *
 * <p>调用方常用它做队伍归属（{@code EntityUtil#getEntityTeam}）与权限判定；
 * 弹药侧用 {@code setOwnerUUID(...)} 记录发射者。
 */
public interface IHasOwner {

    /**
     * 拥有者的 UUID；无主（如自然环境生成的僵尸）时返回 {@link Optional#empty()}。
     */
    Optional<UUID> getOwnerUUID();
}