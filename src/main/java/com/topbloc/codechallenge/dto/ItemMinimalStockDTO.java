package com.topbloc.codechallenge.dto;

public class ItemMinimalStockDTO {

    int item;
    int distributor;
    double minimalCost;

    public int getItem() {
        return item;
    }

    public void setItem(int item) {
        this.item = item;
    }

    public int getDistributor() {
        return distributor;
    }

    public void setDistributor(int distributor) {
        this.distributor = distributor;
    }

    public double getMinimalCost() {
        return minimalCost;
    }

    public void setMinimalCost(double minimalCost) {
        this.minimalCost = minimalCost;
    }
}
