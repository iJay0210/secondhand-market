import java.util.ArrayList;
import java.util.List;

public class Order {
    private final int id;
    private final int userId;
    private final int sellerId;
    private final double total;
    private final String createdAt;
    private final String status;
    private final List<OrderItem> items = new ArrayList<>();


    public Order(int id, int userId,int sellerId, double total, String createdAt,String status) {
        this.id = id;
        this.userId = userId;
        this.sellerId = sellerId;
        this.total = total;
        this.createdAt = createdAt;
        this.status = status;
    }

    public int getSellerId() {
        return sellerId;
    }
    public int getId() {return id;}
    public int getUserId() {return userId;}
    public double getTotal() {return total;}
    public String getCreatedAt() {return createdAt;}
    public String getStatus() {return status;}

    public List<OrderItem> getItems() {return List.copyOf(items);}

    public void addItem(OrderItem item) {items.add(item);}

    public int getTotalQty(){
        int sum = 0;
        for (OrderItem item : items) {
            sum += item.getQty();
        }
        return sum;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("订单 #").append(id).append("   ").append(createdAt)
                .append("  [").append(status).append("]")
                .append(" 合计 ").append(total);
        for (OrderItem item : items) {
            sb.append("\n").append(item);
        }
        return sb.toString();
    }

}
