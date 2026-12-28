package org.ch.zackblog.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class PageVO<T> {
    //总记录数
    private Long total;
    //总页数
    private Long pages;
    //当前页码
    private Long current;
    //每页数量
    private Long size;
    //当前页记录
    private List<T> records;
}
