package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "price_history")
public class PriceHistoryEntity {
    @PrimaryKey(autoGenerate = true) public int id;
    public Integer remoteId;
    public Integer productRemoteId;
    public String date;
    public double price;
    public double margin;
    public String supplier;
}
