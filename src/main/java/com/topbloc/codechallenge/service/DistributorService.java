package com.topbloc.codechallenge.service;

import com.topbloc.codechallenge.db.DatabaseManager;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import spark.Response;

import java.util.ArrayList;
import java.util.List;

public class DistributorService {

    public static JSONObject get(String id) {
        String sql = "SELECT * FROM Distributor WHERE id = '" + id + "'";
        JSONObject item = DatabaseManager.get(sql);
        return item;
    }

    public static JSONArray list() {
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

    }

    public static JSONArray listItems(String itemId) {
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
            return DatabaseManager.list(sql);
        } else {
            switch (stockStatus) {
                case "out" : clauses.add("inventory.stock = 0"); break;
                case "low" : clauses.add("inventory.stock <= (inventory.capacity * 0.35)");break;
                case "over" :  clauses.add("inventory.stock > inventory.capacity");break;
            }
            return DatabaseManager.list(sql + " WHERE " + String.join(" AND ", clauses));
        }
    }

}
