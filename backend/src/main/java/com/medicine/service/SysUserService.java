package com.medicine.service;

import com.medicine.common.PageResult;
import com.medicine.entity.SysUser;
import com.medicine.vo.UserVO;

/**
 * 用户服务接口
 */
public interface SysUserService {
    PageResult<UserVO> getUserList(Integer page, Integer size, String username, String realName);
    UserVO getUserById(Long id);
    void saveUser(SysUser user);
    void updateUser(SysUser user);
    void deleteUser(Long id);
    void resetPassword(Long id, String newPassword);
}

