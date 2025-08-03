package com.zbc.model.vo;

import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.zbc.enums.ErrorCodeEnum;
import com.zbc.model.entity.User;
import com.zbc.utils.ThrowUtils;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户表
 */
@Data
public class UserVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 账号
     */
    private String userAccount;

    /**
     * 用户名
     */
    private String username;

    /**
     * 头像
     */
    private String userAvatar;

    /**
     * 用户角色: admin/user
     */
    private String userRole;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    /**
     * User ---> UserVO
     *
     * @param user User
     * @return UserVO
     */
    public static UserVO objToVo(User user) {
        ThrowUtils.throwIf(ObjUtil.isNull(user), ErrorCodeEnum.PARAMS_ERROR);
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    /**
     * UserVO ---> User
     *
     * @param userVO UserVO
     * @return User
     */
    public static User voToObj(UserVO userVO) {
        ThrowUtils.throwIf(ObjUtil.isNull(userVO), ErrorCodeEnum.PARAMS_ERROR);
        User user = new User();
        BeanUtils.copyProperties(userVO, user);
        return user;
    }
}