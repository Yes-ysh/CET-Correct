package com.cet.correct.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.io.Serializable;

@Data
@TableName("paper_question")
public class PaperQuestion implements Serializable {
    private Long paperId;
    private Long questionId;
    private Integer sortOrder;
}
