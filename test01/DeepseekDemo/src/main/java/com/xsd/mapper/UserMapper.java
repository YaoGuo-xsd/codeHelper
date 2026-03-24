package com.xsd.mapper;

import com.xsd.pojo.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Mapper
public interface UserMapper {

    /**
     * 新增用户
     * @param user
     */
    @Insert("insert into user(username, password) values (#{username}, #{password})")
    void add(User user);

    /**
     * 用户登录
     */
    @Select("select * from user where username=#{username} and password=#{password}")
    User findUserByUsername(User user);
}
