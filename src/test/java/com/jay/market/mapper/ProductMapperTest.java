package com.jay.market.mapper;

import com.jay.market.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ProductMapperTest {

    @Autowired
    private ProductMapper productMapper;

    @Test
    @DisplayName("按 id 查商品：字段全部映射正确")
    void selectById() {
        Product p = productMapper.selectById(267);

        assertNotNull(p, "库里应该有 id=267 的商品");
        assertEquals("手机", p.getName());
        assertEquals(new BigDecimal("1999.00"), p.getPrice());
        assertEquals(5, p.getStock());
        assertEquals("OFF_SALE", p.getStatus());
        assertEquals(468, p.getSellerId(), "seller_id 应该自动映射到 sellerId");
    }

    @Test
    @DisplayName("新增商品：主键自动回填")
    void insert() {
        Product p = new Product();
        p.setName("测试商品");
        p.setPrice(new BigDecimal("88.00"));
        p.setStock(3);
        p.setStatus("OFF_SALE");
        p.setSellerId(468);

        assertNull(p.getId(), "新建时 id 应该是 null");

        productMapper.insert(p);

        assertNotNull(p.getId(), "插入后框架应该把生成的主键填回来");
        assertTrue(p.getId() > 0);
    }
}