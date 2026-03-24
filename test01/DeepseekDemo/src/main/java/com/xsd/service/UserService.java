package com.xsd.service;

import com.xsd.pojo.User;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
public interface UserService {
    User findLogin(User user);

    void add(User user);
}
