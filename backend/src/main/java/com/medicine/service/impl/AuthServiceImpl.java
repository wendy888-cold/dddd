package com.medicine.service.impl;

import com.medicine.dto.LoginDTO;
import com.medicine.entity.SysLoginLog;
import com.medicine.entity.SysMenu;
import com.medicine.entity.SysUser;
import com.medicine.mapper.SysLoginLogMapper;
import com.medicine.mapper.SysMenuMapper;
import com.medicine.mapper.SysUserMapper;
import com.medicine.service.AuthService;
import com.medicine.utils.JwtUtil;
import com.medicine.utils.SecurityUtil;
import com.medicine.vo.LoginVO;
import com.medicine.vo.MenuVO;
import com.medicine.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 认证服务实现
 */
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysMenuMapper menuMapper;

    @Autowired
    private SysLoginLogMapper loginLogMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private HttpServletRequest request;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        SysUser user = userMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, loginDTO.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );

        SysLoginLog loginLog = new SysLoginLog();
        loginLog.setUsername(loginDTO.getUsername());
        loginLog.setIpAddress(getIpAddress());
        loginLog.setLoginTime(LocalDateTime.now());

        if (user == null || !SecurityUtil.matches(loginDTO.getPassword(), user.getPassword())) {
            loginLog.setStatus(0);
            loginLog.setMessage("用户名或密码错误");
            loginLogMapper.insert(loginLog);
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            loginLog.setStatus(0);
            loginLog.setMessage("账号已被禁用");
            loginLogMapper.insert(loginLog);
            throw new RuntimeException("账号已被禁用");
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 获取用户菜单
        List<SysMenu> menus = menuMapper.selectMenusByRoleId(user.getRoleId());
        List<MenuVO> menuVOs = buildMenuTree(menus);

        // 构建用户信息
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);

        // 记录登录日志
        loginLog.setUserId(user.getId());
        loginLog.setStatus(1);
        loginLog.setMessage("登录成功");
        loginLogMapper.insert(loginLog);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        loginVO.setUserInfo(userVO);
        loginVO.setMenus(menuVOs);

        return loginVO;
    }

    @Override
    public void logout() {
        // 可以在这里实现Token黑名单等逻辑
    }

    private List<MenuVO> buildMenuTree(List<SysMenu> menus) {
        return menus.stream()
                .filter(menu -> menu.getParentId() == 0)
                .map(menu -> {
                    MenuVO menuVO = new MenuVO();
                    BeanUtils.copyProperties(menu, menuVO);
                    menuVO.setChildren(getChildren(menu.getId(), menus));
                    return menuVO;
                })
                .collect(Collectors.toList());
    }

    private List<MenuVO> getChildren(Long parentId, List<SysMenu> menus) {
        return menus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .map(menu -> {
                    MenuVO menuVO = new MenuVO();
                    BeanUtils.copyProperties(menu, menuVO);
                    menuVO.setChildren(getChildren(menu.getId(), menus));
                    return menuVO;
                })
                .collect(Collectors.toList());
    }

    private String getIpAddress() {
        String ip = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            int index = ip.indexOf(',');
            if (index != -1) {
                return ip.substring(0, index);
            } else {
                return ip;
            }
        }
        ip = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}


