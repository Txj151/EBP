package com.ebp.infrastructure.mybatis;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.ebp.common.context.TenantContext;
import java.util.Locale;
import java.util.Set;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;

public class EbpTenantLineHandler implements TenantLineHandler {

    private final Set<String> ignoredTables;

    public EbpTenantLineHandler(Set<String> ignoredTables) {
        this.ignoredTables = Set.copyOf(ignoredTables);
    }

    @Override
    public Expression getTenantId() {
        return new LongValue(TenantContext.getTenantId());
    }

    @Override
    public boolean ignoreTable(String tableName) {
        return ignoredTables.contains(tableName.toLowerCase(Locale.ROOT));
    }
}
