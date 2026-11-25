import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.Statement;

public class ProductServiceTest {

    private ProductService products;
    private UserRepository users;

    @BeforeEach
    void setUp() throws Exception {
        products = new ProductService();
        users = new UserRepository();

        try (Connection conn = DbUtil.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM order_item");
            st.executeUpdate("DELETE FROM `order`");
            st.executeUpdate("DELETE FROM product");     // 商品引用用户，要先删
            st.executeUpdate("DELETE FROM `user`");
        }
    }

    @Test
    @DisplayName("建商品时带上卖家，查回来还是同一个人")
    void create_setsSeller() {
        User seller = users.save(new User("卖家", 0.0));
        Product p = products.create("手机", 2999.0, 5, seller.getId());

        assertEquals(seller.getId(), products.findById(p.getId()).getSellerId());
    }

    @Test
    @DisplayName("卖家能改自己的价格")
    void changePrice_own() {
        User seller = users.save(new User("卖家", 0.0));
        Product p = products.create("手机", 2999.0, 5, seller.getId());

        products.changePrice(p.getId(), seller.getId(), 1999.0);

        assertEquals(1999.0, products.findById(p.getId()).getPrice(), 0.001);
    }

    @Test
    @DisplayName("别人不能改：抛 BusinessException，价格不变")
    void changePrice_notMine() {
        User seller = users.save(new User("卖家", 0.0));
        User other = users.save(new User("路人", 0.0));
        Product p = products.create("手机", 2999.0, 5, seller.getId());

        assertThrows(BusinessException.class,
                () -> products.changePrice(p.getId(), other.getId(), 1.0));

        assertEquals(2999.0, products.findById(p.getId()).getPrice(), 0.001, "被拦住了，价格不该变");
    }

    @Test
    @DisplayName("卖家不存在：建商品时抛 BusinessException")
    void create_sellerNotFound() {
        assertThrows(BusinessException.class,
                () -> products.create("手机", 2999.0, 5, 99999));
    }

    @Test
    @DisplayName("查我发布的商品：只返回自己的")
    void findMyProducts_onlyMine() {
        User a = users.save(new User("甲", 0.0));
        User b = users.save(new User("乙", 0.0));
        products.create("甲的手机", 100.0, 1, a.getId());
        products.create("甲的耳机", 50.0, 1, a.getId());
        products.create("乙的电脑", 900.0, 1, b.getId());

        assertEquals(2, products.findMyProducts(a.getId()).size(), "甲有两件");
        assertEquals(1, products.findMyProducts(b.getId()).size(), "乙只有一件");
    }

    @Test
    @DisplayName("别人不能上架：抛 BusinessException，状态保持 OFF_SALE")
    void putOnSale_notMine() {
        User seller = users.save(new User("卖家", 0.0));
        User other = users.save(new User("路人", 0.0));
        Product p = products.create("手机", 2999.0, 5, seller.getId());

        assertThrows(BusinessException.class,
                () -> products.putOnSale(p.getId(), other.getId()));

        assertEquals("OFF_SALE", products.findById(p.getId()).getStatus(), "被拦住了，状态不该变");
    }

    @Test
    @DisplayName("别人不能删除：抛 BusinessException，商品还在")
    void delete_notMine() {
        User seller = users.save(new User("卖家", 0.0));
        User other = users.save(new User("路人", 0.0));
        Product p = products.create("清仓商品", 100.0, 0, seller.getId());   // 库存 0，本来能删

        assertThrows(BusinessException.class,
                () -> products.delete(p.getId(), other.getId()));

        assertEquals(1, products.findMyProducts(seller.getId()).size(), "被拦住了，商品应该还在");
    }

    @Test
    @DisplayName("卖家能下架自己的商品")
    void putOffSale_own(){
        User seller = users.save(new User("卖家",0.0));
        Product p = products.create("旧名字",2999.0, 5, seller.getId());

        products.putOnSale(p.getId(), seller.getId());

        products.putOffSale(p.getId(), seller.getId());

        assertEquals("OFF_SALE",products.findById(p.getId()).getStatus());
    }

    @Test
    @DisplayName("改名传空字符串：抛BusinessException, 名字不变")
    void rename_emptyRejected(){
        User seller = users.save(new User("卖家",0.0));
        Product p = products.create("手机",2999.0, 5, seller.getId());

        assertThrows(BusinessException.class,
                () -> products.rename(p.getId(),seller.getId(),"   "));

        assertEquals("手机",products.findById(p.getId()).getName(),"名字不该被清空");
    }

    @Test
    @DisplayName("补货：库存加上去")
    void restock_addsStock() {
        User seller = users.save(new User("卖家", 0.0));
        Product p = products.create("手机", 2999.0, 5, seller.getId());

        products.restock(p.getId(), seller.getId(), 10);

        assertEquals(15, products.findById(p.getId()).getStock(), "5 加 10 应该是 15");
    }

    @Test
    @DisplayName("补货传负数：抛 BusinessException，库存不变")
    void restock_negativeRejected() {
        User seller = users.save(new User("卖家", 0.0));
        Product p = products.create("手机", 2999.0, 5, seller.getId());

        assertThrows(BusinessException.class,
                () -> products.restock(p.getId(), seller.getId(), -100));

        assertEquals(5, products.findById(p.getId()).getStock(), "库存不该被扣掉");
    }

}