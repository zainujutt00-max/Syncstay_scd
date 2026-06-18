package com.mycompany.pbl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "meta")
public class AppMeta {

    @Id
    @Column(name = "meta_key", length = 64)
    private String key;

    @Column(name = "meta_value", length = 512)
    private String metaValue;

    protected AppMeta() {}

    public AppMeta(String key, String value) {
        this.key = key;
        this.metaValue = value;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }
    public String getValue() { return metaValue; }
    public void setValue(String value) { this.metaValue = value; }
}
