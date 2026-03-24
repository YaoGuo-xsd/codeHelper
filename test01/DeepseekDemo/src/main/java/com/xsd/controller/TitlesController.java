package com.xsd.controller;

import com.xsd.pojo.Qa;
import com.xsd.pojo.Result;
import com.xsd.pojo.titles;
import com.xsd.service.TitlesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@RestController
public class TitlesController {

    @Autowired
    private TitlesService titlesService;

    /**
     * 添加新会话
     * 前端传递数据
     * {
     *     "title": " ".
     *     "uid": " "
     * }
     */
    @PostMapping("/title")
    public Result addTitle(@RequestBody titles title){
        int newTitleId = titlesService.addTitle(title);
        return Result.success(newTitleId);
    }
    /**
     * 查询所有会话
     * get，用户传递uid
     */
    @GetMapping("/title")
    public Result getTitleByUid(Integer uid){
        List<titles> titlesList = titlesService.findByUid(uid);
        return Result.success(titlesList);
    }

    /**
     * 查询对话标题
     * @param uid
     * @param cid
     * @return
     */
    @GetMapping("/getTitle")
    public Result getTitle(Integer uid, Integer cid){
        titles title = titlesService.getTitleById(uid, cid);
        return Result.success(title);
    }
    /**
     * 修改标题（title）
     * 前端传递数据
     * {
     *     title: currentTitle,
     *     id: currentConversationId,
     *     uid: 1
     * }
     */
    @PutMapping("/title")
    public Result updateTitle(@RequestBody titles title){
        titlesService.updateTitle(title);
        return Result.success();
    }

    /**
     * 根据uid和id删除对话 (删除标题title)
     * 前端传递数据为
     * axios.delete('/title', {
     *   params: {
     *     cid: 123,          //第一个参数
     *     uid: '23',  // 第二个参数
     *   }
     * })
     */
    @DeleteMapping("/title")
    public Result deleteTitle(Integer cid, Integer uid){
        titlesService.deleteTitle(cid, uid);
        return Result.success();
    }

    /**
     * 根据cid 和 uid删除所有对话 （qa表）
     * 前端传递数据
     * axios.delete('/delConvs', {
     *   params: {
     *     cid: 123,          //第一个参数
     *     uid: '23',  // 第二个参数
     *   }
     * })
     */
    @DeleteMapping("/delConvs")
    public Result delConvs(Integer cid, Integer uid){
        titlesService.deleteConvs(cid, uid);
        return Result.success();
    }

    /**
     * 根据uid和cid查询qa表中的全部数据
     * 前端传递数据
     * axios.get('/allConvs', {
     *   params: {
     *     uid: 123,          //第一个参数
     *     cid: '23',  // 第二个参数
     *   }
     * })
     */
    @GetMapping("/allConvs")
    public Result getAllConvs(Integer uid, Integer cid){
        List<Qa> convsList = titlesService.findByUidAndCid(uid, cid);
        return Result.success(convsList);
    }
}
