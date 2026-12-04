package com.ebp.platform.interfaces.rest;

import com.ebp.common.api.Result;
import com.ebp.kernel.security.PermissionCodes;
import com.ebp.platform.application.service.DictQueryApplicationService;
import com.ebp.platform.interfaces.vo.DictVO;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/api/platform/dicts")
@RestController
public class DictController {

    private final DictQueryApplicationService dictQueryApplicationService;

    public DictController(DictQueryApplicationService dictQueryApplicationService) {
        this.dictQueryApplicationService = dictQueryApplicationService;
    }

    /**
     * 批量查询字典，登录即可访问。
     * <p>示例：{@code GET /api/platform/dicts?codes=tenant_status,iam_user_status}</p>
     */
    @GetMapping
    public Result<List<DictVO>> findByCodes(@RequestParam(required = false) String codes) {
        return Result.success(dictQueryApplicationService.findByCodes(
                DictQueryApplicationService.parseCodes(codes)));
    }

    /**
     * 字典类型列表，供字典管理页使用。
     */
    @GetMapping("/types")
    @PreAuthorize("hasAuthority('" + PermissionCodes.DICT_LIST + "')")
    public Result<List<DictTypeVO>> types() {
        return Result.success(dictQueryApplicationService.listTypes().stream()
                .map(type -> new DictTypeVO(String.valueOf(type.getId()), type.getDictCode(),
                        type.getDictName(), type.getRemark()))
                .toList());
    }

    /**
     * 字典类型视图。
     */
    public record DictTypeVO(String id, String dictCode, String dictName, String remark) {
    }
}
