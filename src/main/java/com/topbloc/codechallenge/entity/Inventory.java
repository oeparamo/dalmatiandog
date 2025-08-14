package com.topbloc.codechallenge.entity;

import com.topbloc.codechallenge.annotation.Column;
import com.topbloc.codechallenge.annotation.Entity;
import com.topbloc.codechallenge.annotation.Id;

@Entity(tableName = "inventory")
public class Inventory {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "item")
    private Item item;

    @Column(name = "stock")
    private int stock;

    @Column(name = "capacity")
    private int capacity;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

}
