package com.ebp.identity.domain.repository;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.identity.domain.model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUsername(String username);

    Optional<User> findById(Long id);

    PageResult<User> page(PageQuery query, String keyword);

    boolean existsByUsername(String username, Long excludeId);

    User save(User user);

    void update(User user);

    void delete(Long id);

    void updatePassword(Long userId, String passwordHash);

    List<String> findPermissionCodes(Long userId);

    List<String> findRoleCodes(Long userId);

    List<String> findRoleNames(Long userId);

    List<Long> findRoleIds(Long userId);

    void replaceRoles(Long userId, List<Long> roleIds);

    void recordLogin(Long userId);
}
