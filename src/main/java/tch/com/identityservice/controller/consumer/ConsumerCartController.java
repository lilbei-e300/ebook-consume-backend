package tch.com.identityservice.controller.consumer;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.ApiResponse;
import tch.com.identityservice.dto.cart.AddToCartRequest;
import tch.com.identityservice.dto.cart.CartDto;
import tch.com.identityservice.dto.cart.UpdateCartItemRequest;
import tch.com.identityservice.entity.User;
import tch.com.identityservice.service.CartService;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Consumer Cart API", description = "API để quản lý giỏ hàng của người tiêu dùng")
public class ConsumerCartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Lấy thông tin giỏ hàng", description = "Lấy thông tin giỏ hàng hiện tại của người dùng")
    public ResponseEntity<ApiResponse<CartDto>> getCart(@AuthenticationPrincipal User user) {
        log.info("Lấy giỏ hàng cho người dùng: {}", user.getUsername());
        CartDto cart = cartService.getCart(user);
        return ResponseEntity.ok(ApiResponse.success(cart));
    }

    @PostMapping("/items")
    @Operation(summary = "Thêm sản phẩm vào giỏ hàng", description = "Thêm một sản phẩm mới vào giỏ hàng hoặc cập nhật số lượng nếu đã có")
    public ResponseEntity<ApiResponse<CartDto>> addToCart(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddToCartRequest request) {
        log.info("Thêm sản phẩm vào giỏ hàng: userId={}, productId={}, quantity={}",
                user.getId(), request.getProductId(), request.getQuantity());
        CartDto updatedCart = cartService.addToCart(user, request);
        return ResponseEntity.ok(ApiResponse.success(updatedCart));
    }

    @PutMapping("/items/{productId}")
    @Operation(summary = "Cập nhật số lượng sản phẩm", description = "Cập nhật số lượng của một sản phẩm trong giỏ hàng")
    public ResponseEntity<ApiResponse<CartDto>> updateCartItem(
            @AuthenticationPrincipal User user,
            @PathVariable Integer productId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        log.info("Cập nhật số lượng sản phẩm trong giỏ hàng: userId={}, productId={}, newQuantity={}",
                user.getId(), productId, request.getQuantity());
        CartDto updatedCart = cartService.updateCartItem(user, productId, request);
        return ResponseEntity.ok(ApiResponse.success(updatedCart));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Xóa sản phẩm khỏi giỏ hàng", description = "Xóa một sản phẩm khỏi giỏ hàng")
    public ResponseEntity<ApiResponse<CartDto>> removeFromCart(
            @AuthenticationPrincipal User user,
            @PathVariable Integer productId) {
        log.info("Xóa sản phẩm khỏi giỏ hàng: userId={}, productId={}", user.getId(), productId);
        CartDto updatedCart = cartService.removeFromCart(user, productId);
        return ResponseEntity.ok(ApiResponse.success(updatedCart));
    }

    @DeleteMapping
    @Operation(summary = "Xóa toàn bộ giỏ hàng", description = "Xóa tất cả sản phẩm khỏi giỏ hàng")
    public ResponseEntity<ApiResponse<CartDto>> clearCart(@AuthenticationPrincipal User user) {
        log.info("Xóa toàn bộ giỏ hàng cho người dùng: {}", user.getUsername());
        CartDto emptyCart = cartService.clearCart(user);
        return ResponseEntity.ok(ApiResponse.success(emptyCart));
    }
}