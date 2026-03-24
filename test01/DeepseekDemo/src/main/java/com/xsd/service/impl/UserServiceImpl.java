package com.xsd.service.impl;

import com.xsd.mapper.UserMapper;
import com.xsd.pojo.User;
import com.xsd.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User findLogin(User user) {
        return userMapper.findUserByUsername(user);
    }

    @Override
    public void add(User user) {
        userMapper.add(user);
    }


}
