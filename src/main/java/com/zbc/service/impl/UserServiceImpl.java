package com.zbc.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zbc.constants.UserConstant;
import com.zbc.enums.ErrorCodeEnum;
import com.zbc.enums.UserRoleEnum;
import com.zbc.exception.BusinessException;
import com.zbc.mapper.UserMapper;
import com.zbc.model.entity.User;
import com.zbc.model.user.request.UserLoginRequest;
import com.zbc.model.user.request.UserRegisterRequest;
import com.zbc.model.vo.UserVO;
import com.zbc.service.UserService;
import com.zbc.utils.ThrowUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.servlet.http.HttpServletRequest;


@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 用户注册
     *
     * @param request 用户注册请求
     * @return 注册成功用户 id
     */
    @Override
    public long userRegister(UserRegisterRequest request) {
        // 1. 参数校验
        String userAccount = request.getUserAccount();
        String userPassword = request.getUserPassword();
        String checkPassword = request.getCheckPassword();
        if (StrUtil.hasBlank(userAccount, userPassword, checkPassword)) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "参数为空");
        }
        // 2. 账户长度至少 6 位
        if (userAccount.length() < 6) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "用户账号至少 6 位");
        }
        // 3. 密码与确认密码长度至少 8 位
        if (userPassword.length() < 8 || checkPassword.length() < 8) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "密码长度至少 8 位");
        }
        // 4. 确认密码与密码要一致
        if (!StrUtil.equals(userPassword, checkPassword)) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "密码不一致");
        }
        // 5. 账户不能重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_account", userAccount);
        boolean exists = this.getBaseMapper().exists(queryWrapper);
        ThrowUtils.throwIf(exists, ErrorCodeEnum.OPERATION_ERROR, "用户已存在");
        // 6. 密码加密
        String encryptPassword = this.encryptPassword(userPassword);
        // 7. 插入数据库(赋默认值)
        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        user.setUsername(String.valueOf(RandomUtil.randomChinese()));
        user.setUserAvatar("https://img.shetu66.com/2023/04/25/1682391068745168.png");
        user.setUserRole(UserRoleEnum.USER.getValue());
        boolean result = this.save(user);
        ThrowUtils.throwIf(!result, ErrorCodeEnum.OPERATION_ERROR);
        return user.getId();
    }

    /**
     * 密码加密
     *
     * @param password 密码
     * @return 加密后的密码
     */
    @Override
    public String encryptPassword(String password) {
        if (StrUtil.isBlank(password)) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "密码不能为空");
        }
        return DigestUtils.md5DigestAsHex((UserConstant.SALT + password).getBytes());
    }

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @param request      保存用户登录信息
     * @return 用户信息
     */
    @Override
    public UserVO userLogin(UserLoginRequest loginRequest, HttpServletRequest request) {
        // 1. 参数校验
        String userAccount = loginRequest.getUserAccount();
        String userPassword = loginRequest.getUserPassword();
        if (StrUtil.hasBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "参数为空");
        }
        ThrowUtils.throwIf(userAccount.length() < 6, ErrorCodeEnum.PARAMS_ERROR, "用户账号至少 6 位");
        ThrowUtils.throwIf(userPassword.length() < 8, ErrorCodeEnum.PARAMS_ERROR, "密码长度至少 8 位");
        // 2. 查询训用户是否存在
        String encryptPassword = this.encryptPassword(userPassword);
        User user = this.lambdaQuery()
                .eq(User::getUserAccount, userAccount)
                .eq(User::getUserPassword, encryptPassword)
                .one();
        ThrowUtils.throwIf(user == null, ErrorCodeEnum.OPERATION_ERROR, "用户不存在");
        // 3. 保存用户的登录信息到 session
        request.getSession().setAttribute(UserConstant.USER_LOGIN_STATE, user);
        // 4. 返回用户信息
        return UserVO.objToVo(user);
    }

    /**
     * 获取当前登录用户
     *
     * @param request 用户登录信息
     * @return 当前登录用户
     */
    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 1. 判断用户是否登录
        User loginUser = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        ThrowUtils.throwIf(ObjUtil.isNull(loginUser), ErrorCodeEnum.NOT_LOGIN_ERROR);
        // 2. 返回用户信息
        return loginUser;
    }

    /**
     * 用户注销
     *
     * @param request 用户登录信息
     */
    @Override
    public void logout(HttpServletRequest request) {
        // 1. 判断用户是否登录
        User loginUser = (User) request.getSession().getAttribute(UserConstant.USER_LOGIN_STATE);
        ThrowUtils.throwIf(ObjUtil.isNull(loginUser), ErrorCodeEnum.NOT_LOGIN_ERROR);
        // 2. 移除用户登录信息
        request.getSession().removeAttribute(UserConstant.USER_LOGIN_STATE);
    }

    /**
     * 判断是否为管理员
     *
     * @param loginUser 当前登录用户
     * @return 是否为管理员
     */
    @Override
    public boolean isAdmin(User loginUser) {
        ThrowUtils.throwIf(ObjUtil.isNull(loginUser), ErrorCodeEnum.NOT_LOGIN_ERROR, "用户未登录");
        return UserRoleEnum.ADMIN.getValue().equals(loginUser.getUserRole());
    }



}





