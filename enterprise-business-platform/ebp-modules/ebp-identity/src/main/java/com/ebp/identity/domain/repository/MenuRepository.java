package com.ebp.identity.domain.repository;

import com.ebp.identity.domain.model.Menu;
import java.util.List;
import java.util.Optional;

public interface MenuRepository {

    /**
     * 查询指定用户可见的菜单（含目录，已过滤无权限项）。
     */
    List<Menu> findVisibleByUser(Long userId, boolean platformAdmin);

    /**
     * 查询全部菜单，用于菜单管理。
     */
    List<Menu> findAll();

    Optional<Menu> findById(Long id);

    Menu save(Menu menu);

    void update(Menu menu);

    void delete(Long id);
}
