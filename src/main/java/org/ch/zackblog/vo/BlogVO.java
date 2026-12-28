package org.ch.zackblog.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BlogVO {
    private Long id;
    private Long userId;
    private String nickname;//用户名称
    private String avatar;//用户头像
    private String content;//博客内容
    private LocalDateTime createdAt;//创建时间
    private LocalDateTime updateAt;//更新时间

    private List<BlogMediaVO> mediaList = List.of();//媒体列表
}
