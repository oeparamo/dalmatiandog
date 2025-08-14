package com.topbloc.codechallenge.entity;

import com.topbloc.codechallenge.annotation.Column;
import com.topbloc.codechallenge.annotation.Entity;
import com.topbloc.codechallenge.annotation.Id;

@Entity(tableName = "distributor_prices")
public class DistributorPrices {

    @Id
    @Column(name = "id")
    private int id;

    @Column(name = "distributor")
    private Distributor distributor;

    @Column(name = "item")
    private Item item;

    @Column(name = "cost")
    //TODO: Big decimal would be better here please.. hurts my eyes
    private Double cost;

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

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }
}
