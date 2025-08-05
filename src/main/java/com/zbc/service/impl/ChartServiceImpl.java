package com.zbc.service.impl;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zbc.model.chart.request.ChartQueryRequest;
import com.zbc.model.entity.Chart;
import com.zbc.service.ChartService;
import com.zbc.mapper.ChartMapper;
import org.springframework.stereotype.Service;


@Service
public class ChartServiceImpl extends ServiceImpl<ChartMapper, Chart> implements ChartService {

    /**
     * 封装查询条件
     *
     * @param request 查询条件
     * @return 查询条件
     */
    @Override
    public QueryWrapper<Chart> getQueryWrapper(ChartQueryRequest request) {
        // 1. 基础校验
        QueryWrapper<Chart> queryWrapper = new QueryWrapper<>();
        if (ObjUtil.isNull(request)) {
            return queryWrapper;
        }
        // 2. 获取查询参数
        Long id = request.getId();
        String name = request.getName();
        String goal = request.getGoal();
        String chartType = request.getChartType();
        Long userId = request.getUserId();
        String sortField = request.getSortField();
        String sortOrder = request.getSortOrder();
        // 3. 封装查询条件
        queryWrapper.eq(ObjUtil.isNotNull(id), "id", id);
        queryWrapper.like(StrUtil.isNotBlank(name), "name", name);
        queryWrapper.eq(ObjUtil.isNotNull(userId), "user_id", userId);
        queryWrapper.eq(StrUtil.isNotBlank(goal), "goal", goal);
        queryWrapper.eq(StrUtil.isNotBlank(chartType), "chart_type", chartType);
        queryWrapper.orderBy(StrUtil.isNotBlank(sortField), sortOrder.equals("descend"), sortField);
        return queryWrapper;
    }
}




