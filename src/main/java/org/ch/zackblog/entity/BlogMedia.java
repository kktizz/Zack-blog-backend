package org.ch.zackblog.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("blog_media")
public class BlogMedia {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long blogId;

    private String mediaUrl;

    private String mediaType;

    private LocalDateTime createdAt;

    private LocalDateTime updateAt;

}
