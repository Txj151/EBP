package com.ebp.infrastructure.mybatis;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TenantLineHandlerConfig {

    @Bean
    public EbpTenantLineHandler ebpTenantLineHandler(
            @Value("${ebp.tenant.ignore-tables:sys_dict_type,sys_dict_item}") String ignoreTables) {
        Set<String> tables = Arrays.stream(ignoreTables.split(","))
                .map(String::trim)
                .filter(table -> !table.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        return new EbpTenantLineHandler(tables);
    }
}
