package com.topbloc.codechallenge.service;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.dto.DistributorItemDTO;
import com.topbloc.codechallenge.entity.Distributor;
import com.topbloc.codechallenge.entity.DistributorPrices;
import com.topbloc.codechallenge.entity.Item;

import java.util.List;
import java.util.NoSuchElementException;

public class DistributorService {

    DatabaseManager databaseManager = DatabaseManager.getInstance();

    public List<DistributorItemDTO> listDistributorsByItem(String itemId) throws Exception {
        String sql = "SELECT " +
                "distributors.name as name, " +
                "distributors.id as id, " +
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
                "items.id = ?";
        return databaseManager.query(DistributorItemDTO.class, sql, itemId);
    }

    public Distributor create(Distributor distributor) throws Exception {
        return databaseManager.save(distributor);
    }

    // I WOULD RATHER HAVE A DTO HERE BUT NO TIME TO IMPLEMENT A MAPPER
    // WILL USE THE ENTITY DIRECTLY INSTEAD OF THE DTO
    public List<Distributor> list() throws Exception {
        return databaseManager.list(Distributor.class);
    }

    public Object addItem(String distributorId, DistributorItemDTO distributorItem) throws Exception {
        Distributor distributor = databaseManager.findById(Distributor.class, distributorId);
        if (distributor == null) {
            throw new NoSuchElementException("Distributor " + distributorId + " not found");
        }
        DistributorPrices distributorPrices = new DistributorPrices();
        distributorPrices.setDistributor(distributor);
        distributorPrices.setItem(distributorItem.getItem());
        distributorPrices.setCost(distributorItem.getCost());
        return databaseManager.save(distributorPrices);
    }

    public Object updateItem(String distributorId, DistributorItemDTO distributorItemDTO) throws Exception {
        Distributor distributor = databaseManager.findById(Distributor.class, distributorId);
        if (distributor == null) {
            throw new NoSuchElementException("Distributor " + distributorId + " not found");
        }
        DistributorPrices distributorPrice = getDistributorPrice(distributor, distributorItemDTO.getItem());
        distributorPrice.setCost(distributorItemDTO.getCost());
        return databaseManager.save(distributorPrice);
    }

    public void delete(Object distributorId) throws Exception {
        //TODO: NOT FOUND EXCEPTION
        Distributor distributor = databaseManager.findById(Distributor.class, distributorId);
        databaseManager.delete(distributor);
    }

    public DistributorPrices getDistributorPrice(Distributor distributor, Item item) throws NoSuchElementException, Exception {
        //TODO: ENTITIES WITH PLURAL NAMES GET CONFUSING HERE
        String sql = "SELECT\n" +
                "\t*\n" +
                "FROM\n" +
                "\tdistributor_prices\n" +
                "WHERE\n" +
                "\tdistributor_prices.distributor = ? AND\n" +
                "\tdistributor_prices.item = ? ";
        List<DistributorPrices> distributorPrices = databaseManager.query(DistributorPrices.class, sql, distributor.getId(), item.getId());
        if (distributorPrices == null || distributorPrices.isEmpty()) {
            //TODO: I SHOULD PROBABLY HAVE MY OWN EXCEPTION HERE
            throw new NoSuchElementException("Item " + item.getId() + " from Distributor " + distributor.getId() + " not found");
        }
        if (distributorPrices.size() > 1) {
            //TODO: I SHOULD PROBABLY HAVE MY OWN EXCEPTION HERE
            throw new NoSuchElementException("Item " + item.getId() + " from Distributor " + distributor.getId() + " has more than one distributor price? Database index missing?");
        }
        return distributorPrices.get(0);

    }

}
