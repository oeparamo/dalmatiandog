package com.topbloc.codechallenge;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.service.DistributorService;
import com.topbloc.codechallenge.service.ItemService;
import org.json.simple.JSONArray;

import java.util.Arrays;

import static spark.Spark.*;

public class Main {
    public static void main(String[] args) {
        DatabaseManager.connect();
        // Don't change this - required for GET and POST requests with the header 'content-type'
        options("/*",
                (req, res) -> {
                    res.header("Access-Control-Allow-Headers", "content-type");
                    res.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE");
                    return "OK";
                });

        // Don't change - if required you can reset your database by hitting this endpoint at localhost:4567/reset
        get("/reset", (req, res) -> {
            DatabaseManager.resetDatabase();
            return "OK";
        });

        //TODO: Add your routes here. a couple of examples are below
        get("/items", (req, res) -> {
            String stockStatus = req.queryParams("stockStatus");
            String[] stockStatusCodes = {"over", "low", "out"};
            if (stockStatus == null) {
                return ItemService.list(null);
            }
            if (!Arrays.asList(stockStatusCodes).contains(stockStatus)) {
                res.status(400);
                return "{\"error\": \"Valid stockStatus are " + Arrays.toString(stockStatusCodes);
            }

            JSONArray items = ItemService.list(stockStatus);
            if (items == null) {
                res.status(404);
                return "{\"error\": \"Items not found\"}";
            }
            return items;
        });
        get("/items/:id", (req, res) -> ItemService.get(req.params(":id")));
        get("/distributors/:id", (req, res) -> DistributorService.get(req.params(":id")));
        get("/version", (req, res) -> "TopBloc Code Challenge v1.0");
    }
}