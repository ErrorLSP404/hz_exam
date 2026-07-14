package net.huizhu.exam.controller.paper.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.controller.base.dto.BaseResponse;
import net.huizhu.exam.core.entity.HzPaperQu;

import java.util.List;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PaperResponse extends BaseResponse {

    /**
     * 单选题集合
     */
    private  List<HzPaperQu> radioList;

    /**
     * 多选题集合
     */
    private  List<HzPaperQu> multiList;

    /**
     * 判断题集合
     */
    private  List<HzPaperQu> judgeList;

}
