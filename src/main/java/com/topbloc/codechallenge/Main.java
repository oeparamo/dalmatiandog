package com.topbloc.codechallenge;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.dto.DistributorItemDTO;
import com.topbloc.codechallenge.dto.ItemDTO;
import com.topbloc.codechallenge.entity.Distributor;
import com.topbloc.codechallenge.entity.Inventory;
import com.topbloc.codechallenge.entity.Item;
import com.topbloc.codechallenge.exception.JsonProcessingException;
import com.topbloc.codechallenge.service.DistributorService;
import com.topbloc.codechallenge.service.ItemService;
import com.topbloc.codechallenge.service.JSONService;

import java.util.Arrays;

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
                    res.header("Access-Control-Allow-Methods", "GET, POST, PUT,PATCH, DELETE");
                    return "OK";
                });

        // Don't change - if required you can reset your database by hitting this endpoint at localhost:4567/reset
        get("/reset", (req, res) -> {
            DatabaseManager.resetDatabase();
            return "OK";
        });

        /**
         *  ITEMS
         */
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


        get("/items/csv", (req, res) ->
                itemService.exportCSV()
        );
        get("/items/minimalRestock", (req, res) -> {
            return JSONService.toJSON(itemService.getMinimalRestock());
        });

        get("/items/:id", (req, res) -> {
            ItemDTO itemDTO = itemService.findById(req.params(":id"));
            if (itemDTO == null) {
                res.status(404);
                return "{\"error\": \"Item not found\"}";
            }
            return JSONService.toJSON(itemDTO);
        });

        get("/items/:id/distributors", (req, res) -> {
            return JSONService.toJSON(distributorService.listDistributorsByItem(req.params(":id")));
        });

        get("/distributors/:id/items", (req, res) -> {
            return JSONService.toJSON(itemService.listItemsByDistributor(req.params(":id")));
        });
        post("/distributors/:id/items", (req, res) -> {
            try {
                DistributorItemDTO distributorItemDTO = JSONService.toObject(req.body(), DistributorItemDTO.class);
                return JSONService.toJSON(distributorService.addItem(req.params(":id"), distributorItemDTO));
            } catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage() + "\"}";
            } catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE", "") + "\"}";
            }
        });
        patch("/distributors/:id/items", (req, res) -> {
            try {
                DistributorItemDTO distributorItemDTO = JSONService.toObject(req.body(), DistributorItemDTO.class);
                return JSONService.toJSON(distributorService.updateItem(req.params(":id"), distributorItemDTO));
            } catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage() + "\"}";
            } catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE", "") + "\"}";
            }
        });
        post("/items", (req, res) -> {
            if (req.body() == null || req.body().isEmpty()) {
                res.status(400);
                return "{\"error\": \"Empty Message\"}";
            }
            try {
                Item item = JSONService.toObject(req.body(), Item.class);
                item = itemService.create(item);
                return JSONService.toJSON(item);
            } catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage() + "\"}";
            } catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE", "") + "\"}";
            }
        });

        delete("/items/:id", (req, res) -> {
            //TODO: Missing Response Code
            itemService.delete(req.params(":id"));
            return "OK";
        });

        put("/items/:id", (req, res) -> {
            if (req.body() == null || req.body().isEmpty()) {
                res.status(400);
                return "{\"error\": \"Empty Message\"}";
            }
            try {
                //TODO: Inconsistencies this should use the DTO
                Item item = JSONService.toObject(req.body(), Item.class);
                item.setId(Integer.parseInt(req.params(":id")));
                item = itemService.update(item);
                return JSONService.toJSON(item);
            } catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage() + "\"}";
            } catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE", "") + "\"}";
            }
        });

        post("/items/inventory", (req, res) -> {
            if (req.body() == null || req.body().isEmpty()) {
                res.status(400);
                return "{\"error\": \"Empty Message\"}";
            }
            try {
                Inventory inventory = JSONService.toObject(req.body(), Inventory.class);
                inventory = itemService.createInventory(inventory);
                res.status(203);
                return JSONService.toJSON(inventory);
            } catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage() + "\"}";
            } catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE", "") + "\"}";
            }
        });

        /**
         * DISTRIBUTORS
         */
        get("/distributors", (req, res) -> {
            return JSONService.toJSON(distributorService.list());
        });

        post("/distributors", (req, res) -> {
            if (req.body() == null || req.body().isEmpty()) {
                res.status(400);
                return "{\"error\": \"Empty Message\"}";
            }
            try {
                Distributor distributor = JSONService.toObject(req.body(), Distributor.class);
                distributor = distributorService.create(distributor);
                return JSONService.toJSON(distributor);
            } catch (JsonProcessingException e) {
                res.status(400);
                return "{\"error\": \"" + e.getMessage() + "\"}";
            } catch (Exception e) {
                res.status(500);
                //EP: I DON'T LIKE SHOWING THAT WE ARE USING SQL LITE.
                return "{\"error\": \"" + e.getMessage().replace("SQLITE", "") + "\"}";
            }
        });

        delete("/distributors/:id", (req, res) -> {
            //TODO: Missing resposne code for not found
            distributorService.delete(req.params(":id"));
            return "OK";
        });

        get("/version", (req, res) -> "TopBloc Code Challenge v1.0");
    }
}