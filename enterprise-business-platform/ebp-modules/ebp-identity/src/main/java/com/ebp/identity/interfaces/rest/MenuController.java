package com.ebp.identity.interfaces.rest;

import com.ebp.common.api.Result;
import com.ebp.common.context.UserContext;
import com.ebp.identity.application.service.MenuQueryApplicationService;
import com.ebp.identity.interfaces.vo.MenuVO;
import com.ebp.kernel.security.PermissionCodes;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/identity/menus")
@RequiredArgsConstructor
public class MenuController {

    private final MenuQueryApplicationService menuQueryApplicationService;

    /**
     * 当前用户可见菜单树，用于前端注册动态路由。登录即可访问。
     */
    @GetMapping("/mine")
    public Result<List<MenuVO>> mine() {
        return Result.success(menuQueryApplicationService.currentUserMenus(UserContext.getUserId()));
    }

    /**
     * 全部菜单树，供菜单管理页使用。
     */
    @GetMapping
    @PreAuthorize("hasAuthority('" + PermissionCodes.MENU_LIST + "')")
    public Result<List<MenuVO>> tree() {
        return Result.success(menuQueryApplicationService.fullTree());
    }
}
