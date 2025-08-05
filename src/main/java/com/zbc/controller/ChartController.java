package com.zbc.controller;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zbc.enums.ErrorCodeEnum;
import com.zbc.exception.BusinessException;
import com.zbc.manager.AIManager;
import com.zbc.model.chart.request.ChartQueryRequest;
import com.zbc.model.chart.request.GenerateChartRequest;
import com.zbc.model.common.Result;
import com.zbc.model.entity.Chart;
import com.zbc.model.entity.User;
import com.zbc.model.response.GenerateResponse;
import com.zbc.service.ChartService;
import com.zbc.service.UserService;
import com.zbc.utils.ExcelUtils;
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
    private final AIManager aiManager;

    /**
     * 图表分析
     *
     * @param file         excel 文件
     * @param chartRequest 分析请求参数
     * @param request      登录用户信息
     * @return 生成的图表数据
     */
    @PostMapping("/generate")
    public Result<GenerateResponse> generateChart(@RequestPart("file") MultipartFile file, GenerateChartRequest chartRequest, HttpServletRequest request) {
        // 1. 参数校验
        String chartName = chartRequest.getName();
        ThrowUtils.throwIf(StrUtil.isNotBlank(chartName) && chartName.length() > 100, ErrorCodeEnum.PARAMS_ERROR, "名称过长");
        ThrowUtils.throwIf(StrUtil.isBlank(chartRequest.getGoal()), ErrorCodeEnum.PARAMS_ERROR, "请输入分析目标");
        ThrowUtils.throwIf(ObjUtil.isNull(file), ErrorCodeEnum.PARAMS_ERROR, "请上传文件");
        // 2. 构造用户输入
        StringBuilder userInput = new StringBuilder();
        userInput.append("分析需求").append("\n");
        String userGoal = chartRequest.getGoal();
        if (StrUtil.isNotBlank(chartRequest.getChartType())) {
            userGoal += "，请使用" + chartRequest.getChartType();
        }
        userInput.append(userGoal).append("\n");
        userInput.append("原始数据：").append("\n");
        // 压缩后的数据(把 multipartFile 传进来, 其他的东西先注释)
        String csvData = ExcelUtils.excelToCsv(file);
        userInput.append(csvData).append("\n");
        // 3. 调用 AI, 处理返回结果
        String AIResponse = aiManager.doChat(userInput.toString());
        String[] splits = AIResponse.split("【【【【【");
        if (splits.length < 3) {
            throw new BusinessException(ErrorCodeEnum.SYSTEM_ERROR, "AI 生成错误");
        }
        // 图表代码
        String generateChartCode = splits[1].trim();
        // 分析结论
        String generateResult = splits[2].trim();
        Chart chart = new Chart();
        chart.setName(chartRequest.getName());
        chart.setGoal(userGoal);
        chart.setChartData(csvData);
        chart.setChartType(chartRequest.getChartType());
        chart.setGenerateChart(generateChartCode);
        chart.setGenerateResult(generateResult);
        User loginUser = userService.getLoginUser(request);
        chart.setUserId(loginUser.getId());
        boolean saved = chartService.save(chart);
        ThrowUtils.throwIf(!saved, ErrorCodeEnum.OPERATION_ERROR, "保存图表失败");
        GenerateResponse response = new GenerateResponse();
        response.setChartId(chart.getId());
        response.setGenerateChart(generateChartCode);
        response.setGenerateResult(generateResult);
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
    // TODO: 配置分页参数
}
