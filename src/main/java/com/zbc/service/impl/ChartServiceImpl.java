package com.zbc.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zbc.enums.ChartStatusEnum;
import com.zbc.enums.ErrorCodeEnum;
import com.zbc.exception.BusinessException;
import com.zbc.manager.AIManager;
import com.zbc.manager.RedisLimiterManager;
import com.zbc.mapper.ChartMapper;
import com.zbc.model.chart.request.ChartQueryRequest;
import com.zbc.model.chart.request.GenerateChartRequest;
import com.zbc.model.entity.Chart;
import com.zbc.model.entity.User;
import com.zbc.model.response.GenerateResponse;
import com.zbc.service.ChartService;
import com.zbc.service.UserService;
import com.zbc.utils.ExcelUtils;
import com.zbc.utils.ThrowUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;


@Service
public class ChartServiceImpl extends ServiceImpl<ChartMapper, Chart> implements ChartService {
    @Resource
    private AIManager aiManager;

    @Resource
    private UserService userService;

    @Resource
    private RedisLimiterManager redisLimiterManager;

    @Resource
    private ThreadPoolExecutor threadPoolExecutor;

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

    /**
     * AI 生成图表(同步)
     *
     * @param file         excel
     * @param chartRequest 生成参数
     * @param request      获取当前登录用户
     * @return 生成的图表信息
     */
    @Override
    public GenerateResponse generateChart(MultipartFile file, GenerateChartRequest chartRequest, HttpServletRequest request) {
        // 1. 参数校验
        String chartName = chartRequest.getName();
        ThrowUtils.throwIf(StrUtil.isNotBlank(chartName) && chartName.length() > 100, ErrorCodeEnum.PARAMS_ERROR, "名称过长");
        ThrowUtils.throwIf(StrUtil.isBlank(chartRequest.getGoal()), ErrorCodeEnum.PARAMS_ERROR, "请输入分析目标");
        ThrowUtils.throwIf(ObjUtil.isNull(file), ErrorCodeEnum.PARAMS_ERROR, "请上传文件");
        // 2. 文件安全校验
        User loginUser = userService.getLoginUser(request);
        long fileSize = file.getSize();
        final long ALLOWED_SIZE = 1024 * 1024 * 5;
        ThrowUtils.throwIf(fileSize > ALLOWED_SIZE, ErrorCodeEnum.PARAMS_ERROR, "文件过大");
        String excelSuffix = FileUtil.getSuffix(file.getOriginalFilename());
        final List<String> ALLOWED_SUFFIX_LIST = List.of("xlsx", "xls");
        if (!ALLOWED_SUFFIX_LIST.contains(excelSuffix)) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "文件格式错误");
        }
        // 3. 限流
        final String IDENTIFICATION = "generateChart" + loginUser.getId();
        redisLimiterManager.doRateLimit(IDENTIFICATION);
        // 4. 构造用户输入
        StringBuilder userInput = new StringBuilder();
        userInput.append("分析需求").append("\n");
        String userGoal = chartRequest.getGoal();
        if (StrUtil.isNotBlank(chartRequest.getChartType())) {
            userGoal += "，请使用" + chartRequest.getChartType();
        }
        userInput.append(userGoal).append("\n");
        userInput.append("原始数据：").append("\n");
        String csvData = ExcelUtils.excelToCsv(file); // 压缩后的数据
        userInput.append(csvData).append("\n");
        // 5. 调用 AI, 处理返回结果
        String AIResponse = aiManager.doChat(userInput.toString());
        String[] splits = AIResponse.split("【【【【【");
        if (splits.length < 3) {
            throw new BusinessException(ErrorCodeEnum.SYSTEM_ERROR, "AI 生成错误");
        }
        String generateChartCode = splits[1].trim(); // 图表代码
        String generateResult = splits[2].trim(); // 分析结论
        // 6. 保存到数据库
        Chart chart = new Chart();
        chart.setName(chartRequest.getName());
        chart.setGoal(userGoal);
        chart.setChartData(csvData);
        chart.setChartType(chartRequest.getChartType());
        chart.setGenerateChart(generateChartCode);
        chart.setGenerateResult(generateResult);
        chart.setUserId(loginUser.getId());
        boolean saved = this.save(chart);
        ThrowUtils.throwIf(!saved, ErrorCodeEnum.OPERATION_ERROR, "保存图表失败");
        // 7. 返回结果
        GenerateResponse response = new GenerateResponse();
        response.setChartId(chart.getId());
        response.setGenerateChart(generateChartCode);
        response.setGenerateResult(generateResult);
        return response;
    }

    /**
     * AI 生成图表(线程池异步)
     *
     * @param file         excel
     * @param chartRequest 生成参数
     * @param request      获取当前登录用户
     * @return 生成的图表信息
     */
    @Override
    public GenerateResponse generateChartAsync(MultipartFile file, GenerateChartRequest chartRequest, HttpServletRequest request) {
        // 1. 参数校验
        String chartName = chartRequest.getName();
        ThrowUtils.throwIf(StrUtil.isNotBlank(chartName) && chartName.length() > 100, ErrorCodeEnum.PARAMS_ERROR, "名称过长");
        ThrowUtils.throwIf(StrUtil.isBlank(chartRequest.getGoal()), ErrorCodeEnum.PARAMS_ERROR, "请输入分析目标");
        ThrowUtils.throwIf(ObjUtil.isNull(file), ErrorCodeEnum.PARAMS_ERROR, "请上传文件");
        // 2. 文件安全校验
        User loginUser = userService.getLoginUser(request);
        long fileSize = file.getSize();
        final long ALLOWED_SIZE = 1024 * 1024 * 5;
        ThrowUtils.throwIf(fileSize > ALLOWED_SIZE, ErrorCodeEnum.PARAMS_ERROR, "文件过大");
        String excelSuffix = FileUtil.getSuffix(file.getOriginalFilename());
        final List<String> ALLOWED_SUFFIX_LIST = List.of("xlsx", "xls");
        if (!ALLOWED_SUFFIX_LIST.contains(excelSuffix)) {
            throw new BusinessException(ErrorCodeEnum.PARAMS_ERROR, "文件格式错误");
        }
        // 3. 限流
        final String IDENTIFICATION = "generateChart" + loginUser.getId();
        redisLimiterManager.doRateLimit(IDENTIFICATION);
        // 4. 构造用户输入
        StringBuilder userInput = new StringBuilder();
        userInput.append("分析需求").append("\n");
        String userGoal = chartRequest.getGoal();
        if (StrUtil.isNotBlank(chartRequest.getChartType())) {
            userGoal += "，请使用" + chartRequest.getChartType();
        }
        userInput.append(userGoal).append("\n");
        userInput.append("原始数据：").append("\n");
        String csvData = ExcelUtils.excelToCsv(file); // 压缩后的数据
        userInput.append(csvData).append("\n");
        // 5. 先保存到数据库
        Chart chart = new Chart();
        chart.setName(chartRequest.getName());
        chart.setGoal(userGoal);
        chart.setChartData(csvData);
        chart.setChartType(chartRequest.getChartType());
        chart.setStatus(ChartStatusEnum.WAIT.getValue());
        chart.setUserId(loginUser.getId());
        boolean saveResult = this.save(chart);
        ThrowUtils.throwIf(!saveResult, ErrorCodeEnum.SYSTEM_ERROR, "图表保存失败");
        // 6. 线程池异步调用 AI, 处理返回结果
        CompletableFuture.runAsync(() -> {
            try {
                // 先设置状态为执行中
                Chart runningChart = new Chart();
                runningChart.setStatus(ChartStatusEnum.RUNNING.getValue());
                runningChart.setId(chart.getId());
                boolean runningResult = this.updateById(runningChart);
                if (BooleanUtil.isFalse(runningResult)) {
                    // running 状态更新失败, 状态改为 failed
                    this.handleStatusError(chart.getId(), "running 状态更改失败");
                    return;
                }
                // 调用 AI 获得结果
                String AIResponse = aiManager.doChat(userInput.toString());
                String[] splits = AIResponse.split("【【【【【");
                if (splits.length < 3) {
                    // AI 生成错误, 状态改为 failed
                    this.handleStatusError(chart.getId(), "AI 生成错误");
                    return;
                }
                String generateChartCode = splits[1].trim(); // 图表代码
                String generateResult = splits[2].trim(); // 分析结论
                // 保存生成结果到数据库
                Chart generateChartResult = new Chart();
                generateChartResult.setId(chart.getId());
                generateChartResult.setGenerateChart(generateChartCode);
                generateChartResult.setGenerateResult(generateResult);
                generateChartResult.setStatus(ChartStatusEnum.SUCCEED.getValue());
                boolean saved = this.updateById(generateChartResult);
                if (BooleanUtil.isFalse(saved)) {
                    // 保存失败, 状态改为 failed
                    this.handleStatusError(chart.getId(), "保存信息失败");
                }
            } catch (Exception e) {
                log.error("异步任务执行错误", e);
                this.handleStatusError(chart.getId(), "系统异常" + e.getMessage());
            }
        }, threadPoolExecutor);
        // 7. 返回结果
        GenerateResponse response = new GenerateResponse();
        response.setChartId(chart.getId());
        return response;
    }

    /**
     * 处理 failed 状态
     *
     * @param chartId        图表 id
     * @param executeMessage 执行信息
     */
    private void handleStatusError(Long chartId, String executeMessage) {
        Chart chart = new Chart();
        chart.setId(chartId);
        chart.setStatus(ChartStatusEnum.FAILED.getValue());
        chart.setExecuteMessage(executeMessage);
        boolean result = this.updateById(chart);
        if (!result) {
            log.error("更新图表状态失败");
        }
    }
}




