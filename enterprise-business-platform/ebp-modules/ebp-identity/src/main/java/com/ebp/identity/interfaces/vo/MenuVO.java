package com.ebp.identity.interfaces.vo;

import com.ebp.identity.domain.model.Menu;
import java.util.List;

/**
 * 菜单树节点，供前端注册动态路由。
 */
public record MenuVO(String id, String menuCode, String menuName, Integer menuType, String path,
                     String component, String icon, String permissionCode, Integer sortNo,
                     Boolean keepAlive, List<MenuVO> children) {

    public static MenuVO from(Menu menu) {
        return new MenuVO(
                menu.getId() == null ? null : String.valueOf(menu.getId()),
                menu.getMenuCode(),
                menu.getMenuName(),
                menu.getMenuType(),
                menu.getPath(),
                menu.getComponent(),
                menu.getIcon(),
                menu.getPermissionCode(),
                menu.getSortNo(),
                menu.getKeepAlive() != null && menu.getKeepAlive() == 1,
                menu.getChildren() == null ? List.of()
                        : menu.getChildren().stream().map(MenuVO::from).toList());
    }
}
