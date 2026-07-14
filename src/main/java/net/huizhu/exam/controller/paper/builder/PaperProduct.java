package net.huizhu.exam.controller.paper.builder;


import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import net.huizhu.exam.core.entity.HzPaperQu;

import java.util.List;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PaperProduct {

    private List<HzPaperQu> radioList;

    private List<HzPaperQu> multiList;

    private List<HzPaperQu> judgeList;

}
