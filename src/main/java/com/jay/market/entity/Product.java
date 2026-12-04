package com.jay.market.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

@Data
@TableName("product")
public class Product {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;

    private BigDecimal price;

    private Integer stock;

    private String status;

    private Integer sellerId;

    // ↓ 三处手写，故意不交给 Lombok
    public void setPrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("单价必须大于 0：" + price);
        }
        this.price = price;
    }

    public void setStock(Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("库存不能为负：" + stock);
        }
        this.stock = stock;
    }

    public void setStatus(String status) {
        if (!"ON_SALE".equals(status) && !"OFF_SALE".equals(status)) {
            throw new IllegalArgumentException("状态只能是 ON_SALE 或 OFF_SALE：" + status);
        }
        this.status = status;
    }
}