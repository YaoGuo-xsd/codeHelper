package com.xsd.service.impl;

import com.xsd.mapper.TitlesMapper;
import com.xsd.pojo.Qa;
import com.xsd.pojo.titles;
import com.xsd.service.TitlesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Service
public class TitlesServiceImpl implements TitlesService {

    @Autowired
    private TitlesMapper titlesMapper;

    @Override
    public int addTitle(titles title) {
        title.setCreateTime(LocalDateTime.now());
        titlesMapper.insert(title);
        return title.getId();
    }

    @Override
    public List<titles> findByUid(Integer uid) {
        return titlesMapper.selectByUid(uid);

    }

    @Override
    public void deleteTitle(Integer cid, Integer uid) {
        titlesMapper.delete(cid, uid);
    }

    @Override
    public List<Qa> findByUidAndCid(Integer uid, Integer cid) {
        return titlesMapper.findByUidAndCid(uid,cid);
    }

    @Override
    public titles getTitleById(Integer uid, Integer cid) {
        return titlesMapper.findTitle(uid, cid);
    }

    @Override
    public void deleteConvs(Integer cid, Integer uid) {
        titlesMapper.deleteConvsById(cid, uid);
    }

    @Override
    public void updateTitle(titles title) {
        titlesMapper.updateTitle(title);
    }
}
