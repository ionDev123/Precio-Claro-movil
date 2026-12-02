package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class ProductEntity {
    @PrimaryKey(autoGenerate = true) public int id;
    public Integer remoteId;
    public String name;
    public String image;
    public String category;
    public String supplier;
    public String barcode;
    public double price;
    public double promotionalPrice;
    public double averageCost;
    public double margin;
    public int stock;
    public int minimumStock;
    public String lot;
    public boolean hasExpiration;
    public String expirationDate;
    public Integer daysToExpire;
    public String status;
    public boolean archived;
}
