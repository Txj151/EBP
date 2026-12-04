package com.ebp.platform.interfaces.vo;

import java.util.List;

/**
 * 字典查询结果。
 *
 * @param dictCode 字典编码
 * @param items    字典项
 * @param version  版本标识，取该字典最近更新时间，用于前端缓存失效
 */
public record DictVO(String dictCode, List<DictItemVO> items, String version) {

    public record DictItemVO(String value, String label, Integer sortNo) {
    }
}
