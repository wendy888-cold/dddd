package com.medicine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.medicine.entity.Stock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 库存Mapper
 */
@Mapper
public interface StockMapper extends BaseMapper<Stock> {
    List<Stock> selectNearExpiryStocks(@Param("days") Integer days);
    List<Stock> selectExpiredStocks();
}


