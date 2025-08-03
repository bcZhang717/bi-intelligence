package com.zbc.model.chart.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 图表分析请求
 */
@Data
public class GenerateChartRequest implements Serializable {

    private static final long serialVersionUID = 8042181220788529243L;

    /**
     * 图表名称
     */
    private String name;

    /**
     * 图表分析目标
     */
    private String goal;

    /**
     * 图表类型
     */
    private String chartType;
}
