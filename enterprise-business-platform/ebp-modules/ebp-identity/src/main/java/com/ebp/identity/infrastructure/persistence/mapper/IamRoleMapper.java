package com.ebp.identity.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebp.identity.infrastructure.persistence.entity.IamRoleEntity;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface IamRoleMapper extends BaseMapper<IamRoleEntity> {

    @Select("""
            SELECT permission_code
            FROM ebp_identity.iam_role_permission
            WHERE role_id = #{roleId} AND deleted = 0
            """)
    List<String> selectPermissionCodes(@Param("roleId") Long roleId);

    @Delete("""
            UPDATE ebp_identity.iam_role_permission
            SET deleted = 1, updated_at = CURRENT_TIMESTAMP(3)
            WHERE role_id = #{roleId} AND deleted = 0
            """)
    int softDeletePermissions(@Param("roleId") Long roleId);

    /**
     * 批量插入角色权限。主键由调用方按起始 ID 连续分配，避免逐条往返。
     */
    @Insert("""
            <script>
            INSERT INTO ebp_identity.iam_role_permission
                (id, tenant_id, role_id, permission_code, created_by, updated_by)
            VALUES
            <foreach collection="permissionCodes" item="code" index="index" separator=",">
                (#{startId} + #{index}, 0, #{roleId}, #{code}, 0, 0)
            </foreach>
            </script>
            """)
    int insertPermissions(@Param("roleId") Long roleId,
            @Param("permissionCodes") List<String> permissionCodes,
            @Param("startId") Long startId);
}
