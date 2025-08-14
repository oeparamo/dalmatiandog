package com.topbloc.codechallenge.service;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.dto.DistributorItemDTO;
import com.topbloc.codechallenge.dto.ItemDTO;
import com.topbloc.codechallenge.dto.ItemMinimalStockDTO;
import com.topbloc.codechallenge.entity.Distributor;
import com.topbloc.codechallenge.entity.Inventory;
import com.topbloc.codechallenge.entity.Item;

import java.util.ArrayList;
import java.util.List;

public class ItemService {

    DatabaseManager databaseManager = DatabaseManager.getInstance();

    /**
     * Wishing I had time to try and do a fluent loader and a mapper to not write sql.
     */
    public ItemDTO findById(String id) throws Exception {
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
                "inventory.item = items.id " +
                "WHERE items.id = ?";
        List<ItemDTO> query = databaseManager.query(ItemDTO.class, sql, id);
        return query.isEmpty() ? null : query.get(0);
    }

    public Item create(Item item) throws Exception {
        //ADD VALIDATION IF NEEDED
        //TODO: Map DTO to Entity
        return databaseManager.save(item);
    }

    public void delete(Object itemId) throws Exception {
        Item item = databaseManager.findById(Item.class, itemId);
        databaseManager.delete(item);
    }

    public List<ItemMinimalStockDTO> getMinimalRestock() throws Exception {
        String sql = "\n" +
                "SELECT item,distributor, MIN(cost) as minimalCost\n" +
                "FROM\n" +
                "(\n" +
                "\tSELECT * FROM distributor_prices where distributor_prices.item in ( SELECT\n" +
                "\tinventory.item\n" +
                "FROM\n" +
                "\tinventory\n" +
                "WHERE\n" +
                "\tinventory.stock > inventory.capacity )\n" +
                ")\n" +
                "GROUP BY item;\n";
        return databaseManager.query(ItemMinimalStockDTO.class, sql);
    }

    public Inventory createInventory(Inventory inventory) throws Exception {
        //ADD VALIDATION IF NEEDED
        //TODO: Map DTO to Entity
        return databaseManager.save(inventory);
    }

    public String exportCSV() throws Exception {
        List<Item> items = databaseManager.list(Item.class);
        return CSVService.toCSV(items);
    }

    public List<ItemDTO> list(String stockStatus) throws Exception {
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
            return databaseManager.query(ItemDTO.class, sql);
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
            return databaseManager.query(ItemDTO.class, sql + " WHERE " + String.join(" AND ", clauses));
        }
    }

    public List<DistributorItemDTO> listItemsByDistributor(String distributorId) throws Exception {
        String sql = "SELECT " +
                "items.name as name, " +
                "items.id as id, " +
                "distributor_prices.cost as cost " +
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
                "distributors.id = ?";
        return databaseManager.query(DistributorItemDTO.class, sql, distributorId);
    }

    //TODO: Should be a DTO.. i wont be doing boilerplate
    public Item update(Item itemDTO) throws Exception {
        //IM REALLY MISSING THE MAPPER HERE
        Item item = databaseManager.findById(Item.class, itemDTO.getId());
        item.setName(itemDTO.getName());
        databaseManager.save(item);
        return item;
    }
}
