package com.zbc.model.response;

import lombok.Data;

/**
 * 生成图表结果
 */
@Data
public class GenerateResponse {

    /**
     * 图表 id
     */
    private Long chartId;

    /**
     * 生成的图表数据
     */
    private String generateChart;

    /**
     * 生成的分析结论
     */
    private String generateResult;
}
