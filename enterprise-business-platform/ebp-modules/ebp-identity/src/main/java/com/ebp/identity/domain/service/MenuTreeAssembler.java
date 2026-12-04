package com.ebp.identity.domain.service;

import com.ebp.identity.domain.model.Menu;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 菜单树装配。
 * <p>纯计算，不涉及持久化与权限判断，便于单独测试。</p>
 */
public final class MenuTreeAssembler {

    private MenuTreeAssembler() {
    }

    /**
     * 扁平列表转树。父节点缺失的子节点会被提升为顶级，避免菜单丢失。
     */
    public static List<Menu> build(List<Menu> flat) {
        Map<Long, Menu> byId = new LinkedHashMap<>();
        for (Menu menu : flat) {
            menu.setChildren(new ArrayList<>());
            byId.put(menu.getId(), menu);
        }

        List<Menu> roots = new ArrayList<>();
        for (Menu menu : flat) {
            Long parentId = menu.getParentId();
            Menu parent = parentId == null || parentId == 0 ? null : byId.get(parentId);
            if (parent == null) {
                roots.add(menu);
            } else {
                parent.getChildren().add(menu);
            }
        }
        return roots;
    }

    /**
     * 移除按钮节点：按钮只用于权限控制，不参与路由注册。
     */
    public static void stripButtons(List<Menu> menus) {
        for (Menu menu : menus) {
            menu.getChildren().removeIf(Menu::isButton);
            stripButtons(menu.getChildren());
        }
    }
}
