package com.zbc.utils;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.text.csv.CsvWriter;
import cn.hutool.core.util.ObjUtil;
import cn.idev.excel.FastExcel;
import cn.idev.excel.support.ExcelTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.StringWriter;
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
        // 1. 从用户上传文件读取数据
        List<Map<Integer, String>> list = null;
        try {
            list = FastExcel.read(multipartFile.getInputStream())
                    .excelType(ExcelTypeEnum.XLSX) // 上传文件的类型
                    .sheet() // 默认读取第一个 sheet
                    .headRowNumber(0) // 设置表头所在的行号
                    .doReadSync(); // 同步读取
        } catch (IOException e) {
            log.error("excel 转 csv 失败");
        }
        if (CollUtil.isEmpty(list)) {
            return "";
        }
        StringWriter stringWriter = new StringWriter(); // 写入内存
        CsvWriter writer = new CsvWriter(stringWriter);
        try {
            List<List<String>> csvRows = list.stream()
                    .map(everyMap -> everyMap.values()
                            .stream()
                            .map(value -> ObjUtil.isNull(value) ? "" : value)
                            .collect(Collectors.toList()))
                    .collect(Collectors.toList());
            writer.write(csvRows);
        } finally {
            IoUtil.close(writer);
        }
        return stringWriter.toString();
    }

}
