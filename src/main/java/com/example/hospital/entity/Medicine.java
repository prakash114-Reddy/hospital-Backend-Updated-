package com.example.hospital.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "medicines")
public class Medicine {

    @Id
    private int id;  // ✅ taken directly from CSV, not auto-generated

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double price;

   
    @Column(nullable = false)
    private String manufacturerName;

    @Column(nullable = false)
    private String type; // allopathy / ayurvedic / etc.

    @Column(nullable = false)
    private String packSizeLabel; // e.g. strip of 10 tablets

    private String shortComposition1; // e.g. Amoxycillin (500mg)
    private String shortComposition2; // e.g. Clavulanic Acid (125mg)

    // ✅ Getters & Setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }
    public void setPrice(Double price) {
        this.price = price;
    }

    
    public String getManufacturerName() {
        return manufacturerName;
    }
    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }

    public String getPackSizeLabel() {
        return packSizeLabel;
    }
    public void setPackSizeLabel(String packSizeLabel) {
        this.packSizeLabel = packSizeLabel;
    }

    public String getShortComposition1() {
        return shortComposition1;
    }
    public void setShortComposition1(String shortComposition1) {
        this.shortComposition1 = shortComposition1;
    }

    public String getShortComposition2() {
        return shortComposition2;
    }
    public void setShortComposition2(String shortComposition2) {
        this.shortComposition2 = shortComposition2;
    }
}
