package com.hc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 账本记账金额表
 * </p>
 *
 * @author: 何超
 * @date: 2023-07-04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tb_book_money")
@Schema(description = "账本记账金额表")
public class BookMoney implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "系统id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "账本id")
    private Long bookId;

    @Schema(description = "分类外键id")
    private Long categoryId;

    @Schema(description = "分类名")
    private String categoryName;

    @Schema(description = "分类图标url  或者 捐款人头像")
    private String avatarUrl;

    @Schema(description = "捐款人book_money表user_name")
    private String userName;

    @Schema(description = "捐款人book_money表id")
    private Long userId;

    @Schema(description = "0-删除，1-正常")
    private String status;

    @Schema(description = "金额")
    private BigDecimal money;

    @Schema(description = "记账时间")
    private Date bookTime;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "1-支出，0-收入")
    private Integer type;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新人")
    private Long updateBy;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "富文本详情")
    private String detailDesc;

    @Schema(description = "是否显示详情 0-否 1-是")
    private String detailDescFlag;


}
