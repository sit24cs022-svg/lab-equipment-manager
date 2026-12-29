package com.campus.labmanager.equipment;

import jakarta.persistence.*;

@Entity
@Table(name = "equipment")
public class Equipment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String name;
    @Column(nullable = false) private String category;
    @Column(nullable = false) private String location;
    @Column(nullable = false) private int totalQuantity;
    @Column(nullable = false) private int availableQuantity;

    protected Equipment() {}

    public Equipment(String name, String category, String location, int quantity) {
        this.name = name;
        this.category = category;
        this.location = location;
        this.totalQuantity = quantity;
        this.availableQuantity = quantity;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public int getTotalQuantity() { return totalQuantity; }
    public int getAvailableQuantity() { return availableQuantity; }

    public void checkOutOne() {
        if (availableQuantity < 1) throw new IllegalStateException("No copies are available right now.");
        availableQuantity--;
    }
    public void checkInOne() {
        if (availableQuantity < totalQuantity) availableQuantity++;
    }
}
