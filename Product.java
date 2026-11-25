public class Product {
    private final int id;
    private final int sellerId;
  private String name;        // 商品名
  private double price;       // 单价
   private int stock;          // 库存
   private String status;      // 状态："ON_SALE" 在售 / "OFF_SALE" 下架

    @Override
    public String toString() {
        return id + name + "（" + status + "），单价 " + price
                + "，库存 " + stock + "，卖家 #" + sellerId;
    }

    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getStatus() { return status; }
    public int getId() { return id; }
    public int getSellerId() { return sellerId; }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("库存不能为负：" + stock);
        }
        this.stock = stock;
    }

    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("单价必须大于 0：" + price);
        }
        this.price = price;
    }

    public void setStatus(String status) {
        if (!"ON_SALE".equals(status) && !"OFF_SALE".equals(status)) {
            throw new IllegalArgumentException("状态只能是 ON_SALE 或 OFF_SALE：" + status);
        }
        this.status = status;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("商品名不能为空");
        }
        this.name = name;
    }

    public Product(String name, double price, int stock, String status, int sellerId) {
        this.id = 0;
        this.sellerId = sellerId;
        setName(name);
        setPrice(price);
        setStock(stock);
        setStatus(status);
    }

    public Product(int id, String name, double price, int stock, String status,int sellerId) {
        this.id = id;
        this.sellerId = sellerId;
        setName(name);
        setPrice(price);
        setStock(stock);
        setStatus(status);
    }

    public boolean isNew() {
        return id == 0;
    }
}


