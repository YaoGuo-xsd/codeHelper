package com.xsd.service.impl;

import com.xsd.mapper.ArticleMapper;
import com.xsd.pojo.Article;
import com.xsd.service.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Service
public class ArticleServiceImpl implements ArticleService {

    @Autowired
    private ArticleMapper articleMapper;

    @Override
    public int addArticle(Article article) {
        article.setCreateTime(LocalDateTime.now());
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.insert(article);
        return article.getId();
    }

    @Override
    public List<Article> getAllTitle(Integer uid) {
        return articleMapper.selectByUid(uid);
    }

    @Override
    public Article getArticle(Integer id) {
        return articleMapper.selectById(id);
    }

    @Override
    public void updateArticle(Article article) {
        article.setUpdateTime(LocalDateTime.now());
        articleMapper.updateById(article);
    }

    @Override
    public void deleteArticle(Integer id, Integer uid) {
        articleMapper.deleteById(id,uid);
    }
}
