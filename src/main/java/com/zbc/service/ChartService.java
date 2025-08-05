package com.zbc.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.zbc.model.chart.request.ChartQueryRequest;
import com.zbc.model.entity.Chart;
import com.baomidou.mybatisplus.extension.service.IService;


public interface ChartService extends IService<Chart> {

    /**
     * 封装查询条件
     *
     * @param request 查询条件
     * @return 查询条件
     */
    QueryWrapper<Chart> getQueryWrapper(ChartQueryRequest request);

}
