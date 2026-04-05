package tch.com.identityservice.dto.response.consumer;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FarmerResponse {
    private Long id;
    private String fullName;
    private String avatarUrl;
    private String farmName;
    private String farmAddress;
    private String farmDescription;
    private Boolean isVerified;
    private Boolean allowInteraction;
}