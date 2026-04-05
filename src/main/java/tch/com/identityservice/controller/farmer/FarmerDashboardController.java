package tch.com.identityservice.controller.farmer;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.response.farmer.FarmerDashboardResponse;
import tch.com.identityservice.service.interfaces.FarmerDashboardService;

@RestController
@RequestMapping("/farmer/dashboard")
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
@PreAuthorize("hasRole('FARMER')")
public class FarmerDashboardController {

    FarmerDashboardService farmerDashboardService;

    @GetMapping
    public ResponseEntity<FarmerDashboardResponse> getDashboardSummary(Authentication authentication) {
        String farmerId = authentication.getName();
        return ResponseEntity.ok(farmerDashboardService.getDashboardSummary(farmerId));
    }
}