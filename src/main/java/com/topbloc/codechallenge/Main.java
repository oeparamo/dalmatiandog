package com.topbloc.codechallenge;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.dto.ItemDTO;
import com.topbloc.codechallenge.entity.Distributor;
import com.topbloc.codechallenge.entity.Item;
import com.topbloc.codechallenge.exception.JsonProcessingException;
import com.topbloc.codechallenge.service.DistributorService;
import com.topbloc.codechallenge.service.ItemService;
import com.topbloc.codechallenge.service.JSONService;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;

import java.util.Arrays;
import java.util.InputMismatchException;

import static spark.Spark.*;

public class Main {

    // EP: This would have been much straight forward with dependency injection and Hibernate

    public static void main(String[] args) {
        DatabaseManager databaseManager = DatabaseManager.getInstance();
        ItemService itemService = new ItemService();
        DistributorService distributorService = new DistributorService();
        // EP: NOT STATIC PLEASE
        // DatabaseManager.connect();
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
        // ITEMS
        get("/items", (req, res) -> {
            String stockStatus = req.queryParams("stockStatus");
            String[] stockStatusCodes = {"over", "low", "out"};
            if (stockStatus == null) {
                return JSONService.toJSON(itemService.list(null));
            }
            if (!Arrays.asList(stockStatusCodes).contains(stockStatus)) {
                res.status(400);
                return "{\"error\": \"Valid stockStatus are " + Arrays.toString(stockStatusCodes);
            }
            return JSONService.toJSON(itemService.list(stockStatus));
        });
        get("/items/:id", (req, res) -> {
            ItemDTO itemDTO = itemService.findById(req.params(":id"));
            if (itemDTO == null) {
                res.status(404);
                return "{\"error\": \"Item not found\"}";
            }
            return JSONService.toJSON(itemDTO);
        });
        // DISTRIBUTORS
        get("/distributors/:id", (req, res) -> {
            JSONObject distributor = DistributorService.get(req.params(":id"));
            if (distributor == null) {
                res.status(404);
                return "{\"error\": \"Distributor not found\"}";
            }
            return distributor.toJSONString();
        });
        get("/distributors/:id", (req, res) -> {
            JSONObject distributor = DistributorService.get(req.params(":id"));
            if (distributor == null) {
                res.status(404);
                return "{\"error\": \"Distributor not found\"}";
            }
            return distributor.toJSONString();
        });

        post("/items", (req, res) -> {
            if (req.body() == null || req.body().isEmpty()) {
                res.status(400);
                return "{\"error\": \"Empty Message\"}";
            }
            try{
                Item item = JSONService.toObject(req.body(), Item.class);
                item = itemService.create(item);
                return JSONService.toJSON(item);
            }
            catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage()+ "\"}";
            }
            catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE","")+ "\"}";
            }
        });

        post("/distributors", (req, res) -> {
            if (req.body() == null || req.body().isEmpty()) {
                res.status(400);
                return "{\"error\": \"Empty Message\"}";
            }
            try{
                Distributor distributor = JSONService.toObject(req.body(), Distributor.class);
                distributor = distributorService.create(distributor);
                return JSONService.toJSON(distributor);
            }
            catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage()+ "\"}";
            }
            catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE","")+ "\"}";
            }
        });

        get("/version", (req, res) -> "TopBloc Code Challenge v1.0");
    }
}