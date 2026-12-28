package org.ch.zackblog.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorVO {
    //错误码
    private Integer code;
    //错误信息
    private String msg;
    /*
    | 状态码 | 含义 |
    | ----- | -----|
    |  200  | 请求成功 |
    |  400  | 请求参数错误 |
    |  401  | 未登录或认证失败 |
    |  403  | 无权操作 |
    |  404  | 请求资源不存在 |
    |  409  | 数据冲突 |
    |  413  | 上传文件过大 |
    |  500  | 服务器内部错误 |
    */
}
