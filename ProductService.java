import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ProductService {
    private final ProductRepository repo = new ProductRepository();

    private final UserRepository users = new UserRepository();
    public Product create(String name,double price,int stock,int sellerId){
        users.findById(sellerId);  //只为了校验卖家存在，不用它的返回值
        Product p = new Product(name,price,stock,"OFF_SALE",sellerId);
        return repo.save(p);
    }

    /** 查我发布的商品 */
    public List<Product> findMyProducts(int sellerId) {
        return repo.findBySellerId(sellerId);
    }

    /** 查商品并确认是本人的。不是本人的就抛 */
    private Product requireOwner(int id, int operatorId) {
        Product p = repo.findById(id);
        if (p.getSellerId() != operatorId) {
            throw new BusinessException("这不是你的商品：id=" + id);
        }
        return p;
    }


    public void putOnSale(int id,int operatorId){
        Product p = requireOwner(id, operatorId);
        p.setStatus("ON_SALE");
        repo.save(p);
    }

    public void putOffSale(int id, int operatorId) {
        Product p = requireOwner(id, operatorId);
        p.setStatus("OFF_SALE");
        repo.save(p);
    }

    public void changePrice(int id,int operatorId,double newPrice){
        Product p = requireOwner(id, operatorId);
        p.setPrice(newPrice);
        repo.save(p);
    }
    public void rename(int id,int operatorId,String newName){
        if (newName == null || newName.trim().isEmpty()) {
            throw new BusinessException("商品名不能为空");
        }
        Product p = requireOwner(id, operatorId);
        p.setName(newName);
        repo.save(p);
    }

    public void restock(int id,int operatorId,int addQty){
        if (addQty <= 0) {
            throw new BusinessException("补货数量必须大于0："+addQty);
        }
        Product p = requireOwner(id, operatorId);
        p.setStock(p.getStock() + addQty);
        repo.save(p);
    }

    public void delete(int id,int operatorId){
        Product p = requireOwner(id, operatorId);
        if (p.getStock() > 0) {
            throw new BusinessException(
                    "库存还有" + p.getStock() + "件，不能删：" + p.getName());
        }
            repo.deleteById(id);

    }

    public Product findById(int id){
        return repo.findById(id);
    }

    public List<Product> listAll(){
        return repo.findAll();
    }

    /** 按条件搜索 + 分页 */
    public Page<Product> search(ProductQuery q) {
        if (q.getPage() < 1) {
            q.setPage(1);
        }
        if (q.getPageSize() < 1 || q.getPageSize() > 100) {
            q.setPageSize(10);          // 防止有人一次要一万条
        }
        try (Connection conn = DbUtil.getConnection()) {
            List<Product> items = repo.search(conn, q);
            int total = repo.countSearch(conn, q);
            return new Page<>(items, total, q.getPage(), q.getPageSize());
        } catch (SQLException e) {
            throw new RuntimeException("搜索商品失败", e);
        }
    }



}
