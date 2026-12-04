package com.jay.market.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("`user`")
public class User {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String name;

    private BigDecimal balance;

    private LocalDateTime createdAt;
}
