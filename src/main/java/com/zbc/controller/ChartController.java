package com.zbc.controller;

import cn.hutool.core.util.ObjUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zbc.enums.ErrorCodeEnum;
import com.zbc.model.chart.request.ChartQueryRequest;
import com.zbc.model.chart.request.GenerateChartRequest;
import com.zbc.model.common.Result;
import com.zbc.model.entity.Chart;
import com.zbc.model.entity.User;
import com.zbc.model.response.GenerateResponse;
import com.zbc.service.ChartService;
import com.zbc.service.UserService;
import com.zbc.utils.ThrowUtils;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/chart")
@RequiredArgsConstructor
@Api(tags = "图表接口")
public class ChartController {
    private final ChartService chartService;
    private final UserService userService;

    /**
     * 图表分析(同步)
     *
     * @param file         excel 文件
     * @param chartRequest 分析请求参数
     * @param request      登录用户信息
     * @return 生成的图表数据
     */
    @PostMapping("/generate")
    public Result<GenerateResponse> generateChart(@RequestPart("file") MultipartFile file, GenerateChartRequest chartRequest, HttpServletRequest request) {
        GenerateResponse response = chartService.generateChart(file, chartRequest, request);
        return Result.success(response);
    }

    /**
     * 图表分析(线程池异步)
     *
     * @param file         excel 文件
     * @param chartRequest 分析请求参数
     * @param request      登录用户信息
     * @return 生成的图表数据
     */
    @PostMapping("/generate/async")
    public Result<GenerateResponse> generateChartAsync(@RequestPart("file") MultipartFile file, GenerateChartRequest chartRequest, HttpServletRequest request) {
        GenerateResponse response = chartService.generateChartAsync(file, chartRequest, request);
        return Result.success(response);
    }

    /**
     * 获取用户所有图表
     *
     * @param chartQueryRequest 查询参数
     * @param request           登录用户信息
     * @return 用户所有图表
     */
    @PostMapping("/my/list/page")
    public Result<Page<Chart>> listMyChartPage(@RequestBody ChartQueryRequest chartQueryRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(ObjUtil.isNull(chartQueryRequest), ErrorCodeEnum.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        chartQueryRequest.setUserId(loginUser.getId());
        QueryWrapper<Chart> queryWrapper = chartService.getQueryWrapper(chartQueryRequest);
        Page<Chart> chartPage = chartService.page(new Page<>(chartQueryRequest.getCurrent(), chartQueryRequest.getPageSize()), queryWrapper);
        return Result.success(chartPage);
    }
}
