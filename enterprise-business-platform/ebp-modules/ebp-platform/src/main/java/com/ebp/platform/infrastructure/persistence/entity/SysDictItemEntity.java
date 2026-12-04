package com.ebp.platform.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ebp.common.persistence.BaseEntity;
import java.io.Serial;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName(value = "sys_dict_item", schema = "ebp_platform")
public class SysDictItemEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private String dictCode;

    private String itemValue;

    private String itemLabel;

    private Integer sortNo;
}
