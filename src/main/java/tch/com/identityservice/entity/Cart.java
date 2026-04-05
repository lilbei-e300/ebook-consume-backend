package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity để lưu trữ giỏ hàng của người dùng
 */
@Entity
@Table(name = "carts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cart_id")
    private Integer id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "cart", cascade = { CascadeType.PERSIST, CascadeType.MERGE }, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Thêm một sản phẩm vào giỏ hàng hoặc cập nhật số lượng nếu đã có
     * 
     * @param product  Sản phẩm cần thêm
     * @param quantity Số lượng cần thêm
     * @return CartItem đã thêm hoặc cập nhật
     */
    public CartItem addItem(Product product, int quantity) {
        // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(product.getId())) {
                // Cập nhật số lượng nếu sản phẩm đã có trong giỏ hàng
                item.setQuantity(item.getQuantity() + quantity);
                updateTotalAmount();
                return item;
            }
        }

        // Thêm sản phẩm mới vào giỏ hàng
        CartItem newItem = CartItem.builder()
                .cart(this)
                .product(product)
                .quantity(quantity)
                .price(product.getPrice())
                .build();

        items.add(newItem);
        updateTotalAmount();
        return newItem;
    }

    /**
     * Cập nhật số lượng của một sản phẩm trong giỏ hàng
     * 
     * @param productId ID của sản phẩm cần cập nhật
     * @param quantity  Số lượng mới
     * @return true nếu cập nhật thành công, false nếu sản phẩm không có trong giỏ
     *         hàng
     */
    public boolean updateItemQuantity(Integer productId, int quantity) {
        for (CartItem item : items) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(quantity);
                updateTotalAmount();
                return true;
            }
        }
        return false;
    }

    /**
     * Xóa một sản phẩm khỏi giỏ hàng
     * 
     * @param productId ID của sản phẩm cần xóa
     * @return true nếu xóa thành công, false nếu sản phẩm không có trong giỏ hàng
     */
    public boolean removeItem(Integer productId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId().equals(productId)) {
                items.remove(i);
                updateTotalAmount();
                return true;
            }
        }
        return false;
    }

    /**
     * Xóa tất cả sản phẩm khỏi giỏ hàng
     */
    public void clearCart() {
        items.clear();
        totalAmount = BigDecimal.ZERO;
    }

    /**
     * Cập nhật tổng số tiền trong giỏ hàng
     */
    private void updateTotalAmount() {
        totalAmount = BigDecimal.ZERO;
        for (CartItem item : items) {
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);
        }
    }

    // Thêm helper method để thêm CartItem
    public void addCartItem(CartItem item) {
        items.add(item);
        item.setCart(this);
    }

    // Xóa helper method để xóa CartItem
    public void removeCartItem(CartItem item) {
        items.remove(item);
        item.setCart(null);
    }
}