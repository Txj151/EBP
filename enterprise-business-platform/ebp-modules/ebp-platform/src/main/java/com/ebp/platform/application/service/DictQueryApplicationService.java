package com.ebp.platform.application.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ebp.platform.infrastructure.persistence.entity.SysDictItemEntity;
import com.ebp.platform.infrastructure.persistence.entity.SysDictTypeEntity;
import com.ebp.platform.infrastructure.persistence.mapper.SysDictItemMapper;
import com.ebp.platform.infrastructure.persistence.mapper.SysDictTypeMapper;
import com.ebp.platform.interfaces.vo.DictVO;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 字典查询用例。
 * <p>批量查询一次取多个字典，避免前端按字典逐个请求。</p>
 * <p>字典属于平台级数据（{@code tenant_id = 0}），已列入租户拦截白名单。</p>
 */
@Service
public class DictQueryApplicationService {

    private final SysDictTypeMapper dictTypeMapper;
    private final SysDictItemMapper dictItemMapper;

    public DictQueryApplicationService(SysDictTypeMapper dictTypeMapper,
            SysDictItemMapper dictItemMapper) {
        this.dictTypeMapper = dictTypeMapper;
        this.dictItemMapper = dictItemMapper;
    }

    /**
     * 按编码批量查询字典。
     *
     * @param codes 字典编码集合；为空时返回空列表
     */
    @Transactional(readOnly = true)
    public List<DictVO> findByCodes(Set<String> codes) {
        if (codes == null || codes.isEmpty()) {
            return List.of();
        }
        List<SysDictItemEntity> items = dictItemMapper.selectList(
                new LambdaQueryWrapper<SysDictItemEntity>()
                        .in(SysDictItemEntity::getDictCode, codes)
                        .orderByAsc(SysDictItemEntity::getDictCode)
                        .orderByAsc(SysDictItemEntity::getSortNo));

        Map<String, List<DictVO.DictItemVO>> grouped = new LinkedHashMap<>();
        Map<String, Instant> versions = new LinkedHashMap<>();
        for (SysDictItemEntity item : items) {
            grouped.computeIfAbsent(item.getDictCode(), key -> new ArrayList<>())
                    .add(new DictVO.DictItemVO(item.getItemValue(), item.getItemLabel(),
                            item.getSortNo()));
            Instant updatedAt = item.getUpdatedAt() == null
                    ? Instant.EPOCH
                    : item.getUpdatedAt().toInstant(java.time.ZoneOffset.UTC);
            versions.merge(item.getDictCode(), updatedAt, (left, right) ->
                    left.isAfter(right) ? left : right);
        }

        return grouped.entrySet().stream()
                .map(entry -> new DictVO(entry.getKey(), entry.getValue(),
                        String.valueOf(versions.get(entry.getKey()).toEpochMilli())))
                .toList();
    }

    /**
     * 查询全部字典类型，供字典管理页使用。
     */
    @Transactional(readOnly = true)
    public List<SysDictTypeEntity> listTypes() {
        return dictTypeMapper.selectList(new LambdaQueryWrapper<SysDictTypeEntity>()
                .orderByAsc(SysDictTypeEntity::getDictCode));
    }

    /**
     * 解析逗号分隔的字典编码，忽略空项。
     */
    public static Set<String> parseCodes(String rawCodes) {
        if (!StringUtils.hasText(rawCodes)) {
            return Set.of();
        }
        return java.util.Arrays.stream(rawCodes.split(","))
                .map(String::trim)
                .filter(code -> !code.isEmpty())
                .collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
    }
}
