package com.zbc.manager;

import com.alibaba.dashscope.app.Application;
import com.alibaba.dashscope.app.ApplicationParam;
import com.alibaba.dashscope.app.ApplicationResult;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 调用阿里云百炼
 */
@Component
@Slf4j
public class AIManager {

    @Value("${aliYun.api-key}")
    private String apiKey;

    @Value("${aliYun.app-id}")
    private String appId;

    /**
     * AI 对话
     *
     * @param message 用户输入
     * @return AI 回复
     */
    public String doChat(String message) {
        ApplicationParam param = ApplicationParam.builder()
                .apiKey(apiKey)
                .appId(appId)
                .prompt(message)
                .build();
        Application application = new Application();
        ApplicationResult result;
        try {
            result = application.call(param);
        } catch (NoApiKeyException | InputRequiredException e) {
            throw new RuntimeException(e);
        }
        return result.getOutput().getText();
    }
}
