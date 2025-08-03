package com.zbc.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 处理 Excel 为 CSV 文件
 */
@Slf4j
public class ExcelUtils {

    /**
     * 将 Excel 转为 CSV
     *
     * @param multipartFile excel 文件
     * @return csv 文件
     */
        public static String excelToCsv(MultipartFile multipartFile) {
            // 读取数据
            List<Map<Integer, String>> list = null;
            try {
                list = EasyExcel.read(multipartFile.getInputStream())
                        .excelType(ExcelTypeEnum.XLSX)
                        .sheet()
                        .headRowNumber(0)
                        .doReadSync();
            } catch (IOException e) {
                log.error("表格处理错误", e);
            }
            if (CollUtil.isEmpty(list)) {
                return "";
            }
            // 转换为 csv
            StringBuilder stringBuilder = new StringBuilder();
            // 读取表头
            LinkedHashMap<Integer, String> headerMap = (LinkedHashMap) list.get(0);
            List<String> headerList = headerMap.values().stream().filter(ObjectUtils::isNotEmpty).collect(Collectors.toList());
            stringBuilder.append(StrUtil.join(",", headerList)).append("\n");
            // 读取数据
            for (int i = 1; i < list.size(); i++) {
                LinkedHashMap<Integer, String> dataMap = (LinkedHashMap) list.get(i);
                List<String> dataList = dataMap.values().stream().filter(ObjectUtils::isNotEmpty).collect(Collectors.toList());
                stringBuilder.append(StrUtil.join(",", dataList)).append("\n");
            }
            return stringBuilder.toString();
        }

}
