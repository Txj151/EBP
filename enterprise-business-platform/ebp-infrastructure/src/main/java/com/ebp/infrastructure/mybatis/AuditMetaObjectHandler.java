package com.ebp.infrastructure.mybatis;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.ebp.common.context.TenantContext;
import com.ebp.common.context.UserContext;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

@Component
public class AuditMetaObjectHandler implements MetaObjectHandler {

    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        fillIfNull(metaObject, "tenantId", TenantContext.getTenantId());
        fillIfNull(metaObject, "version", 0);
        fillIfNull(metaObject, "deleted", 0);
        fillIfNull(metaObject, "createdBy", UserContext.getUserId());
        fillIfNull(metaObject, "createdAt", now);
        fillIfNull(metaObject, "updatedBy", UserContext.getUserId());
        fillIfNull(metaObject, "updatedAt", now);
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        fillField(metaObject, "updatedBy", UserContext.getUserId());
        fillField(metaObject, "updatedAt", LocalDateTime.now(ZoneOffset.UTC));
    }

    private void fillIfNull(MetaObject metaObject, String fieldName, Object value) {
        if (metaObject.hasSetter(fieldName) && getFieldValByName(fieldName, metaObject) == null) {
            fillField(metaObject, fieldName, value);
        }
    }

    private void fillField(MetaObject metaObject, String fieldName, Object value) {
        if (metaObject.hasSetter(fieldName)) {
            setFieldValByName(fieldName, value, metaObject);
        }
    }
}
