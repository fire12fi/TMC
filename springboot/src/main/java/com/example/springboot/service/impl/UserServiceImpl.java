package com.example.springboot.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.UserMapper;
import com.example.springboot.service.IUserService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private UserMapper userMapper;

    // BCrypt 加密器
    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public boolean save(User entity) {
        String email = entity.getEmail();
        String phone = entity.getPhone();
        
        if (StrUtil.isNotBlank(email) && !isValidEmail(email)) {
            throw new ServiceException("邮箱格式不正确");
        }
        
        if (StrUtil.isNotBlank(phone) && !isValidPhone(phone)) {
            throw new ServiceException("手机号格式不正确");
        }
        
        if (StrUtil.isBlank(entity.getName())) {
            entity.setName(entity.getUsername());
        }
        // 默认密码 123 → 加密存储
        if (StrUtil.isBlank(entity.getPassword())) {
            entity.setPassword(passwordEncoder.encode("123"));
        } else {
            // 用户自己设置的密码 → 一律加密
            entity.setPassword(passwordEncoder.encode(entity.getPassword()));
        }
        if (StrUtil.isBlank(entity.getRole())) {
            entity.setRole("USER");
        }
        return super.save(entity);
    }
    
    @Override
    public boolean updateById(User entity) {
        String email = entity.getEmail();
        String phone = entity.getPhone();
        
        if (StrUtil.isNotBlank(email) && !isValidEmail(email)) {
            throw new ServiceException("邮箱格式不正确");
        }
        
        if (StrUtil.isNotBlank(phone) && !isValidPhone(phone)) {
            throw new ServiceException("手机号格式不正确");
        }
        
        return super.updateById(entity);
    }

    public User selectByUsername(String username,String role) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        queryWrapper.eq("role", role);
        return getOne(queryWrapper);
    }

    // 登录：BCrypt 验证密码
    public User login(User user) {
        User dbUser = selectByUsername(user.getUsername(),user.getRole());
        if (dbUser == null) {
            throw new ServiceException("用户名或密码错误");
        }
        // BCrypt 验证密码
        if (!passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            throw new ServiceException("用户名或密码错误");
        }
        String token = TokenUtils.createToken(dbUser.getId().toString(), dbUser.getPassword());
        dbUser.setToken(token);
        return dbUser;
    }

    // 注册：密码加密
    public User register(User user) {
        String username = user.getUsername();
        String password = user.getPassword();
        String email = user.getEmail();
        String phone = user.getPhone();
        
        if (StrUtil.isBlank(username) || username.length() < 6) {
            throw new ServiceException("账号长度不能小于6位");
        }
        
        if (StrUtil.isBlank(password) || password.length() < 6) {
            throw new ServiceException("密码长度不能小于6位");
        }
        
        if (!isValidPassword(password)) {
            throw new ServiceException("密码必须包含数字和英文");
        }
        
        if (StrUtil.isNotBlank(email) && !isValidEmail(email)) {
            throw new ServiceException("邮箱格式不正确");
        }
        
        if (StrUtil.isNotBlank(phone) && !isValidPhone(phone)) {
            throw new ServiceException("手机号格式不正确");
        }
        
        User dbUser = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername,user.getUsername()));
        if (dbUser != null) {
            throw new ServiceException("用户名已存在");
        }
        user.setName(user.getUsername());
        // 注册密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userMapper.insert(user);
        return user;
    }
    //密码必须包含数字和英文
    private boolean isValidPassword(String password) {
        boolean hasDigit = false;
        boolean hasLetter = false;
        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                hasDigit = true;
            } else if (Character.isLetter(c)) {
                hasLetter = true;
            }
            if (hasDigit && hasLetter) {
                return true;
            }
        }
        return false;
    }
    
    private boolean isValidEmail(String email) {
        return email.contains("@");
    }
    
    private boolean isValidPhone(String phone) {
        return phone.matches("^1\\d{10}$");
    }

    // 忘记密码：验证手机号，重置密码
    public void resetPassword(User user) {
        User dbUser = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername,user.getUsername()));
        if (dbUser == null) {
            throw new ServiceException("用户不存在");
        }
        if (!user.getPhone().equals(dbUser.getPhone())) {
            throw new ServiceException("验证错误");
        }
        // 重置为 123，加密存储
        dbUser.setPassword(passwordEncoder.encode("123"));
        updateById(dbUser);
    }
    // 修改密码：验证原始密码，修改密码
    @Override
    public void updatePassword(User user) {
        if (user == null || user.getId() == null) {
            throw new ServiceException("用户信息错误");
        }

        if (StrUtil.isBlank(user.getPassword())) {
            throw new ServiceException("原密码不能为空");
        }

        if (StrUtil.isBlank(user.getNewPassword()) || user.getNewPassword().length() < 6) {
            throw new ServiceException("新密码长度不能小于6位");
        }

        if (!isValidPassword(user.getNewPassword())) {
            throw new ServiceException("新密码必须包含数字和英文");
        }
        //更新操作优先使用【从数据库查出来的实体 dbUser】，不要直接使用前端传入的实体
        User dbUser = userMapper.selectById(user.getId());
        if (dbUser == null) {
            throw new ServiceException("用户不存在");
        }

        if (!passwordEncoder.matches(user.getPassword(), dbUser.getPassword())) {
            throw new ServiceException("原始密码错误");
        }

        //只更新密码，其他字段不变
        String encode = passwordEncoder.encode(user.getNewPassword());
        LambdaUpdateWrapper<User> userLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        userLambdaUpdateWrapper.eq(User::getId, dbUser.getId())
                        .set(User::getPassword, encode);
        int i = userMapper.update(null, userLambdaUpdateWrapper);
        if (i < 1) {
            throw new ServiceException("修改密码失败");
        }


    }
}