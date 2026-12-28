package org.ch.zackblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import org.ch.zackblog.dto.LoginDTO;
import org.ch.zackblog.dto.UpdateUserDTO;
import org.ch.zackblog.entity.User;
import lombok.RequiredArgsConstructor;
import org.ch.zackblog.dto.RegisterDTO;
import org.ch.zackblog.mapper.UserMapper;
import org.ch.zackblog.security.JwtUtil;
import org.ch.zackblog.service.UserService;
import org.ch.zackblog.vo.LoginVO;
import org.ch.zackblog.vo.UserVO;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;



import java.nio.charset.StandardCharsets;



@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    private final JwtUtil jwtUtil;

    //  用户注册
    @Override
    public void register(RegisterDTO dto) {
        // 1. 检查用户名是否已存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,"用户名已存在");
        }
        // 2.校验BCrypt支持的密码字节长度
        if (dto.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"密码长度不能超过72个字符");
        }

        // 3. 创建用户对象
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        // 4. 使用BCrypt加密密码
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        // 5. 保存用户
        try {
            userMapper.insert(user);
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,"用户名已存在");
        }
    }

    //  用户登录
    @Override
    public LoginVO login(LoginDTO dto) {
        // 1. 根据用户名查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
        );
        // 2. 校验用户是否存在
        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,"用户名或密码错误");
        }
        // 3. 校验密码
        if (!passwordEncoder.matches(
                dto.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,"用户名或密码错误");
        }
        // 4. 生成JWT令牌
        String token = jwtUtil.generateToken(
                user.getId().toString());
        // 5. 返回登录信息
        return new LoginVO(
                user.getId(),
                user.getUsername(),
                user.getNickname(),
                user.getAvatar(),
                token
        );
    }

    //  查询个人资料
    @Override
    public UserVO getUserInfo(Long userId) {

        // 1. 根据用户ID查询用户
        User user = userMapper.selectById(userId);
        // 2. 校验用户是否存在
        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "用户不存在");
        }
        // 3. 返回用户信息,将User转化为UserVO
        UserVO userVO = new UserVO();

        BeanUtils.copyProperties(user, userVO);

        // 4.返回个人资料
        return userVO;
    }

    //  更新个人资料
    @Override
    public void updateUserInfo(Long userId, UpdateUserDTO dto) {

        // 1.根据用户ID更新指定字段
        int rows= userMapper.update(
                null,
                new LambdaUpdateWrapper<User>()
                        .eq(User::getId, userId)
                        .set(User::getNickname, dto.getNickname())
                        .set(User::getAvatar, dto.getAvatar())
                        .set(User::getEmail, dto.getEmail())
                        .set(User::getBio, dto.getBio())
        );

        // 2. 校验更新是否成功判断用户是否存在
        if (rows == 0&&userMapper.selectById(userId)==null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "用户不存在");
        }
    }


}
