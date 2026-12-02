package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "categories")
public class CategoryEntity {
    @PrimaryKey(autoGenerate = true) public int id;
    public Integer remoteId;
    public String name;
    public String description;
}
