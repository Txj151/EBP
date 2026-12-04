package com.ebp.identity.domain.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Menu {

    private Long id;
    private Long parentId;
    private String menuCode;
    private String menuName;
    private Integer menuType;
    private String path;
    private String component;
    private String icon;
    private String permissionCode;
    private Integer sortNo;
    private Integer visible;
    private Integer keepAlive;
    private List<Menu> children = new ArrayList<>();

    /**
     * 目录节点：没有组件，由前端 RouteGroup 承载子路由。
     */
    public boolean isDirectory() {
        return menuType != null && menuType == 1;
    }

    /**
     * 按钮节点不参与路由注册。
     */
    public boolean isButton() {
        return menuType != null && menuType == 3;
    }
}
