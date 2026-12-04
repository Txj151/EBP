package com.ebp.identity.domain.repository;

import com.ebp.common.api.PageQuery;
import com.ebp.common.api.PageResult;
import com.ebp.identity.domain.model.Role;
import java.util.List;
import java.util.Optional;

public interface RoleRepository {

    PageResult<Role> page(PageQuery query, String keyword);

    Optional<Role> findById(Long id);

    List<Role> findAllEnabled();

    boolean existsByCode(String roleCode, Long excludeId);

    Role save(Role role);

    void update(Role role);

    void delete(Long id);

    List<String> findPermissionCodes(Long roleId);

    void replacePermissions(Long roleId, List<String> permissionCodes);
}
