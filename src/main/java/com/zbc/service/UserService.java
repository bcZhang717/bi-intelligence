package com.zbc.service;

import com.zbc.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zbc.model.user.request.UserLoginRequest;
import com.zbc.model.user.request.UserRegisterRequest;
import com.zbc.model.vo.UserVO;

import javax.servlet.http.HttpServletRequest;


public interface UserService extends IService<User> {

    /**
     * 用户注册
     *
     * @param request 用户注册请求
     * @return 注册成功用户 id
     */
    long userRegister(UserRegisterRequest request);

    /**
     * 密码加密
     *
     * @param password 密码
     * @return 加密后的密码
     */
    String encryptPassword(String password);

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @param request      保存用户登录信息
     * @return 用户信息
     */
    UserVO userLogin(UserLoginRequest loginRequest, HttpServletRequest request);

    /**
     * 获取当前登录用户
     *
     * @param request 用户登录信息
     * @return 当前登录用户
     */
    User getLoginUser(HttpServletRequest request);

    /**
     * 用户注销
     *
     * @param request 用户登录信息
     */
    void logout(HttpServletRequest request);

    /**
     * 判断是否为管理员
     *
     * @param loginUser 当前登录用户
     * @return 是否为管理员
     */
    boolean isAdmin(User loginUser);



}
