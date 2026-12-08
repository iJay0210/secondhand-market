package com.jay.market.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jay.market.entity.Product;
import com.jay.market.query.ProductQuery;
import org.apache.ibatis.annotations.Param;


public interface ProductMapper extends BaseMapper<Product> {

    IPage<Product> search(@Param("q") ProductQuery q, IPage<Product> page);
}