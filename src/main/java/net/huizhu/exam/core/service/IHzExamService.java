package net.huizhu.exam.core.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.service.IService;
import net.huizhu.exam.controller.exam.assist.ItemConfigAssist;
import net.huizhu.exam.core.entity.HzExam;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author lsp
 * @since 2021-08-06
 */
public interface IHzExamService extends IService<HzExam> {

    public Boolean create(Long userId,HzExam hzExam,List<String> authvalues,List<ItemConfigAssist> itemConfigAssistList);


    public Boolean update(HzExam hzExam,HzExam oldexam,List<String> authvalues,List<ItemConfigAssist> itemConfigAssistList);

    public Boolean delete(HzExam hzExam);

    public IPage<HzExam> getExamPage(IPage<HzExam> page, @Param(Constants.WRAPPER) Wrapper<HzExam> queryWrapper);


    public List<HzExam> getExamBygroupId(String groupid);


    public Boolean changeGruop(Long userId,Long oldGroupId, Long newGroupId);
}
