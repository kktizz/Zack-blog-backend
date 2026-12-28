package org.ch.zackblog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.ch.zackblog.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {
/*
继承 BaseMapper 后，就可以直接使用 MyBatis-Plus 提供的常用方法：
- insert() 新增用户。
- deleteById() 删除用户。
- updateById() 修改用户。
- selectById() 查询用户。
- selectCount() 统计用户数量。
*/
}
