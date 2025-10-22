package com.sky.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static com.sky.constant.MessageConstant.*;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    private static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WeChatProperties weChatProperties;

    /**
     * 微信登录
     * @param userLoginDTO
     * @return
     */
    @Override
    public User userLogin(UserLoginDTO userLoginDTO) {
        //1.通过HttpClient构造登录凭证校验请求
        //构造请求参数
        Map<String, String> map = new HashMap<>();
        map.put("appid", weChatProperties.getAppid());
        map.put("secret", weChatProperties.getSecret());
        map.put("js_code", userLoginDTO.getCode());
        map.put("grant_type", "authorization_code");
        //调用httpclient工具类发送请求
        String res = HttpClientUtil.doGet(WX_LOGIN, map);
        //2.解析响应结果获取openid
        log.info("res:{}", res);
        JSONObject jsonObject = JSON.parseObject(res);
        String openid = (String) jsonObject.get("openid");

        if (openid == null) {
            throw new LoginFailedException(USER_NOT_LOGIN);
        }
        //3.判断是否为新用户 根据openid
        User user = userMapper.selectByOpenId(openid);
        if (user == null) {
            //4.如果是新用户 新增用户
            User newUser = new User();
            newUser.setOpenid(openid);
            newUser.setCreateTime(LocalDateTime.now());
            newUser.setName(openid.substring(0, 5));
            userMapper.insertUser(newUser);
            return newUser;
        }
        //5.直接返回user对象数据
        return user;
    }
}
