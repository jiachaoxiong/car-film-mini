package com.carfilm.service;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 微信服务 (登录、access_token)
 */
@Slf4j
@Service
public class WechatService {

    @Value("${wechat.appid}")
    private String appid;

    @Value("${wechat.secret}")
    private String secret;

    private static final String JSCODE2SESSION_URL =
            "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    /**
     * 通过 code 换取 openid 和 session_key
     */
    public WechatSession code2Session(String code) {
        // 开发模式：没有配置真实 appid 时，用 code 生成模拟 openid
        if ("your-appid".equals(appid) || appid == null || appid.isBlank()) {
            log.info("开发模式: 使用模拟登录, code={}", code);
            WechatSession session = new WechatSession();
            session.setOpenid("dev_openid_" + code.hashCode());
            session.setSessionKey("dev_session_key");
            session.setUnionid(null);
            return session;
        }

        String url = String.format(JSCODE2SESSION_URL, appid, secret, code);
        String result = HttpUtil.get(url);
        log.debug("微信登录响应: {}", result);

        JSONObject json = JSONUtil.parseObj(result);

        if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
            log.error("微信登录失败: errcode={}, errmsg={}",
                    json.getInt("errcode"), json.getStr("errmsg"));
            throw new RuntimeException("微信登录失败: " + json.getStr("errmsg"));
        }

        WechatSession session = new WechatSession();
        session.setOpenid(json.getStr("openid"));
        session.setSessionKey(json.getStr("session_key"));
        session.setUnionid(json.getStr("unionid", null));
        return session;
    }

    @Data
    public static class WechatSession {
        private String openid;
        private String sessionKey;
        private String unionid;
    }
}
