package com.xsd.mapper;

import com.xsd.pojo.Article;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Mapper
public interface ArticleMapper {

    /**
     * 新增文章
     */
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    @Insert("insert into article(title, content_md, content_html, create_time, update_time, uid) values (#{title}, #{contentMd}, #{contentHtml}, #{createTime}, #{updateTime}, #{uid})")
    void insert(Article article);

    /**
     * 根据uid查询所有文章标题
     * @param uid
     * @return
     */
    @Select("select id, title from article where uid = #{uid} order by create_time desc")
    List<Article> selectByUid(Integer uid);

    /**
     * 根据id查询文章
     * @param id
     * @return
     */
    @Select("select * from article where id = #{id}")
    Article selectById(Integer id);

    /**
     * 根据id和uid修改文章
     * @param article
     */
    @Update("update article set title = #{title}, content_md = #{contentMd}, content_html = #{contentHtml}, update_time = #{updateTime} where id = #{id} and uid = #{uid}")
    void updateById(Article article);

    /**
     * 根据id和uid删除文章
     * @param id
     * @param uid
     */
    @Delete("delete from article where id = #{id} and uid = #{uid}")
    void deleteById(Integer id, Integer uid);
}
