package com.ebp.identity.application.service;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.common.exception.BusinessException;
import com.ebp.identity.domain.model.User;
import com.ebp.identity.domain.repository.UserRepository;
import com.ebp.identity.interfaces.dto.ResetPasswordDTO;
import com.ebp.identity.interfaces.dto.UserSaveDTO;
import com.ebp.identity.interfaces.vo.UserVO;
import com.ebp.kernel.security.PasswordEncoder;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserApplicationService {

    private static final int STATUS_ENABLED = 1;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public PageResult<UserVO> page(PageQuery query, String keyword) {
        PageResult<User> page = userRepository.page(query, keyword);
        List<UserVO> list = page.list().stream().map(this::toVO).toList();
        return new PageResult<>(list, page.total(), page.pageNum(), page.pageSize());
    }

    @Transactional(readOnly = true)
    public UserVO detail(Long id) {
        return toVO(requireUser(id));
    }

    @Transactional
    public Long create(UserSaveDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername(), null)) {
            throw new BusinessException("账号已存在");
        }
        if (!StringUtils.hasText(dto.getPassword())) {
            throw new BusinessException("创建用户必须设置初始密码");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setDisplayName(defaultIfBlank(dto.getDisplayName(), dto.getUsername()));
        user.setMobile(defaultIfBlank(dto.getMobile(), ""));
        user.setEmail(defaultIfBlank(dto.getEmail(), ""));
        user.setStatus(dto.getStatus() == null ? STATUS_ENABLED : dto.getStatus());
        User saved = userRepository.save(user);
        userRepository.replaceRoles(saved.getId(), dto.getRoleIds());
        return saved.getId();
    }

    @Transactional
    public void update(Long id, UserSaveDTO dto) {
        User user = requireUser(id);
        if (userRepository.existsByUsername(dto.getUsername(), id)) {
            throw new BusinessException("账号已存在");
        }
        user.setUsername(dto.getUsername());
        user.setDisplayName(defaultIfBlank(dto.getDisplayName(), dto.getUsername()));
        user.setMobile(defaultIfBlank(dto.getMobile(), ""));
        user.setEmail(defaultIfBlank(dto.getEmail(), ""));
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        userRepository.update(user);
        if (dto.getRoleIds() != null) {
            userRepository.replaceRoles(id, dto.getRoleIds());
        }
    }

    @Transactional
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != STATUS_ENABLED)) {
            throw new BusinessException("状态值不合法");
        }
        User user = requireUser(id);
        user.setStatus(status);
        userRepository.update(user);
    }

    @Transactional
    public void resetPassword(Long id, ResetPasswordDTO dto) {
        requireUser(id);
        userRepository.updatePassword(id, passwordEncoder.encode(dto.getNewPassword()));
    }

    @Transactional
    public void assignRoles(Long id, List<Long> roleIds) {
        requireUser(id);
        userRepository.replaceRoles(id, roleIds == null ? List.of() : roleIds);
    }

    @Transactional
    public void delete(Long id) {
        User user = requireUser(id);
        if ("admin".equals(user.getUsername())) {
            throw new BusinessException("内置管理员账号不允许删除");
        }
        userRepository.delete(id);
    }

    private User requireUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    private String defaultIfBlank(String value, String fallback) {
        return StringUtils.hasText(value) ? value : fallback;
    }

    private UserVO toVO(User user) {
        return new UserVO(
                user.getId() == null ? null : String.valueOf(user.getId()),
                user.getUsername(),
                user.getDisplayName(),
                user.getMobile(),
                user.getEmail(),
                user.getStatus(),
                user.getLastLoginAt() == null ? null : user.getLastLoginAt().toString(),
                userRepository.findRoleCodes(user.getId()),
                userRepository.findRoleNames(user.getId()));
    }
}
