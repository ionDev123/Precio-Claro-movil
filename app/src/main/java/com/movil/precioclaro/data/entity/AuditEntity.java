package com.movil.precioclaro.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "audit_events")
public class AuditEntity {
    @PrimaryKey(autoGenerate = true) public int id;
    public String user;
    public String action;
    public String entity;
    public String entityId;
    public String detail;
    public String date;
}
