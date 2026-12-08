package com.jay.market.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jay.market.entity.Product;
import com.jay.market.entity.User;
import com.jay.market.query.ProductQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 连的是 secondhand_market_test 库（见 application-test.yml），不碰开发库。
 * @Transactional 让每个测试方法结束后自动回滚，所以库跑完还是空的。
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProductMapperTest {

    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private UserMapper userMapper;

    /** 每个测试先造一个卖家——product.seller_id 有外键，不能凭空写 */
    private Integer sellerId;

    @BeforeEach
    void setUp() {
        User seller = new User();
        seller.setName("测试卖家");
        seller.setBalance(BigDecimal.ZERO);
        userMapper.insert(seller);
        sellerId = seller.getId();
    }

    private Product newProduct(String name, String price, int stock) {
        Product p = new Product();
        p.setName(name);
        p.setPrice(new BigDecimal(price));
        p.setStock(stock);
        p.setStatus("OFF_SALE");
        p.setSellerId(sellerId);
        return p;
    }

    private void insertProduct(String name, String price, int stock) {
        productMapper.insert(newProduct(name, price, stock));
    }

    @Test
    @DisplayName("按 id 查商品：字段全部映射正确")
    void selectById() {
        Product p = newProduct("手机", "1999.00", 5);
        productMapper.insert(p);

        Product found = productMapper.selectById(p.getId());

        assertNotNull(found);
        assertEquals("手机", found.getName());
        assertEquals(new BigDecimal("1999.00"), found.getPrice());
        assertEquals(5, found.getStock());
        assertEquals("OFF_SALE", found.getStatus());
        assertEquals(sellerId, found.getSellerId(), "seller_id 应该自动映射到 sellerId");
    }

    @Test
    @DisplayName("新增商品：主键自动回填")
    void insert() {
        Product p = newProduct("测试商品", "88.00", 3);

        assertNull(p.getId(), "新建时 id 应该是 null");

        productMapper.insert(p);

        assertNotNull(p.getId(), "插入后框架应该把生成的主键填回来");
        assertTrue(p.getId() > 0);
    }

    @Test
    @DisplayName("关键词搜索：只返回名字包含它的")
    void search_keyword() {
        insertProduct("九成新手机", "2999", 1);
        insertProduct("二手耳机", "199", 1);
        insertProduct("手机壳", "19", 1);

        ProductQuery q = new ProductQuery();
        q.setKeyword("手机");

        IPage<Product> page = productMapper.search(q, new Page<>(1, 10));

        assertEquals(2, page.getTotal(), "名字带「手机」的有两件");
    }

    @Test
    @DisplayName("分页：每页 2 条，第 2 页拿到第 3、4 条")
    void search_pagination() {
        for (int i = 1; i <= 5; i++) {
            insertProduct("测试商品" + i, "100", 1);
        }
        ProductQuery q = new ProductQuery();
        q.setKeyword("测试商品");

        IPage<Product> page = productMapper.search(q, new Page<>(2, 2));

        assertEquals(5, page.getTotal(), "总共 5 条");
        assertEquals(3, page.getPages(), "每页 2 条，5 条是 3 页");
        assertEquals(2, page.getRecords().size(), "第 2 页有 2 条");
        assertEquals("测试商品3", page.getRecords().get(0).getName(), "第 2 页第一条是商品3");
    }

    @Test
    @DisplayName("价格区间")
    void search_priceRange() {
        insertProduct("便宜货", "50", 1);
        insertProduct("中等货", "500", 1);
        insertProduct("贵货", "5000", 1);

        ProductQuery q = new ProductQuery();
        q.setMinPrice(new BigDecimal("100"));
        q.setMaxPrice(new BigDecimal("1000"));

        IPage<Product> page = productMapper.search(q, new Page<>(1, 10));

        assertEquals(1, page.getTotal());
        assertEquals("中等货", page.getRecords().get(0).getName());
    }

    @Test
    @DisplayName("一个条件都不填：不报错，正常返回")
    void search_noCondition() {
        IPage<Product> page = productMapper.search(new ProductQuery(), new Page<>(1, 100));

        assertTrue(page.getTotal() >= 0, "空条件应该能执行，不该报 SQL 语法错");
        assertEquals(100, page.getSize());
    }

    @Test
    @DisplayName("注入串当普通文字处理")
    void search_injection() {
        insertProduct("手机", "2999", 1);

        ProductQuery q = new ProductQuery();
        q.setKeyword("' OR '1'='1");

        IPage<Product> page = productMapper.search(q, new Page<>(1, 10));

        assertEquals(0, page.getTotal(), "注入串被当成普通文字，匹配不到任何商品");
    }
}
