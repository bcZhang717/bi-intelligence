package com.zbc.controller;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.zbc.annotation.Permission;
import com.zbc.constants.UserConstant;
import com.zbc.enums.ErrorCodeEnum;
import com.zbc.exception.BusinessException;
import com.zbc.model.common.DeleteRequest;
import com.zbc.model.common.Result;
import com.zbc.model.entity.User;
import com.zbc.model.user.request.UserLoginRequest;
import com.zbc.model.user.request.UserRegisterRequest;
import com.zbc.model.vo.UserVO;
import com.zbc.service.UserService;
import com.zbc.utils.ThrowUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/user")
@Api(tags = "用户接口")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     *
     * @param request 用户注册请求
     * @return 注册成功用户 id
     */
    @ApiOperation(value = "用户注册")
    @PostMapping("/register")
    public Result<Long> userRegister(@RequestBody UserRegisterRequest request) {
        // 1. 参数校验
        String userAccount = request.getUserAccount();
        String userPassword = request.getUserPassword();
        String checkPassword = request.getCheckPassword();
        if (StrUtil.hasBlank(userAccount, userPassword, checkPassword)) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "参数为空");
        }
        // 2. 调用服务
        return Result.success(userService.userRegister(request));
    }

    /**
     * 用户登录
     *
     * @param loginRequest 用户登录请求
     * @param request      用户登录信息
     * @return 用户信息
     */
    @ApiOperation(value = "用户登录")
    @PostMapping("/login")
    public Result<UserVO> userLogin(@RequestBody UserLoginRequest loginRequest, HttpServletRequest request) {
        // 1. 参数校验
        ThrowUtils.throwIf(ObjUtil.isNull(loginRequest), ErrorCodeEnum.PARAMS_ERROR);
        // 2. 调用服务
        UserVO userVO = userService.userLogin(loginRequest, request);
        return Result.success(userVO);
    }

    /**
     * 获取当前登录用户
     *
     * @param request 用户登录信息
     * @return 登录用户信息
     */
    @ApiOperation(value = "获取当前登录用户")
    @GetMapping("/get/login")
    public Result<UserVO> getLoginUser(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        UserVO userVO = UserVO.objToVo(loginUser);
        return Result.success(userVO);
    }

    /**
     * 用户注销
     *
     * @param request 用户登录信息
     * @return Void
     */
    @ApiOperation(value = "用户注销")
    @PostMapping("/logout")
    public Result<Void> userLogout(HttpServletRequest request) {
        userService.logout(request);
        return Result.success();
    }

    /**
     * 删除用户
     *
     * @param deleteRequest 删除用户请求
     * @return 是否删除成功
     */
    @ApiOperation(value = "删除用户")
    @PostMapping("/delete")
    @Permission(requiredRole = UserConstant.ADMIN_ROLE)
    public Result<Boolean> deleteUser(@RequestBody DeleteRequest deleteRequest) {
        long id = deleteRequest.getId();
        if (id <= 0) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR);
        }
        boolean result = userService.removeById(id);
        return Result.success(result);
    }

    /**
     * 根据 id 查询用户(管理员)
     *
     * @param id 用户 id
     * @return User
     */
    @ApiOperation(value = "根据 id 查询用户 (admin)")
    @GetMapping("/get")
    @Permission(requiredRole = UserConstant.ADMIN_ROLE)
    public Result<User> getUserById(@RequestParam("id") Long id) {
        if (id <= 0) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR);
        }
        User user = userService.getById(id);
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCodeEnum.NOT_FOUND_ERROR, "用户不存在");
        return Result.success(user);
    }

    /**
     * 根据 id 查询用户信息(普通用户)
     *
     * @param id 用户 id
     * @return UserVO
     */
    @ApiOperation(value = "根据 id 查询用户 (user))")
    @GetMapping("/get/vo")
    public Result<UserVO> getUserVOById(@RequestParam("id") Long id) {
        if (id <= 0) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR);
        }
        User user = userService.getById(id);
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCodeEnum.NOT_FOUND_ERROR, "用户不存在");
        return Result.success(UserVO.objToVo(user));
    }

}
