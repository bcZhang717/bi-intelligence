package com.zbc.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zbc.model.entity.Chart;
import com.zbc.service.ChartService;
import com.zbc.mapper.ChartMapper;
import org.springframework.stereotype.Service;


@Service
public class ChartServiceImpl extends ServiceImpl<ChartMapper, Chart> implements ChartService {

}




