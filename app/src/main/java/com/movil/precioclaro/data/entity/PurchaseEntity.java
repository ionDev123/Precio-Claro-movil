package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchases")
public class PurchaseEntity {
    @PrimaryKey(autoGenerate = true) public int id;
    public Integer remoteId;
    public int productRemoteId;
    public String lot;
    public String purchaseDate;
    public String expirationDate;
    public int quantity;
    public double unitCost;
    public double totalCost;
    public String invoice;
    public String supplier;
}
