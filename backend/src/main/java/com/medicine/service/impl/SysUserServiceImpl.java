package com.medicine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medicine.common.PageResult;
import com.medicine.entity.SysRole;
import com.medicine.entity.SysUser;
import com.medicine.mapper.SysRoleMapper;
import com.medicine.mapper.SysUserMapper;
import com.medicine.service.SysUserService;
import com.medicine.utils.SecurityUtil;
import com.medicine.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Override
    public PageResult<UserVO> getUserList(Integer page, Integer size, String username, String realName) {
        Page<SysUser> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (StringUtils.hasText(realName)) {
            wrapper.like(SysUser::getRealName, realName);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> userPage = userMapper.selectPage(pageParam, wrapper);
        List<UserVO> userVOs = userPage.getRecords().stream().map(user -> {
            UserVO userVO = new UserVO();
            BeanUtils.copyProperties(user, userVO);
            SysRole role = roleMapper.selectById(user.getRoleId());
            if (role != null) {
                userVO.setRoleName(role.getRoleName());
                userVO.setRoleCode(role.getRoleCode());
            }
            return userVO;
        }).collect(Collectors.toList());

        return new PageResult<>(userPage.getTotal(), userVOs);
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        SysRole role = roleMapper.selectById(user.getRoleId());
        if (role != null) {
            userVO.setRoleName(role.getRoleName());
            userVO.setRoleCode(role.getRoleCode());
        }
        return userVO;
    }

    @Override
    public void saveUser(SysUser user) {
        // 检查用户名是否已存在
        SysUser existUser = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, user.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 加密密码
        user.setPassword(SecurityUtil.encodePassword(user.getPassword()));
        userMapper.insert(user);
    }

    @Override
    public void updateUser(SysUser user) {
        SysUser existUser = userMapper.selectById(user.getId());
        if (existUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // 如果修改了用户名，检查是否重复
        if (!existUser.getUsername().equals(user.getUsername())) {
            SysUser checkUser = userMapper.selectOne(
                    new LambdaQueryWrapper<SysUser>()
                            .eq(SysUser::getUsername, user.getUsername())
                            .eq(SysUser::getDeleted, 0)
            );
            if (checkUser != null) {
                throw new RuntimeException("用户名已存在");
            }
        }

        // 如果密码不为空，则加密更新
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(SecurityUtil.encodePassword(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }

        userMapper.updateById(user);
    }

    @Override
    public void deleteUser(Long id) {
        userMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(SecurityUtil.encodePassword(newPassword));
        userMapper.updateById(user);
    }
}


