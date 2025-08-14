package com.topbloc.codechallenge.service;

import com.topbloc.codechallenge.db.DatabaseManager;
import com.topbloc.codechallenge.dto.DistributorItemDTO;
import com.topbloc.codechallenge.entity.Distributor;

import java.util.List;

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

}
