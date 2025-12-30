package com.medicine.vo;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * 登录响应VO
 */
@Data
public class LoginVO implements Serializable {
    private static final long serialVersionUID = 1L;

    private String token;
    private UserVO userInfo;
    private List<MenuVO> menus;
}


