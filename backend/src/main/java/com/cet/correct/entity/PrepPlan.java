package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("prep_plan")
public class PrepPlan {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String examType;
    private Integer userTarget;
    private LocalDate examTime;
}
