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
        //JSONObject item = DatabaseManager.get(sql);
        return null;
    }

    public static JSONArray list() {
        List<String> clauses = new ArrayList<>();
        String sql = "SELECT " +
                "id as id, " +
                "name as name " +
                "FROM " +
                "distributors ";
        return null;
    }

}
