package com.hc.entity;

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
 * 分类默认库
 * </p>
 *
 * @author: 何超
 * @date: 2023-07-04
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("tb_category_base")
@Schema(description = "分类默认库")
public class CategoryBase implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "启用状态（0-禁用 ，1-启用）")
    private String status;

    @Schema(description = "高亮图标url")
    private String weightIcon;

    @Schema(description = "分类类型（0-收入 1-支出）")
    private String type;

    @Schema(description = "分类图标url")
    private String icon;

    @Schema(description = "创建人")
    private Long createBy;

    @Schema(description = "创建时间")
    private Date createTime;

    @Schema(description = "更新人")
    private Long updateBy;

    @Schema(description = "更新时间")
    private Date updateTime;


}
