package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("correction_detail")
public class CorrectionDetail {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userAnswerId;
    private String errorMarks;
    private String dimensions;
    private String suggestions;
    private String correctedContent;
    private String levelMark;
    private String correctionType;
    private String inputType;
    private LocalDateTime createdAt;
}
