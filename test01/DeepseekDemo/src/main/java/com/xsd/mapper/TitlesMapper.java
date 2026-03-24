package com.xsd.mapper;

import com.xsd.pojo.Qa;
import com.xsd.pojo.titles;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Mapper
public interface TitlesMapper {

    /**
     * 新增会话
     * @param title
     */
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    @Insert("insert into titles(title, uid, create_time) values (#{title}, #{uid}, #{createTime})")
    void insert(titles title);

    /**
     * 根据uid查询会话
     * @param uid
     * @return
     */
    @Select("select * from titles where uid = #{uid} order by create_time desc")
    List<titles> selectByUid(Integer uid);

    /**
     * 查询会话标题
     * @param uid
     * @param cid
     * @return
     */
    @Select("select * from titles where uid = #{uid} and id = #{cid}")
    titles findTitle(Integer uid, Integer cid);

    /**
     * 根据id和uid删除会话（titles表）
     * @param uid
     * @param cid
     */
    @Delete("DELETE FROM titles WHERE id = #{cid} AND uid = #{uid}")
    void delete(@Param("cid") Integer cid, @Param("uid") Integer uid);

    /**
     * 根据uid和cid删除对话（qa表中）
     * @param cid
     * @param uid
     */
    @Delete("delete from qa where cid = #{cid} and uid = #{uid}")
    void deleteConvsById(Integer cid, Integer uid);

    /**
     * 根据uid和cid查询所有qa表中的对话
     * @param uid
     * @param cid
     * @return
     */
    @Select("select * from qa where uid = #{uid} and cid = #{cid}")
    List<Qa> findByUidAndCid(Integer uid, Integer cid);

    /**
     * 修改标题
     * @param title
     */
    @Update("update titles set title = #{title} where id = #{id} and uid = #{uid}")
    void updateTitle(titles title);
}
