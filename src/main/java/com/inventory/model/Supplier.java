package com.inventory.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Supplier Entity
 * Relationship: One Supplier → Many Products
 */
@Entity
@Table(name = "suppliers")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String contactEmail;
    private String phone;
    private String address;

    // One Supplier supplies Many Products
    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products;
}
