import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OrderRepository {

    private static final String BASE_SQL = "SELECT o.id AS order_id, o.user_id, o.seller_id, o.total, o.created_at, o.status, "
            + "oi.product_id, oi.qty, oi.unit_price, p.name AS product_name "
            + "FROM `order` o "
            + "JOIN order_item oi ON oi.order_id = o.id "
            + "JOIN product p ON p.id = oi.product_id ";


    public List<Order> findByUserId(int userId) {
        try (Connection conn = DbUtil.getConnection()) {
            return findByUserId(conn, userId);
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        }
    }

    public List<Order> findByUserId(Connection conn, int userId) throws SQLException {
        return runQuery(conn,BASE_SQL + "WHERE o.user_id = ? ORDER BY o.id DESC, oi.id",userId);
    }

    public Order findById(Connection conn, int orderId) throws SQLException {
        List<Order> list = runQuery(conn,BASE_SQL + "WHERE o.id = ? ORDER BY oi.id", orderId);
        if (list.isEmpty()) {
            throw new BusinessException("订单不存在： id=" + orderId);
        }
        return list.get(0);
    }

    public void updateStatus(Connection conn, int orderId, String status) throws SQLException {
        String sql = "UPDATE `order` SET status = ? WHERE id = ? ";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            if (ps.executeUpdate() == 0) {
                throw new BusinessException("订单不存在：id=" + orderId);
            }
        }
    }

    private List<Order> runQuery(Connection conn,String sql,int param) throws SQLException  {
        Map<Integer,Order> byId = new LinkedHashMap<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int orderId = rs.getInt("order_id");

                    Order o = byId.get(orderId);
                    if (o == null) {
                        o = new Order(
                                orderId,
                                rs.getInt("user_id"),
                                rs.getInt("seller_id"),
                                rs.getBigDecimal("total").doubleValue(),
                                rs.getString("created_at"),
                                rs.getString("status"));
                        byId.put(orderId, o);
                    }

                    o.addItem(new OrderItem(rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getInt("qty"),
                            rs.getBigDecimal("unit_price").doubleValue()));
                }
            }
        }
        return new ArrayList<>(byId.values());
    }

    public int insertOrder(Connection conn,int userId,int sellerId,double total)throws SQLException {
        String sql = "INSERT INTO `order` (user_id,seller_id, total) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setInt(2, sellerId);
            ps.setBigDecimal(3, BigDecimal.valueOf(total));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new IllegalStateException("输入订单后没拿到 id");
    }

    public void insertItem(Connection conn, int orderId, int productId, int qty, double unitPrice) throws SQLException {
        String sql = "INSERT INTO order_item (order_id, product_id, qty, unit_price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            ps.setBigDecimal(4, BigDecimal.valueOf(unitPrice));
            ps.executeUpdate();
        }
    }

    public List<Order> findBySellerId(int sellerId) {
        try (Connection conn = DbUtil.getConnection()) {
            return findBySellerId(conn, sellerId);
        } catch (SQLException e) {
            throw new RuntimeException("查询订单失败", e);
        }
    }

    public List<Order> findBySellerId(Connection conn, int sellerId) throws SQLException {
        return runQuery(conn, BASE_SQL + "WHERE o.seller_id = ? ORDER BY o.id DESC, oi.id", sellerId);
    }
}
