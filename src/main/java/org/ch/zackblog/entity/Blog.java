package org.ch.zackblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("blog")
public class Blog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String content;//博客内容

    private LocalDateTime createdAt;//创建时间
    private LocalDateTime updateAt;//更新时间
}
