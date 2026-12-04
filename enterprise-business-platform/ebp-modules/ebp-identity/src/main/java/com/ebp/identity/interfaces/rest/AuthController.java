package com.ebp.identity.interfaces.rest;

import com.ebp.common.api.Result;
import com.ebp.common.context.UserContext;
import com.ebp.identity.application.service.AuthApplicationService;
import com.ebp.identity.interfaces.dto.LoginDTO;
import com.ebp.identity.interfaces.dto.LogoutDTO;
import com.ebp.identity.interfaces.dto.RefreshTokenDTO;
import com.ebp.identity.interfaces.vo.CurrentUserVO;
import com.ebp.identity.interfaces.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/identity/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthApplicationService authApplicationService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(authApplicationService.login(dto));
    }

    @PostMapping("/refresh")
    public Result<LoginVO> refresh(@Valid @RequestBody RefreshTokenDTO dto) {
        return Result.success(authApplicationService.refresh(dto));
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestBody(required = false) LogoutDTO dto,
                               @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
                               String authorization) {
        String refreshToken = dto == null ? null : dto.getRefreshToken();
        authApplicationService.logout(trimBearer(authorization), refreshToken);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<CurrentUserVO> currentUser() {
        return Result.success(authApplicationService.currentUser(UserContext.getUserId()));
    }

    private String trimBearer(String authorization) {
        if (authorization == null || !authorization.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return authorization.substring(BEARER_PREFIX.length()).trim();
    }
}
