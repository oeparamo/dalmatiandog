package com.topbloc.codechallenge.service;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.entity.Distributor;
import com.topbloc.codechallenge.entity.Item;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DistributorService {

    DatabaseManager databaseManager = DatabaseManager.getInstance();

    public static JSONObject get(String id) {
        String sql = "SELECT * FROM Distributor WHERE id = '" + id + "'";
        //JSONObject item = DatabaseManager.get(sql);
        return null;
    }

    public Distributor create(Distributor distributor) throws Exception {
        return databaseManager.save(distributor);
    }

    public List<Distributor> list() throws Exception {
        return databaseManager.list(Distributor.class);
    }


}
