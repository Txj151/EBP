package com.ebp.identity.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebp.identity.infrastructure.persistence.entity.IamUserEntity;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface IamUserMapper extends BaseMapper<IamUserEntity> {

    @Select("""
            SELECT DISTINCT r.role_code
            FROM ebp_identity.iam_user_role ur
            JOIN ebp_identity.iam_role r ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND ur.deleted = 0
              AND r.deleted = 0
              AND r.status = 1
            """)
    List<String> selectRoleCodes(@Param("userId") Long userId);

    @Select("""
            SELECT DISTINCT r.role_name
            FROM ebp_identity.iam_user_role ur
            JOIN ebp_identity.iam_role r ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND ur.deleted = 0
              AND r.deleted = 0
            """)
    List<String> selectRoleNames(@Param("userId") Long userId);

    @Select("""
            SELECT DISTINCT r.id
            FROM ebp_identity.iam_user_role ur
            JOIN ebp_identity.iam_role r ON r.id = ur.role_id
            WHERE ur.user_id = #{userId}
              AND ur.deleted = 0
              AND r.deleted = 0
            """)
    List<Long> selectRoleIds(@Param("userId") Long userId);

    @Select("""
            SELECT DISTINCT rp.permission_code
            FROM ebp_identity.iam_user_role ur
            JOIN ebp_identity.iam_role_permission rp ON rp.role_id = ur.role_id
            JOIN ebp_identity.iam_permission p ON p.permission_code = rp.permission_code
            WHERE ur.user_id = #{userId}
              AND ur.deleted = 0
              AND rp.deleted = 0
              AND p.deleted = 0
            """)
    List<String> selectPermissionCodes(@Param("userId") Long userId);

    @Update("UPDATE ebp_identity.iam_user SET last_login_at = CURRENT_TIMESTAMP(3) WHERE id = #{userId}")
    int updateLastLoginAt(@Param("userId") Long userId);

    @Update("""
            UPDATE ebp_identity.iam_user
            SET password_hash = #{passwordHash}, updated_at = CURRENT_TIMESTAMP(3)
            WHERE id = #{userId} AND deleted = 0
            """)
    int updatePassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);

    @Delete("""
            UPDATE ebp_identity.iam_user_role
            SET deleted = 1, updated_at = CURRENT_TIMESTAMP(3)
            WHERE user_id = #{userId} AND deleted = 0
            """)
    int softDeleteRoles(@Param("userId") Long userId);

    @Insert("""
            <script>
            INSERT INTO ebp_identity.iam_user_role (id, tenant_id, user_id, role_id, created_by, updated_by)
            VALUES
            <foreach collection="roleIds" item="roleId" index="index" separator=",">
                (#{startId} + #{index}, 0, #{userId}, #{roleId}, 0, 0)
            </foreach>
            </script>
            """)
    int insertRoles(@Param("userId") Long userId, @Param("roleIds") List<Long> roleIds,
            @Param("startId") Long startId);
}
