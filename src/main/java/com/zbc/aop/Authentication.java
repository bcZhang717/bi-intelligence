package com.zbc.aop;

import com.zbc.annotation.Permission;
import com.zbc.enums.ErrorCodeEnum;
import com.zbc.enums.UserRoleEnum;
import com.zbc.exception.BusinessException;
import com.zbc.model.entity.User;
import com.zbc.service.UserService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 权限校验切面
 */
@Aspect
@Component
public class Authentication {
    @Resource
    private UserService userService;

    /**
     * 权限校验切面
     *
     * @param joinPoint  切面入参
     * @param permission 权限注解
     * @return 切面结果
     */
    @Around("@annotation(permission)")
    public Object authentication(ProceedingJoinPoint joinPoint, Permission permission) throws Throwable {
        // 1. 获取 HttpServletRequest
        HttpServletRequest request = ((ServletRequestAttributes) (RequestContextHolder.currentRequestAttributes())).getRequest();
        // 2. 获取当前登录用户
        User loginUser = userService.getLoginUser(request);
        // 3. 获取注解权限枚举
        UserRoleEnum requiredRoleEnum = UserRoleEnum.getEnumByValue(permission.requiredRole());
        // 说明不需要权限, 直接放行
        if (requiredRoleEnum == null) {
            return joinPoint.proceed();
        }
        // 4. 获取用户权限枚举
        UserRoleEnum loginUserRoleEnum = UserRoleEnum.getEnumByValue(loginUser.getUserRole());
        // 用户无权限, 拦截
        if (loginUserRoleEnum == null) {
            throw new BusinessException(ErrorCodeEnum.NO_AUTH_ERROR, "用户无权限");
        }
        // 5. 权限比对, 需要管理员权限但登录用户不具有管理员权限, 拦截
        if (UserRoleEnum.ADMIN.equals(requiredRoleEnum) && !UserRoleEnum.ADMIN.equals(loginUserRoleEnum)) {
            throw new BusinessException(ErrorCodeEnum.NO_AUTH_ERROR, "用户无权限");
        }
        return joinPoint.proceed();
    }
}
