package net.huizhu.exam.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
* <p>
    * 
    * </p>
*
* @author huizhu
* @since 2021-08-27
*/
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class InstitutionLog implements Serializable {

private static final long serialVersionUID = 1L;


        @TableId(value = "id", type = IdType.AUTO)
        private Long id;

        /**
        * 机构名称
        */
        private String institutionName;

        /**
        * 机构简要
        */
        private String description;

        /**
        * 营业执照
        */
        private String imageUrl;

        /**
        * 负责人名称
        */
        private String principalName;

        /**
        * 负责人名称
        */
        private String principalMobile;

        /**
        * 创建时间
        */
        private LocalDateTime gmtCreate;

        /**
        * 修改时间
        */
        private LocalDateTime gmtModified;

        /**
        * 机构码
        */
        private String institutionId;

        /**
         * 机构地址
         */
        private String address;

        /**
         * 审核状态 1.审核中 2.已审核
         */
        private Integer status;

        /**
         * 是否通过 1.已通过 2.未通过
         */
        private Integer pass;
}
