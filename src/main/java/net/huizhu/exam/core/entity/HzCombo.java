package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
* <p>
    * 
    * </p>
*
* @author huizhu
* @since 2021-08-30
*/
    @Data
        @EqualsAndHashCode(callSuper = false)
    @Accessors(chain = true)
    public class HzCombo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
            /**
            * 套餐名称
            */
    private String name;

            /**
            * 人数
            */
    private Integer userCount;

            /**
            * 套餐时长（单位 ：月）
            */
    private Integer duration;

            /**
            * 套餐类型 0.包月 1.包季 2.半年 3.一年
            */
    private Integer type;

            /**
            * 应付金额
            */
    private BigDecimal pricePayable;

            /**
            * 实付金额
            */
    private BigDecimal pricePaid;

            /**
            * 创建时间
            */
    private LocalDateTime gmtCreate;

            /**
            * 修改时间
            */
    private LocalDateTime gmtModified;

            /**
            * 后台备注
            */
    private String remark;


}
