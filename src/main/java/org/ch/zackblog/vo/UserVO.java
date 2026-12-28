package org.ch.zackblog.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;//头像地址
    private String email;
    private String bio;// 用户简介
    private LocalDateTime createdAt;

}
