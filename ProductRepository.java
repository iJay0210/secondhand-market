import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository {

    public Product save(Product p) {
        try (Connection conn = DbUtil.getConnection()) {
            return save(conn, p);
        } catch (SQLException e) {
            throw new RuntimeException("保存商品失败", e);
        }
    }

    public Product findById(int id) {
        try (Connection conn = DbUtil.getConnection()) {
            return findById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("查询商品失败", e);
        }
    }

    public List<Product> findAll() {
        try (Connection conn = DbUtil.getConnection()) {
            return findAll(conn);
        } catch (SQLException e) {
            throw new RuntimeException("查询商品列表失败", e);
        }
    }

    public void deleteById(int id) {
        try (Connection conn = DbUtil.getConnection()) {
            deleteById(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("删除商品失败", e);
        }
    }

    public int count() {
        try (Connection conn = DbUtil.getConnection()) {
            return count(conn);
        } catch (SQLException e) {
            throw new RuntimeException("统计商品数量失败", e);
        }
    }

    public Product save(Connection conn, Product p) throws SQLException {
        if (p.isNew()) {
            return insert(conn, p);
        }
        update(conn, p);
        return p;
    }

    public List<Product> findBySellerId(int sellerId) {
        try (Connection conn = DbUtil.getConnection()) {
            return findBySellerId(conn, sellerId);
        } catch (SQLException e) {
            throw new RuntimeException("查询商品失败", e);
        }
    }

    public List<Product> findBySellerId(Connection conn, int sellerId) throws SQLException {
        String sql = "SELECT id, name, price, stock, status, seller_id FROM product "
                + "WHERE seller_id = ? ORDER BY id";
        List<Product> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sellerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toProduct(rs));
                }
            }
        }
        return list;
    }

    public Product findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT id, name, price, stock, status,seller_id FROM product WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return toProduct(rs);
                }
            }
        }
        throw new BusinessException("商品不存在：id=" + id);
    }

    public List<Product> findAll(Connection conn) throws SQLException {
        String sql = "SELECT id, name, price, stock, status,seller_id FROM product ORDER BY id";
        List<Product> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(toProduct(rs));
            }
        }
        return list;
    }

    public void deleteById(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new BusinessException("要删的商品不存在：id=" + id);
            }
        }
    }

    public int count(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM product";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** 扣库存。返回 false 表示库存不够，一行都没扣到 */
    public boolean deductStock(Connection conn, int productId, int qty) throws SQLException {
        String sql = "UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, productId);
            ps.setInt(3, qty);
            return ps.executeUpdate() > 0;
        }
    }

    private Product insert(Connection conn, Product p) throws SQLException {
        String sql = "INSERT INTO product (name, price, stock, status,seller_id) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getName());
            ps.setBigDecimal(2, BigDecimal.valueOf(p.getPrice()));
            ps.setInt(3, p.getStock());
            ps.setString(4, p.getStatus());
            ps.setInt(5, p.getSellerId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return new Product(id, p.getName(), p.getPrice(), p.getStock(), p.getStatus(),p.getSellerId());
                }
            }
        }
        throw new IllegalStateException("插入成功了，但数据库没返回生成的 id");
    }

    private void update(Connection conn, Product p) throws SQLException {
        String sql = "UPDATE product SET name = ?, price = ?, stock = ?, status = ?, seller_id = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setBigDecimal(2, BigDecimal.valueOf(p.getPrice()));
            ps.setInt(3, p.getStock());
            ps.setString(4, p.getStatus());
            ps.setInt(5, p.getSellerId());
            ps.setInt(6, p.getId());
            if (ps.executeUpdate() == 0) {
                throw new BusinessException("商品不存在：id=" + p.getId());
            }
        }
    }

    private Product toProduct(ResultSet rs) throws SQLException {
        return new Product(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getBigDecimal("price").doubleValue(),
                rs.getInt("stock"),
                rs.getString("status"),
                rs.getInt("seller_id"));
    }
    public void addStock(Connection conn, int productId, int qty) throws SQLException {
        String sql = "UPDATE product SET stock = stock + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setInt(2, productId);
            if (ps.executeUpdate() == 0) {
                throw new BusinessException("商品不存在：id=" + productId);
            }
        }
    }

    public List<Product> search(Connection conn,ProductQuery q) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT id, name, price, stock, status, seller_id FROM product"
                + buildWhere(q, params)
                + " ORDER BY id LIMIT ? OFFSET ?";
        params.add(q.getPageSize());
        params.add((q.getPage() - 1) * q.getPageSize());

        List<Product> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(toProduct(rs));
                }
            }
        }
        return list;
    }

    public int countSearch(Connection conn,ProductQuery q) throws SQLException {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM product" + buildWhere(q, params);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private String buildWhere(ProductQuery q, List<Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1 = 1");

        if (q.getKeyword() != null &&  !q.getKeyword().trim().isEmpty()) {
            where.append(" AND name LIKE ?");
            params.add("%" + q.getKeyword().trim() + "%");
        }
        if (q.getMinPrice() != null) {
            where.append(" AND price >= ?");
            params.add(q.getMinPrice());
        }
        if (q.getMaxPrice() != null) {
            where.append(" AND price <= ?");
            params.add(q.getMaxPrice());
        }
        if (q.getSellerId() != null) {
            where.append(" AND seller_id = ?");
            params.add(q.getSellerId());
        }
        return where.toString();
    }

    private void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }
}