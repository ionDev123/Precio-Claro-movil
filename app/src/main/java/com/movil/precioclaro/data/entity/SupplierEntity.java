package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "suppliers")
public class SupplierEntity {
    @PrimaryKey(autoGenerate = true) public int id;
    public Integer remoteId;
    public String name;
    public String phone;
    public String address;
    public String email;
}
