package com.medicine.service;

import com.medicine.dto.LoginDTO;
import com.medicine.vo.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {
    LoginVO login(LoginDTO loginDTO);
    void logout();
}


