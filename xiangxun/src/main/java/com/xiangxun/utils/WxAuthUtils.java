package com.xiangxun.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 微信小程序认证工具类
 *
 * @author xiangxun
 * @date 2025-12-2
 */
@Component
public class WxAuthUtils {

    @Value("${wx.appid}")
    private String appId;

    @Value("${wx.secret}")
    private String appSecret;

    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * 微信小程序登录，获取openid和session_key
     *
     * @param code 登录凭证
     * @return 微信登录结果
     */
    public JSONObject wxLogin(String code) {
        String url = WX_LOGIN_URL + "?appid=" + appId + "&secret=" + appSecret + "&js_code=" + code + "&grant_type=authorization_code";
        HttpResponse response = HttpRequest.get(url).execute();
        return JSONObject.parseObject(response.body());
    }

    /**
     * 解密用户信息
     *
     * @param encryptedData 加密数据
     * @param iv            偏移量
     * @param sessionKey    会话密钥
     * @return 解密后的用户信息
     */
    public JSONObject decryptUserInfo(String encryptedData, String iv, String sessionKey) {
        // 这里需要实现AES解密算法，解密微信用户信息
        // 由于实际解密需要引入加密库，这里仅作示例
        return new JSONObject();
    }

}