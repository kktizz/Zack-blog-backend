package org.ch.zackblog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.ch.zackblog.dto.BlogDTO;
import org.ch.zackblog.entity.Blog;
import org.ch.zackblog.entity.BlogMedia;
import org.ch.zackblog.entity.User;
import org.ch.zackblog.mapper.BlogMapper;
import org.ch.zackblog.mapper.BlogMediaMapper;
import org.ch.zackblog.mapper.UserMapper;
import org.ch.zackblog.service.BlogService;
import org.ch.zackblog.vo.BlogMediaVO;
import org.ch.zackblog.vo.BlogVO;
import org.ch.zackblog.vo.PageVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class BlogServiceImpl implements BlogService {
    //注入BlogMapper和UserMapper
    private final BlogMapper blogMapper;
    private final UserMapper userMapper;

    private final BlogMediaMapper blogMediaMapper;
    @Value("${app.upload-dir}")
    private String uploadDir;

    //新增发布博客
    @Override
    public void createBlog(Long userId, BlogDTO dto) {

        //验证媒体列表是否符合要求
        List<BlogMedia> mediaList = validateMedia(dto.getMediaUrls());

        Blog blog = new Blog();

        blog.setUserId(userId);
        blog.setContent(dto.getContent());

        blogMapper.insert(blog);
        //保存博客媒体
        saveMedia(blog.getId(), mediaList);
    }

    //查询所有博客列表
    @Override
    public PageVO<BlogVO> getBlogList(Long page, Long size) {

        LambdaQueryWrapper<Blog> wrapper =
                new LambdaQueryWrapper<Blog>()
                        .orderByDesc(Blog::getCreatedAt)
                        .orderByDesc(Blog::getId);

        return queryBlogList(page, size, wrapper);
    }

    //查询单条博客详情
    @Override
    public BlogVO getBlogById(Long blogId) {

        Blog blog = findBlog(blogId);


        return convertToVOList(List.of(blog)).get(0);
    }

    //查询用户自己的博客
    @Override
    public PageVO<BlogVO> getMyBlogs(Long userId, Long page, Long size) {

        LambdaQueryWrapper<Blog> wrapper =
                new LambdaQueryWrapper<Blog>()
                        .eq(Blog::getUserId, userId)
                        .orderByDesc(Blog::getCreatedAt)
                        .orderByDesc(Blog::getId);

        return queryBlogList(page, size, wrapper);
    }

    //修改博客
    @Override
    public void updateBlog(Long userId, Long blogId, BlogDTO dto) {

        checkOwner(userId, blogId);
        //验证媒体列表是否符合要求
        List<BlogMedia> mediaList = validateMedia(dto.getMediaUrls());
        //保存博客媒体

        blogMapper.update(
                null,
                new LambdaUpdateWrapper<Blog>()
                        .eq(Blog::getId, blogId)
                        .eq(Blog::getUserId, userId)
                        .set(Blog::getContent, dto.getContent())
                        .set(Blog::getUpdateAt, LocalDateTime.now())
        );
        //删除旧的博客媒体
        deleteOldMedia(blogId);
        //保存博客媒体
        saveMedia(blogId, mediaList);
    }


    //删除博客
    @Override
    public void deleteBlog(Long userId, Long blogId) {

        checkOwner(userId, blogId);
        //删除旧的博客媒体
        deleteOldMedia(blogId);
        //再删除博客
        blogMapper.delete(
                new LambdaQueryWrapper<Blog>()
                        .eq(Blog::getId, blogId)
                        .eq(Blog::getUserId, userId)
        );
    }


    //查询blog归属的方法
    private void checkOwner(Long userId, Long blogId) {
        Blog blog = blogMapper.selectOne(
                new LambdaQueryWrapper<Blog>()
                        .eq(Blog::getId, blogId)
                        .last("FOR UPDATE")
        );
        if (blog == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "博客不存在"
            );
        }

        if (!blog.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "无权操作该blog");
        }
    }

    //根据博客ID查询博客的方法
    private Blog findBlog(Long blogId) {
        Blog blog = blogMapper.selectById(blogId);

        if (blog == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "博客不存在"
            );
        }

        return blog;
    }


    //将媒体转换为VO的方法
    private BlogMediaVO convertMediaToVO(BlogMedia media) {
        BlogMediaVO vo = new BlogMediaVO();
        BeanUtils.copyProperties(media, vo);
        return vo;
    }

    //将博客列表转换为博客VO列表的方法
    private List<BlogVO> convertToVOList(List<Blog> blogs) {
        if (blogs.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> userIds = blogs.stream()
                .map(Blog::getUserId)
                .distinct()
                .toList();

        Map<Long, User> userMap = userMapper.selectList(
                        new LambdaQueryWrapper<User>()
                                .in(User::getId, userIds)
                ).stream()
                .collect(
                        Collectors.toMap(User::getId, Function.identity())
                );
        //批量查询博客媒体
        List<Long> blogIds = blogs.stream()
                .map(Blog::getId)
                .toList();
        Map<Long, List<BlogMediaVO>> mediaMap = blogMediaMapper.selectList(
                new LambdaQueryWrapper<BlogMedia>()
                        .in(BlogMedia::getBlogId, blogIds)
                        .orderByAsc(BlogMedia::getId)
        ).stream().collect(
                        Collectors.groupingBy(
                                        BlogMedia::getBlogId,
                                Collectors.mapping(
                                        this::convertMediaToVO,
                                        Collectors.toList()
                                )
                        )
                );

        return blogs.stream()
                .map(blog -> {
                    BlogVO vo = convertToVO(
                            blog, userMap.get(blog.getUserId()));
                    vo.setMediaList(
                            mediaMap.getOrDefault(
                                    blog.getId(), List.of())
                    );
                    return vo;
                })
                .toList();
    }

    /**
     * 将Blog转换为BlogVO
     *
     * @param blog 博客实体
     * @param user 用户实体
     * @return 博客VO
     */
    private BlogVO convertToVO(Blog blog, User user) {
        BlogVO vo = new BlogVO();
        BeanUtils.copyProperties(blog, vo);
        //如果用户存在，将用户信息填充到VO中
        if (user != null) {
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
        }
        return vo;
    }

    //验证媒体列表是否符合要求的方法
    private List<BlogMedia> validateMedia(List<String> mediaUrls) {

        List<BlogMedia> mediaList = new ArrayList<>();
        Set<String> uniqueUrls = new HashSet<>();

        int imageCount = 0;
        int  videoCount = 0;

        for (String url: mediaUrls) {
            //检验文件地址格式
            if (!url.matches(
                    "/uploads/[0-9a-f-]{36}\\.(jpg|jpeg|png|webp|gif|mp4|webm)")) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "文件地址格式错误"
                );
            }
            //避免重复添加
            if (!uniqueUrls.add(url)) {
                 throw new ResponseStatusException(
                         HttpStatus.BAD_REQUEST, "重复添加文件地址"
                 );
            }
            //验证是否存在
            String filename = url.substring("/uploads/".length());

            Path file = Path.of(uploadDir)
                    .toAbsolutePath()
                    .normalize()
                    .resolve(filename);

            if (!Files.isRegularFile(file)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "文件不存在"
                );
            }
            //检验文件类型
            boolean isVideo = url.endsWith(".mp4")
                    || url.endsWith(".webm");

            String mediaType;
            if (isVideo) {
                videoCount++;
                mediaType = "video";
            } else {
                imageCount++;
                mediaType = "image";
            }
            //创建媒体实体
            BlogMedia media = new BlogMedia();

            media.setMediaUrl(url);
            media.setMediaType(mediaType);

            mediaList.add(media);



        }
        if (imageCount >9 || videoCount >1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "最多只能上传9张图片和1个视频"
            );
        }
        return mediaList;



    }

    //保存博客媒体的方法
    private void saveMedia(Long blogId, List<BlogMedia> mediaList) {

        for (BlogMedia media: mediaList) {
            media.setBlogId(blogId);
            blogMediaMapper.insert(media);
        }
    }

    //删除旧的博客媒体的方法
    private void deleteOldMedia(Long blogId) {
        blogMediaMapper.delete(
                new LambdaQueryWrapper<BlogMedia>()
                        .eq(BlogMedia::getBlogId, blogId)
        );
    }

    private PageVO<BlogVO> queryBlogList(
            Long page, Long size,
            LambdaQueryWrapper<Blog> wrapper) {
        //1.校验分页参数
        if (page < 1 || size < 1 || size > 50) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "分页参数错误"
            );
        }
        //2.创建分页对象
        Page<Blog> pageParam = new Page<>(page, size);
        //3.执行分页查询
        Page<Blog> result = blogMapper.selectPage(pageParam, wrapper);
        //4.转换为VO列表
        List<BlogVO> records = convertToVOList(result.getRecords());
        //5.返回分页VO
        return new PageVO<>(
                result.getTotal(),
                result.getPages(),
                result.getCurrent(),
                result.getSize(),
                records
        );
    }
}