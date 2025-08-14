package com.topbloc.codechallenge.dto;

import com.topbloc.codechallenge.entity.Distributor;
import com.topbloc.codechallenge.entity.Item;

import java.math.BigDecimal;

public class DistributorItemDTO {
    String name;
    Item item;
    Distributor distributor;
    //TODO: I typically use BigDecimal for currency
    Double cost;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public Distributor getDistributor() {
        return distributor;
    }

    public void setDistributor(Distributor distributor) {
        this.distributor = distributor;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }
}
