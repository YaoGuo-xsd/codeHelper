package com.xsd.service;

import com.xsd.pojo.Article;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */

public interface ArticleService {

    int addArticle(Article article);

    List<Article> getAllTitle(Integer uid);

    Article getArticle(Integer id);

    void updateArticle(Article article);

    void deleteArticle(Integer id, Integer uid);
}
