package com.hc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author: 何超
 * @date: 2023-07-03 10:20
 * @description:
 */
@Data
@TableName("tb_user")
@Accessors(chain = true)
@Schema(description = "用户表（微信）")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "系统id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户在当前小程序的唯一标识")
    private String openid;

    @Schema(description = "用户微信昵称")
    private String nickName;


    @Schema(description = "性别，0-未知、1-男性、2-女性")
    private Integer gender;

    @Schema(description = "手机")
    private String tel;

    @Schema(description = "默认账本")
    private String defaultBook;

    @Schema(description = "头像地址")
    private String avatarUrl;

    @Schema(description = "登录IP地址")
    private String ipAddress;

    @Schema(description = "登录地址")
    private String ipSource;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新时间")
    private Date updateTime;

}
