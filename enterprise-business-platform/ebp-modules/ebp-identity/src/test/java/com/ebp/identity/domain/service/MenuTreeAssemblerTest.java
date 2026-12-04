package com.ebp.identity.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.ebp.identity.domain.model.Menu;
import java.util.List;
import org.junit.jupiter.api.Test;

class MenuTreeAssemblerTest {

    @Test
    void buildsNestedTree() {
        Menu root = menu(1L, 0L, 1, "root");
        Menu child = menu(2L, 1L, 2, "child");
        Menu grandChild = menu(3L, 2L, 2, "grand");

        List<Menu> tree = MenuTreeAssembler.build(List.of(root, child, grandChild));

        assertEquals(1, tree.size());
        assertEquals(1, tree.get(0).getChildren().size());
        assertEquals(1, tree.get(0).getChildren().get(0).getChildren().size());
    }

    @Test
    void orphanNodeBecomesRoot() {
        // 父节点不在列表中时提升为顶级，避免菜单丢失
        Menu orphan = menu(2L, 999L, 2, "orphan");

        List<Menu> tree = MenuTreeAssembler.build(List.of(orphan));

        assertEquals(1, tree.size());
        assertEquals("orphan", tree.get(0).getMenuName());
    }

    @Test
    void stripsButtonNodes() {
        Menu root = menu(1L, 0L, 1, "root");
        Menu page = menu(2L, 1L, 2, "page");
        Menu button = menu(3L, 2L, 3, "button");
        MenuTreeAssembler.build(List.of(root, page, button));

        MenuTreeAssembler.stripButtons(List.of(root));

        assertEquals(1, root.getChildren().size());
        assertTrue(page.getChildren().isEmpty());
    }

    @Test
    void emptyInputYieldsEmptyTree() {
        assertTrue(MenuTreeAssembler.build(List.of()).isEmpty());
    }

    private Menu menu(Long id, Long parentId, int type, String name) {
        Menu menu = new Menu();
        menu.setId(id);
        menu.setParentId(parentId);
        menu.setMenuType(type);
        menu.setMenuName(name);
        menu.setMenuCode(name);
        return menu;
    }
}
