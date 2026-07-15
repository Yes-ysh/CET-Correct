package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("cloze_option_group")
public class ClozeOptionGroup {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String options;
}
