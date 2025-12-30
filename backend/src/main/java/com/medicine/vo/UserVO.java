package com.medicine.vo;

import lombok.Data;
import java.io.Serializable;

/**
 * 用户视图对象
 */
@Data
public class UserVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private String avatar;
    private Long roleId;
    private String roleName;
    private String roleCode;
    private Integer status;
}


