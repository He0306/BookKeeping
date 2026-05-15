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
import java.util.Date;

/**
 * <p>
 * 账本表
 * </p>
 *
 * @author: 何超
 * @date: 2023-07-04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tb_book")
@Schema(description = "账本表")
public class Book implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "系统id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "账本名称")
    private String bookName;

    @Schema(description = "账本图片")
    private String bookAvatar;

    @Schema(description = "成员加入账本是否需要审核（0-不需要 1-需要管理员审核）")
    private Integer userAudit;

    @Schema(description = "是否允许对外搜索私密账本（0-私密不允许，1-公开允许）")
    private Integer showSearch;

    @Schema(description = "0-删除，1-正常，2-禁用")
    private String status;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "更新时间")
    private Date updateTime;

    @Schema(description = "更新人")
    private Long updateBy;


}
