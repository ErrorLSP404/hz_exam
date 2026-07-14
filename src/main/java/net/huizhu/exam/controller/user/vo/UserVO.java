package net.huizhu.exam.controller.user.vo;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserVO {

    private Long userId;

    private String idcard;

    private String userName;

    private String password;

    private Long groupId;

    private String groupName;

    private String mobile;

    private Integer status;

    private String institutionName;

    private String statusName;


}
