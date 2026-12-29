package com.campus.labmanager.checkout;

import com.campus.labmanager.equipment.Equipment;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "checkouts")
public class Checkout {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Equipment equipment;
    @Column(nullable = false) private String borrowerName;
    @Column(nullable = false) private LocalDate checkedOutOn;
    @Column(nullable = false) private LocalDate dueDate;
    private LocalDate returnedOn;

    protected Checkout() {}

    public Checkout(Equipment equipment, String borrowerName, LocalDate dueDate) {
        this.equipment = equipment;
        this.borrowerName = borrowerName;
        this.checkedOutOn = LocalDate.now();
        this.dueDate = dueDate;
    }
    public Long getId() { return id; }
    public Equipment getEquipment() { return equipment; }
    public String getBorrowerName() { return borrowerName; }
    public LocalDate getCheckedOutOn() { return checkedOutOn; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnedOn() { return returnedOn; }
    public boolean isReturned() { return returnedOn != null; }
    public void markReturned() { this.returnedOn = LocalDate.now(); }
}
