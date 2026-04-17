package com.inventory.model;

import jakarta.persistence.*;
import lombok.*;

/**
 * WarehouseLocation Entity
 * Relationship: One Product ↔ One WarehouseLocation (OneToOne)
 * CV talking point: demonstrates understanding of @OneToOne mapping
 */
@Entity
@Table(name = "warehouse_locations")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WarehouseLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String aisle;        // e.g. "A", "B", "C"

    @Column(nullable = false)
    private String shelf;        // e.g. "1", "2", "3"

    private String bin;          // e.g. "BIN-04"

    // Owning side of the OneToOne relationship
    @OneToOne(mappedBy = "warehouseLocation")
    private Product product;

    public String getFullLocation() {
        return String.format("Aisle %s, Shelf %s, Bin %s", aisle, shelf, bin != null ? bin : "N/A");
    }
}
