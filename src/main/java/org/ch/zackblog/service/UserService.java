package org.ch.zackblog.service;

import org.ch.zackblog.dto.LoginDTO;
import org.ch.zackblog.dto.RegisterDTO;
import org.ch.zackblog.dto.UpdateUserDTO;
import org.ch.zackblog.vo.LoginVO;
import org.ch.zackblog.vo.UserVO;

public interface UserService {
    //  用户注册
    void register(RegisterDTO dto);
    //  用户登录
    LoginVO login(LoginDTO dto);
    //  查询个人资料
    UserVO getUserInfo(Long userId);
    //  更新个人资料
    void updateUserInfo(Long userId, UpdateUserDTO dto);
}
