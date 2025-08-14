package com.topbloc.codechallenge.service;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.entity.Distributor;
import com.topbloc.codechallenge.entity.Item;
import org.json.simple.JSONArray;

import java.util.ArrayList;
import java.util.List;

public class ItemService {

    DatabaseManager databaseManager = DatabaseManager.getInstance();

    public Item findBy(String id) throws Exception {
        return databaseManager.findById(Item.class, id);
    }

    public Item create(Item item) throws Exception {
        //ADD VALIDATION IF NEEDED
        return databaseManager.save(item);
    }

    public List<Item> list() throws Exception {
        return databaseManager.list(Item.class);
    }

    public static JSONArray list(String stockStatus) {
        List<String> clauses = new ArrayList<>();
        String sql = "SELECT " +
                "items.id as id, " +
                "items.name as name, " +
                "inventory.stock as stock, " +
                "inventory.capacity as capacity " +
                "FROM " +
                "inventory " +
                "INNER JOIN " +
                "items " +
                "ON " +
                "inventory.item = items.id";
        if (stockStatus == null) {
            return null;
            //return DatabaseManager.list(sql);
        } else {
            switch (stockStatus) {
                case "out":
                    clauses.add("inventory.stock = 0");
                    break;
                case "low":
                    clauses.add("inventory.stock <= (inventory.capacity * 0.35)");
                    break;
                case "over":
                    clauses.add("inventory.stock > inventory.capacity");
                    break;
            }
            return null;
            //return DatabaseManager.list(sql + " WHERE " + String.join(" AND ", clauses));
        }
    }

    public static JSONArray listItemsByDistributor(String distributorId) {
        List<String> clauses = new ArrayList<>();
        String sql = "SELECT" +
                "items.name, " +
                "items.id, " +
                "distributor_prices.cost " +
                "FROM " +
                "distributors " +
                "INNER JOIN " +
                "distributor_prices " +
                "ON " +
                "distributors.id = distributor_prices.distributor " +
                "INNER JOIN " +
                "items " +
                "ON " +
                "distributor_prices.item = items.id " +
                "WHERE " +
                "distributors.id = 2";
        return null;
    }


}
