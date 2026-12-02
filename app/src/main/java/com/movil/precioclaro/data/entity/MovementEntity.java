package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "movements")
public class MovementEntity {
    @PrimaryKey(autoGenerate = true) public int id;
    public Integer remoteId;
    public int productRemoteId;
    public String type;
    public int quantity;
    public int previousStock;
    public int newStock;
    public String reason;
    public String user;
    public String date;
}
