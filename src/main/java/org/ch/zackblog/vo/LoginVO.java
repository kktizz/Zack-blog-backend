package org.ch.zackblog.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private String token;
}
