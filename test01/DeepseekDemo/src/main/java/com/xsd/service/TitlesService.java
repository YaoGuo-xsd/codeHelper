package com.xsd.service;

import com.xsd.pojo.Qa;
import com.xsd.pojo.titles;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
public interface TitlesService {
    int addTitle(titles title);

    List<titles> findByUid(Integer uid);

    void deleteTitle(Integer cid, Integer uid);

    List<Qa> findByUidAndCid(Integer uid, Integer cid);

    titles getTitleById(Integer uid, Integer cid);

    void deleteConvs(Integer cid, Integer uid);

    void updateTitle(titles title);
}
