package com.zbc.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zbc.model.chart.request.ChartQueryRequest;
import com.zbc.model.chart.request.GenerateChartRequest;
import com.zbc.model.entity.Chart;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zbc.model.response.GenerateResponse;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;


public interface ChartService extends IService<Chart> {

    /**
     * 封装查询条件
     *
     * @param request 查询条件
     * @return 查询条件
     */
    QueryWrapper<Chart> getQueryWrapper(ChartQueryRequest request);

    /**
     * AI 生成图表(同步)
     *
     * @param file         excel
     * @param chartRequest 生成参数
     * @param request      获取当前登录用户
     * @return 生成的图表信息
     */
    GenerateResponse generateChart(MultipartFile file, GenerateChartRequest chartRequest, HttpServletRequest request);

    /**
     * AI 生成图表(线程池异步)
     *
     * @param file         excel
     * @param chartRequest 生成参数
     * @param request      获取当前登录用户
     * @return 生成的图表信息
     */
    GenerateResponse generateChartAsync(MultipartFile file, GenerateChartRequest chartRequest, HttpServletRequest request);

}
