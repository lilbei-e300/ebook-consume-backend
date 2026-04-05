package tch.com.identityservice.dto.request.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Transporter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransporterFilterRequest {

    private String companyName;

    private String serviceArea;

    private Transporter.TransporterStatus status;

    private Integer minOrdersCompleted;

    private Boolean availableOnly;

    private String sortBy;

    private String sortDirection;

    private Integer page;

    private Integer size;
}