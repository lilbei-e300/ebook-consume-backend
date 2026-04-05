package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "farmers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Farmer {
    @Id
    @Column(name = "farmer_id")
    private Integer id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "farmer_id")
    private User user;

    @Column(name = "farm_name", length = 100)
    private String farmName;

    @Column(name = "farm_address")
    private String farmAddress;

    private String certification;

    private String bio;
}