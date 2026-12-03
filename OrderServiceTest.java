import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class OrderServiceTest {

    private OrderService service;
    private UserRepository users;
    private ProductRepository products;
    private ProductService productSvc;


    @BeforeEach
    void setUp() throws Exception {
        service = new OrderService();
        users = new UserRepository();
        products = new ProductRepository();
        productSvc = new ProductService();

        try (Connection conn = DbUtil.getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM order_item");
            st.executeUpdate("DELETE FROM `order`");
            st.executeUpdate("DELETE FROM product");     // ← 新增，商品引用用户，要先删
            st.executeUpdate("DELETE FROM `user`");
            st.executeUpdate("INSERT INTO `user` (id, name, balance) VALUES (1, '卖家', 0.00)");
            st.executeUpdate("INSERT INTO product (id, name, price, stock, status, seller_id) "
                    + "VALUES (1, '手机', 2999.00, 5, 'ON_SALE', 1)");
        }
    }

    @Test
    @DisplayName("正常下单：库存减 2，余额减 5998")
    void placeOrder_ok() {
        User u = users.save(new User("测试用户", 10000.00));

        int orderId = service.placeOrder(u.getId(), 1, 2);

        assertTrue(orderId > 0, "应该拿到订单号");
        assertEquals(3, products.findById(1).getStock(), "库存 5 减 2 应剩 3");
        assertEquals(4002.00, users.findById(u.getId()).getBalance(), 0.001, "余额 10000 减 5998");
    }

    @Test
    @DisplayName("商品未上架，抛BusinessException")
    void placeOrder_notOnSale() throws Exception {
        User u = users.save(new User("测试用户", 10000.00));
        try (Connection conn = DbUtil.getConnection();Statement st = conn.createStatement()) {
            st.executeUpdate("UPDATE product SET status = 'OFF_SALE' WHERE id = 1");
        }
        assertThrows(BusinessException.class, () -> service.placeOrder(u.getId(), 1, 1));
        assertEquals(5,products.findById(1).getStock(),"没下单成功，库存不该变");
    }

    @Test
    @DisplayName("库存不足：抛异常，库存和余额都不变")
    void placeOrder_notEnoughStock() {
        User u = users.save(new User("测试用户", 10000000.00));

            assertThrows(BusinessException.class,
                () -> service.placeOrder(u.getId(), 1, 999));

        assertEquals(5, products.findById(1).getStock(), "回滚了，库存应该还是 5");
        assertEquals(10000000.00, users.findById(u.getId()).getBalance(), 0.001, "回滚了，余额应该不变");
    }

    @Test
    @DisplayName("余额不足：抛异常，库存和余额都不变")
    void placeOrder_notEnoughBalance() {
        User u = users.save(new User("穷用户", 100.00));

        assertThrows(BusinessException.class,
                () -> service.placeOrder(u.getId(), 1, 1));

        assertEquals(5, products.findById(1).getStock(), "回滚了，库存应该还是 5");
        assertEquals(100.00, users.findById(u.getId()).getBalance(), 0.001, "余额应该还是 100");
    }

    @Test
    @DisplayName("用户不存在：抛异常")
    void placeOrder_userNotFound() {
        assertThrows(BusinessException.class,
                () -> service.placeOrder(99999, 1, 1));
    }

    @Test
    @DisplayName("查我的订单：下两单就返回两张")
    void findMyOrders_twoOrders() {
        User u = users.save(new User("测试用户", 20000.00));
        service.placeOrder(u.getId(), 1, 1);
        service.placeOrder(u.getId(), 1, 1);

        List<Order> list = service.findMyOrders(u.getId());

        assertEquals(2, list.size(), "买了两单应该有两条记录");
        for (Order o : list) {
            assertEquals(1, o.getItems().size(), "每张订单都该有 1 条明细");
        }
    }

    @Test
    @DisplayName("查我的订单：没买过返回空列表，不抛异常")
    void findMyOrders_empty() {
        User u = users.save(new User("新人", 1000.00));

        List<Order> list = service.findMyOrders(u.getId());

        assertNotNull(list);
        assertTrue(list.isEmpty(), "没买过应该是空列表");
    }

    @Test
    @DisplayName("取消订单：库存退回去、钱退回去、状态变 CANCELLED")
    void cancelOrder_ok() {
        User u = users.save(new User("测试用户", 10000.00));
        int orderId = service.placeOrder(u.getId(), 1, 2);

        assertEquals(3, products.findById(1).getStock(), "下单后库存 5-2=3");
        assertEquals(4002.00, users.findById(u.getId()).getBalance(), 0.001, "下单后余额 10000-5998");

        service.cancelOrder(u.getId(), orderId);

        assertEquals(5, products.findById(1).getStock(), "取消后库存回到 5");
        assertEquals(10000.00, users.findById(u.getId()).getBalance(), 0.001, "取消后余额回到 10000");

        List<Order> list = service.findMyOrders(u.getId());
        assertEquals(1, list.size(), "取消的订单还在，只是状态变了");
        assertEquals("CANCELLED", list.get(0).getStatus(), "状态应该是 CANCELLED");
    }

    @Test
    @DisplayName("取消别人的订单：抛 BusinessException")
    void cancelOrder_notMine() {
        User a = users.save(new User("甲", 10000.00));
        User b = users.save(new User("乙", 10000.00));
        int orderId = service.placeOrder(a.getId(), 1, 1);

        assertThrows(BusinessException.class, () -> service.cancelOrder(b.getId(), orderId));

        assertEquals(4, products.findById(1).getStock(), "被拦住了，库存不该退");
    }

    @Test
    @DisplayName("取消已取消的订单：抛 BusinessException，不能重复退款")
    void cancelOrder_twice() {
        User u = users.save(new User("测试用户", 10000.00));
        int orderId = service.placeOrder(u.getId(), 1, 2);
        service.cancelOrder(u.getId(), orderId);

        assertThrows(BusinessException.class, () -> service.cancelOrder(u.getId(), orderId));

        assertEquals(5, products.findById(1).getStock(), "第二次取消被拦住，库存还是 5");
        assertEquals(10000.00, users.findById(u.getId()).getBalance(), 0.001, "不能退两次钱");
    }

    @Test
    @DisplayName("下单时把卖家记进订单")
    void placeOrder_recordsSeller() {
        User seller = users.save(new User("卖家", 0.0));
        User buyer = users.save(new User("买家", 10000.00));
        Product p = productSvc.create("手机", 2999.0, 5, seller.getId());
        productSvc.putOnSale(p.getId(), seller.getId());

        service.placeOrder(buyer.getId(), p.getId(), 1);

        assertEquals(seller.getId(),
                service.findMyOrders(buyer.getId()).get(0).getSellerId(),
                "订单上的卖家应该是商品的卖家");
    }

    @Test
    @DisplayName("卖家能查到自己收到的订单，看不到别人的")
    void findMySoldOrders_onlyMine() {
        User a = users.save(new User("卖家甲", 0.0));
        User b = users.save(new User("卖家乙", 0.0));
        User buyer = users.save(new User("买家", 10000.00));

        Product pa = productSvc.create("甲的货", 100.0, 5, a.getId());
        Product pb = productSvc.create("乙的货", 200.0, 5, b.getId());
        productSvc.putOnSale(pa.getId(), a.getId());
        productSvc.putOnSale(pb.getId(), b.getId());

        service.placeOrder(buyer.getId(), pa.getId(), 1);
        service.placeOrder(buyer.getId(), pb.getId(), 1);

        assertEquals(1, service.findMySoldOrders(a.getId()).size(), "甲只收到一单");
        assertEquals("甲的货",
                service.findMySoldOrders(a.getId()).get(0).getItems().get(0).getProductName());
    }

    @Test
    @DisplayName("卖家确认收款：CREATED 变 PAID")
    void confirmPayment_ok() {
        User seller = users.save(new User("卖家", 0.0));
        User buyer = users.save(new User("买家", 10000.00));
        Product p = productSvc.create("手机", 2999.0, 5, seller.getId());
        productSvc.putOnSale(p.getId(), seller.getId());
        int orderId = service.placeOrder(buyer.getId(), p.getId(), 1);

        service.confirmPayment(seller.getId(), orderId);

        assertEquals("PAID", service.findMySoldOrders(seller.getId()).get(0).getStatus());
    }

    @Test
    @DisplayName("买家不能替卖家确认收款")
    void confirmPayment_notMine() {
        User seller = users.save(new User("卖家", 0.0));
        User buyer = users.save(new User("买家", 10000.00));
        Product p = productSvc.create("手机", 2999.0, 5, seller.getId());
        productSvc.putOnSale(p.getId(), seller.getId());
        int orderId = service.placeOrder(buyer.getId(), p.getId(), 1);

        assertThrows(BusinessException.class,
                () -> service.confirmPayment(buyer.getId(), orderId));

        assertEquals("CREATED",
                service.findMyOrders(buyer.getId()).get(0).getStatus(),
                "被拦住了，状态不该变");
    }

    @Test
    @DisplayName("已确认收款的订单不能重复确认")
    void confirmPayment_twice() {
        User seller = users.save(new User("卖家", 0.0));
        User buyer = users.save(new User("买家", 10000.00));
        Product p = productSvc.create("手机", 2999.0, 5, seller.getId());
        productSvc.putOnSale(p.getId(), seller.getId());
        int orderId = service.placeOrder(buyer.getId(), p.getId(), 1);
        service.confirmPayment(seller.getId(), orderId);

        assertThrows(BusinessException.class,
                () -> service.confirmPayment(seller.getId(), orderId));
    }

}