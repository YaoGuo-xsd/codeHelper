package com.xsd.mapper;

import com.xsd.pojo.Qa;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Mapper
public interface AitestMapper {
    /**
     * 根据uid，cid查询所有对话信息
     * @return
     */
    @Select("select * from qa where uid = #{uid} and cid = #{cid}")
    List<Qa> selectById(Qa qa);

    /**
     * 插入单条对话信息
     * @param qa
     */
    @Insert("insert into qa(mes, role, uid, cid, create_time) values (#{mes}, #{role}, #{uid}, #{cid}, #{createTime})")
    void insertById(Qa qa);
}
