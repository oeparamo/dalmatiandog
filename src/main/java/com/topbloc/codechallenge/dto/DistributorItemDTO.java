package com.topbloc.codechallenge.dto;

import java.math.BigDecimal;

public class DistributorItemDTO {
    String name;
    int id;
    //I tipically use BigDecimal for currency
    Double cost;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Double getCost() {
        return cost;
    }

    public void setCost(Double cost) {
        this.cost = cost;
    }
}
