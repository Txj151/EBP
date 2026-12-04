package com.ebp.identity.application.service;

import com.ebp.identity.domain.model.Menu;
import com.ebp.identity.domain.repository.MenuRepository;
import com.ebp.identity.domain.service.MenuTreeAssembler;
import com.ebp.identity.interfaces.vo.MenuVO;
import com.ebp.kernel.security.AuthUser;
import com.ebp.kernel.security.AuthenticationQueryService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 菜单查询用例：登录后下发给前端注册动态路由。
 */
@Service
@RequiredArgsConstructor
public class MenuQueryApplicationService {

    private final MenuRepository menuRepository;
    private final AuthenticationQueryService authenticationQueryService;

    /**
     * 查询当前用户可见菜单树。
     * <p>平台管理员返回全部菜单；普通用户只返回有权限的菜单与目录。</p>
     * <p>按钮节点在路由树中移除，但仍会通过权限码参与按钮级控制。</p>
     */
    @Transactional(readOnly = true)
    public List<MenuVO> currentUserMenus(long userId) {
        boolean platformAdmin = authenticationQueryService.loadForAuthentication(userId)
                .map(AuthUser::isPlatformAdmin)
                .orElse(false);

        List<Menu> visible = menuRepository.findVisibleByUser(userId, platformAdmin).stream()
                .filter(menu -> !menu.isButton())
                .toList();

        List<Menu> tree = MenuTreeAssembler.build(visible);
        MenuTreeAssembler.stripButtons(tree);
        return tree.stream().map(MenuVO::from).toList();
    }

    /**
     * 菜单管理页使用的完整树，包含按钮节点。
     */
    @Transactional(readOnly = true)
    public List<MenuVO> fullTree() {
        return MenuTreeAssembler.build(menuRepository.findAll()).stream()
                .map(MenuVO::from)
                .toList();
    }
}
