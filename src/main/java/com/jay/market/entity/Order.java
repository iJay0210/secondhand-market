package com.jay.market.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("`order`")
public class Order {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private Integer sellerId;

    private BigDecimal total;

    private LocalDateTime createdAt;

    private String status;

    @TableField(exist = false)
    private List<OrderItem> orderItems;


}
