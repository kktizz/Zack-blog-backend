package org.ch.zackblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.ch.zackblog.entity.Blog;

@Mapper
public interface BlogMapper extends BaseMapper<Blog> {
    /**
     * 新增博客
     * @param blog 博客
     */
}
