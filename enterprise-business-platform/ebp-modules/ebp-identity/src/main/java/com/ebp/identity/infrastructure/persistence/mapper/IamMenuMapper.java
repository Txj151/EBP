package com.ebp.identity.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ebp.identity.infrastructure.persistence.entity.IamMenuEntity;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface IamMenuMapper extends BaseMapper<IamMenuEntity> {

    /**
     * 查询用户可见菜单：拥有对应权限码，或权限码为空（纯目录）。
     * 平台管理员由上层直接返回全部菜单，不走此查询。
     */
    @Select("""
            SELECT DISTINCT m.*
            FROM ebp_identity.iam_menu m
            WHERE m.deleted = 0
              AND m.visible = 1
              AND (
                    m.permission_code = ''
                    OR m.permission_code IN (
                        SELECT rp.permission_code
                        FROM ebp_identity.iam_user_role ur
                        JOIN ebp_identity.iam_role_permission rp ON rp.role_id = ur.role_id
                        WHERE ur.user_id = #{userId}
                          AND ur.deleted = 0
                          AND rp.deleted = 0
                    )
                  )
            ORDER BY m.sort_no, m.id
            """)
    List<IamMenuEntity> selectByUser(@Param("userId") Long userId);
}
