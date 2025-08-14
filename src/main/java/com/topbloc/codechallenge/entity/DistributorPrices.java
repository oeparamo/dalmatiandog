package com.topbloc.codechallenge.entity;

import com.topbloc.codechallenge.annotation.Column;
import com.topbloc.codechallenge.annotation.Entity;
import com.topbloc.codechallenge.annotation.Id;

import java.math.BigDecimal;

@Entity(tableName = "distributor_price")
public class DistributorPrices {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "distributor")
    private Distributor distributor;

    @Column(name = "item")
    private Item item;

    @Column(name = "cost")
    private BigDecimal cost;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Distributor getDistributor() {
        return distributor;
    }

    public void setDistributor(Distributor distributor) {
        this.distributor = distributor;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }
}
