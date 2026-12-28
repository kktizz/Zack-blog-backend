package org.ch.zackblog.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class BlogDTO {
    @NotBlank(message = "博客内容不能为空")
    @Size(max = 150, message = "博客内容最多150个字符")
    private String content;//博客内容

    @NotNull(message = "媒体列表不能为空")
    @Size(max = 10, message = "媒体附件最多10个元素")
    private List<@NotBlank@Size(max = 255)String> mediaUrls =
            new ArrayList<>();
}
