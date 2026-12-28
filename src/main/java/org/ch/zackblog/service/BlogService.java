package org.ch.zackblog.service;


import org.ch.zackblog.dto.BlogDTO;
import org.ch.zackblog.vo.BlogVO;
import org.ch.zackblog.vo.PageVO;

import java.util.List;

public interface BlogService {
    //新增发布博客
    void createBlog(Long userId, BlogDTO dto);
    //查询所有博客列表

    //分页查询博客列表
    PageVO<BlogVO> getBlogList(Long page, Long size);

    //查询单条博客详情
    BlogVO getBlogById(Long blogId);
    //查询用户自己的博客
    PageVO<BlogVO> getMyBlogs(Long userId, Long page, Long size);
    //修改博客
    void updateBlog(Long userId, Long blogId, BlogDTO dto);
    //删除博客
    void deleteBlog(Long userId, Long blogId);


}
