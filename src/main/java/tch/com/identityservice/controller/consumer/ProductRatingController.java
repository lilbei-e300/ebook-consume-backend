package tch.com.identityservice.controller.consumer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.ProductRatingRequest;
import tch.com.identityservice.dto.ProductRatingResponse;
import tch.com.identityservice.service.ProductRatingService;

import java.util.List;

@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class ProductRatingController {
    private final ProductRatingService productRatingService;

    @PostMapping
    public ResponseEntity<ProductRatingResponse> createRating(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ProductRatingRequest request) {
        Integer userId = Integer.parseInt(userDetails.getUsername());
        return ResponseEntity.ok(productRatingService.createRating(userId, request));
    }

    @PutMapping("/{ratingId}")
    public ResponseEntity<ProductRatingResponse> updateRating(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Integer ratingId,
            @Valid @RequestBody ProductRatingRequest request) {
        Integer userId = Integer.parseInt(userDetails.getUsername());
        return ResponseEntity.ok(productRatingService.updateRating(userId, ratingId, request));
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductRatingResponse>> getProductRatings(@PathVariable Integer productId) {
        return ResponseEntity.ok(productRatingService.getProductRatings(productId));
    }

    @GetMapping("/user")
    public ResponseEntity<List<ProductRatingResponse>> getUserRatings(
            @AuthenticationPrincipal UserDetails userDetails) {
        Integer userId = Integer.parseInt(userDetails.getUsername());
        return ResponseEntity.ok(productRatingService.getUserRatings(userId));
    }
}