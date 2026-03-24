package com.xsd.controller;

import com.xsd.pojo.Article;
import com.xsd.pojo.Result;
import com.xsd.pojo.titles;
import com.xsd.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@RestController
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 新增文章
     * 前端传毒数据
     * {
     *     "title":""
     *     "contentMd":""
     *     "contentHtml":""
     *     "uid": 1
     * }
     */
    @PostMapping("/article")
    public Result addArticle(@RequestBody Article article){
        int newArticleId = articleService.addArticle(article);
        return Result.success(newArticleId);
    }

    /**
     * 查询所有文章标题
     * 前端传递数据 uid: 1
     */
    @GetMapping("/articleTitle")
    public Result getArticleTitle(Integer uid){
        List<Article> titleList = articleService.getAllTitle(uid);
        return Result.success(titleList);
    }

    /**
     * 根据id查询文章
     * 前端传递  id: currentId
     */
    @GetMapping("/article")
    public Result getArticle(Integer id){
        Article article = articleService.getArticle(id);
        return Result.success(article);
    }

    /**
     * 根据id和uid修改文章
     * 前端传递数据{
     *       id: articleId.value,
     *       title: articleTitle.value,
     *       contentMd: markdownContent,
     *       contentHtml: htmlContent,
     *       uid: 1
     * }
     */
    @PutMapping("/article")
    public Result updateArticle(@RequestBody Article article){
        articleService.updateArticle(article);
        return Result.success();
    }

    /**
     * 根据id和uid删除文章
     * 前端传递数据
     * axios.delete('/title', {
     *   params: {
     *     id: 123,          //第一个参数
     *     uid: '23',  // 第二个参数
     *   }
     * })
     */
    @DeleteMapping("/article")
    public Result deleteArticle(Integer id, Integer uid){
        articleService.deleteArticle(id, uid);
        return Result.success();
    }
}
