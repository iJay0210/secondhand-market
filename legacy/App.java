import java.util.List;

public class App {
    public static void main(String[] args) {
        ProductService products = new ProductService();
        OrderService orders = new OrderService();
        UserRepository users = new UserRepository();

        System.out.println("=== 1. 先建三个人（卖家 + 买家 + 穷买家）===");
        User seller = users.save(new User("张三", 0.0));
        User buyer = users.save(new User("李四", 10000.0));
        User poor = users.save(new User("王五", 100.0));
        System.out.println("卖家：" + seller);
        System.out.println("买家：" + buyer);
        System.out.println("穷买家：" + poor);

        System.out.println();
        System.out.println("=== 2. 张三上架三个商品（C）===");
        Product p1 = products.create("手机", 2999.0, 5, seller.getId());
        Product p2 = products.create("耳机", 199.0, 10, seller.getId());
        Product p3 = products.create("笔记本", 4999.0, 0, seller.getId());
        System.out.println("新建：" + p1);
        System.out.println("新建：" + p2);
        System.out.println("新建：" + p3);

        System.out.println();
        System.out.println("=== 3. 李四想改张三的商品价格，应该被拦住 ===");
        try {
            products.changePrice(p1.getId(), buyer.getId(), 1.0);
        } catch (BusinessException e) {
            System.out.println("拦住了：" + e.getMessage());
        }

        System.out.println();
        System.out.println("=== 4. 李四想上架张三的商品，应该被拦住 ===");
        try {
            products.putOnSale(p1.getId(), buyer.getId());
        } catch (BusinessException e) {
            System.out.println("拦住了：" + e.getMessage());
        }

        System.out.println();
        System.out.println("=== 5. 张三改自己的商品价格，可以 ===");
        products.changePrice(p2.getId(), seller.getId(), 159.0);
        System.out.println("耳机现在：" + products.findById(p2.getId()));

        System.out.println();
        System.out.println("=== 6. 没上架时下单，应该被拦住 ===");
        try {
            orders.placeOrder(buyer.getId(), p1.getId(), 1);
        } catch (BusinessException e) {
            System.out.println("拦住了：" + e.getMessage());
        }

        System.out.println();
        System.out.println("=== 7. 张三上架后再下单（U）===");
        products.putOnSale(p1.getId(), seller.getId());
        products.putOnSale(p2.getId(), seller.getId());
        products.putOnSale(p3.getId(), seller.getId());

        int orderId = orders.placeOrder(buyer.getId(), p1.getId(), 2);
        System.out.println("下单成功，订单号 " + orderId);
        System.out.println("手机现在：" + products.findById(p1.getId()));
        System.out.println("李四现在：" + users.findById(buyer.getId()));

        System.out.println();
        System.out.println("=== 8. 删除（D）：库存为 0 的笔记本能删 ===");
        products.delete(p3.getId(), seller.getId());
        System.out.println("删掉笔记本后，还有 " + products.listAll().size() + " 个商品");

        System.out.println();
        System.out.println("=== 9. 删不掉的情况：库存还有 ===");
        try {
            products.delete(p1.getId(), seller.getId());
        } catch (BusinessException e) {
            System.out.println("拦住了：" + e.getMessage());
        }

        System.out.println();
        System.out.println("=== 10. 查不到的情况 ===");
        try {
            products.delete(999, seller.getId());
        } catch (BusinessException e) {
            System.out.println("拦住了：" + e.getMessage());
        }

        System.out.println();
        System.out.println("=== 11. 余额不足的情况 ===");
        try {
            orders.placeOrder(poor.getId(), p1.getId(), 1);
        } catch (BusinessException e) {
            System.out.println("拦住了：" + e.getMessage());
        }
        System.out.println("王五的钱没少：" + users.findById(poor.getId()));

        System.out.println();
        System.out.println("=== 12. 李四的订单 ===");
        List<Order> mine = orders.findMyOrders(buyer.getId());
        for (Order o : mine) {
            System.out.println(o);
        }
        System.out.println("共 " + mine.size() + " 张订单");

        System.out.println();
        System.out.println("=== 13. 张三发布的商品 ===");
        List<Product> selling = products.findMyProducts(seller.getId());
        for (Product p : selling) {
            System.out.println(p);
        }
        System.out.println("共 " + selling.size() + " 件");

        System.out.println();
        System.out.println("=== 14. 全部商品（R）===");
        for (Product p : products.listAll()) {
            System.out.println(p);
        }
    }
}
