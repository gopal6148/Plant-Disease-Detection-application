package com.example.loginRegistration.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "farmer_addresses")
@Getter
@Setter
@NoArgsConstructor
public class FarmerAddress {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "farmer_id", nullable = false, unique = true)
	private Farmer farmer;
	@Column(length = 250)
	private String addressLine;
	@Column(length = 100)
	private String village;
	@Column(length = 100)
	private String district;
	@Column(name = "sub_district", length = 100)
	private String subDistrict;
	@Column(length = 100)
	private String state;
	@Column(length = 20)
	private String pincode;
	@Column(length = 100)
	private String patta; // optional
}
