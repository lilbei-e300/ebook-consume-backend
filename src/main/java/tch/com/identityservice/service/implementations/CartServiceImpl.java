package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tch.com.identityservice.dto.cart.AddToCartRequest;
import tch.com.identityservice.dto.cart.CartDto;
import tch.com.identityservice.dto.cart.CartItemDto;
import tch.com.identityservice.dto.cart.UpdateCartItemRequest;
import tch.com.identityservice.entity.Cart;
import tch.com.identityservice.entity.CartItem;
import tch.com.identityservice.entity.Product;
import tch.com.identityservice.entity.ProductImage;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.exception.ApplicationException;
import tch.com.identityservice.exception.ResourceNotFoundException;
import tch.com.identityservice.repository.CartItemRepository;
import tch.com.identityservice.repository.CartRepository;
import tch.com.identityservice.repository.ProductRepository;
import tch.com.identityservice.service.CartService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public CartDto getCart(User user) {
        Cart cart = getOrCreateCart(user);
        return convertToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto addToCart(User user, AddToCartRequest request) {
        // Tìm sản phẩm
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy sản phẩm với ID: " + request.getProductId()));

        // Kiểm tra số lượng sản phẩm có sẵn
        if (product.getStock() < request.getQuantity()) {
            throw new ApplicationException("Không đủ số lượng sản phẩm. Hiện có: " + product.getStock());
        }

        // Lấy hoặc tạo mới giỏ hàng và lưu ngay để có ID
        Cart cart = getOrCreateCart(user);

        // Đảm bảo cart đã được lưu và có ID
        if (cart.getId() == null) {
            cart = cartRepository.save(cart);
        }

        Integer cartId = cart.getId();
        Integer productId = product.getId();

        // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa bằng ID
        if (cartItemRepository.existsByCartIdAndProductId(cartId, productId)) {
            // Lấy mặt hàng hiện có
            CartItem existingItem = cartItemRepository.findByCartIdAndProductId(cartId, productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm trong giỏ hàng"));

            // Cập nhật số lượng
            int newQuantity = existingItem.getQuantity() + request.getQuantity();

            // Kiểm tra số lượng mới
            if (product.getStock() < newQuantity) {
                throw new ApplicationException("Không đủ số lượng sản phẩm. Hiện có: " + product.getStock()
                        + ", trong giỏ hàng: " + existingItem.getQuantity());
            }

            existingItem.setQuantity(newQuantity);
            cartItemRepository.save(existingItem);
        } else {
            // Tạo mới một CartItem
            CartItem newItem = CartItem.builder()
                    .product(product)
                    .quantity(request.getQuantity())
                    .price(product.getPrice())
                    .build();

            // Đặt cart cho item
            newItem.setCart(cart);

            // Lưu item mới vào database
            cartItemRepository.save(newItem);
        }

        // Tải lại giỏ hàng từ cơ sở dữ liệu để đảm bảo tất cả các mối quan hệ được tải
        cart = cartRepository.findById(cartId).orElseThrow();

        // Cập nhật tổng tiền
        updateCartTotal(cart);
        cart = cartRepository.save(cart);

        return convertToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto updateCartItem(User user, Integer productId, UpdateCartItemRequest request) {
        // Tìm giỏ hàng hiện có
        Cart cart = getCartOrThrow(user);
        Integer cartId = cart.getId();

        // Kiểm tra xem sản phẩm có tồn tại trong giỏ hàng không
        if (!cartItemRepository.existsByCartIdAndProductId(cartId, productId)) {
            throw new ResourceNotFoundException("Không tìm thấy sản phẩm này trong giỏ hàng");
        }

        // Tìm sản phẩm
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + productId));

        // Kiểm tra số lượng sản phẩm có sẵn
        if (product.getStock() < request.getQuantity()) {
            throw new ApplicationException("Không đủ số lượng sản phẩm. Hiện có: " + product.getStock());
        }

        // Cập nhật số lượng
        cartItemRepository.updateQuantityByCartIdAndProductId(cartId, productId, request.getQuantity());

        // Tải lại giỏ hàng từ cơ sở dữ liệu
        cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Giỏ hàng không tồn tại"));

        // Cập nhật tổng tiền
        updateCartTotal(cart);
        cart = cartRepository.save(cart);

        return convertToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto removeFromCart(User user, Integer productId) {
        // Tìm giỏ hàng hiện có
        Cart cart = getCartOrThrow(user);
        Integer cartId = cart.getId();

        // Kiểm tra xem sản phẩm có tồn tại trong giỏ hàng không
        if (!cartItemRepository.existsByCartIdAndProductId(cartId, productId)) {
            throw new ResourceNotFoundException("Không tìm thấy sản phẩm này trong giỏ hàng");
        }

        // Xóa mặt hàng khỏi giỏ hàng
        cartItemRepository.deleteByCartIdAndProductId(cartId, productId);

        // Tải lại giỏ hàng từ cơ sở dữ liệu
        cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Giỏ hàng không tồn tại"));

        // Cập nhật tổng tiền
        updateCartTotal(cart);
        cart = cartRepository.save(cart);

        return convertToCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto clearCart(User user) {
        // Tìm giỏ hàng hiện có
        Cart cart = getCartOrThrow(user);
        Integer cartId = cart.getId();

        // Xóa tất cả các mặt hàng
        cartItemRepository.deleteByCart(cart);

        // Tải lại giỏ hàng từ cơ sở dữ liệu
        cart = cartRepository.findById(cartId).orElseThrow();

        // Đặt lại tổng tiền
        cart.setTotalAmount(BigDecimal.ZERO);
        cart = cartRepository.save(cart);

        return convertToCartDto(cart);
    }

    /**
     * Tìm giỏ hàng của người dùng hoặc tạo mới nếu chưa có
     */
    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .user(user)
                            .totalAmount(BigDecimal.ZERO)
                            .items(new ArrayList<>())
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    /**
     * Tìm giỏ hàng của người dùng hoặc ném ngoại lệ nếu không tồn tại
     */
    private Cart getCartOrThrow(User user) {
        return cartRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Giỏ hàng không tồn tại"));
    }

    /**
     * Cập nhật tổng số tiền trong giỏ hàng
     */
    private void updateCartTotal(Cart cart) {
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart.getItems()) {
            BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            total = total.add(itemTotal);
        }

        cart.setTotalAmount(total);
    }

    /**
     * Chuyển đổi đối tượng Cart thành CartDto
     */
    private CartDto convertToCartDto(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream()
                .map(item -> CartItemDto.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .productImage(getFirstProductImageUrl(item.getProduct()))
                        .farmerName(item.getProduct().getFarmer() != null ? item.getProduct().getFarmer().getFarmName()
                                : null)
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .totalPrice(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                        .createdAt(item.getCreatedAt())
                        .updatedAt(item.getUpdatedAt())
                        .build())
                .collect(Collectors.toList());

        return CartDto.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .items(itemDtos)
                .totalAmount(cart.getTotalAmount())
                .totalItems(itemDtos.size())
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }

    /**
     * Lấy URL hình ảnh đầu tiên của sản phẩm
     */
    private String getFirstProductImageUrl(Product product) {
        return product.getImages().stream()
                .findFirst()
                .map(ProductImage::getImageUrl)
                .orElse(null);
    }
}