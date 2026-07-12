package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("reading_material")
public class ReadingMaterial {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String content;
    private LocalDateTime createdAt;
}
