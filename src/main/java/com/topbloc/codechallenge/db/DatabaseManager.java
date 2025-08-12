package com.topbloc.codechallenge.db;

import com.topbloc.codechallenge.annotation.Column;
import com.topbloc.codechallenge.annotation.Entity;
import com.topbloc.codechallenge.annotation.Id;

import java.io.File;
import java.lang.reflect.Field;
import java.sql.*;

/**
 * EP: I HEAVILY CHANGED THIS FILE TO MAKE IT A ONE-STOP SHOP FOR CRUD OPERATIONS TO WORK WITH THE DATABASE.
 * I TYPICALLY USE JPA AND RARELY HAVE THE NEED TO WRITE SQL. I USED REFLECTION AND CUSTOM ANNOTATIONS TO MOCK THIS.
 * IN A REAL WORLD I WOULD PROBABLY IMPORT HIBERNATE AND SPRING AND WIRE THIS OR JUST GENERATE THE
 * WHOLE THING USING A SCAFFOLDING TOOL.
 * I MADE THIS A SINGLETON TO BE ABLE TO DO "DEPENDENCY INJECTIONS" ON THE SERVICE LAYERS.
 * I ALSO REMOVED THE JSON CONVERSION BECAUSE THIS CLASS SHOULD ONLY DEAL WITH DATABASE STUFF.
 */

public class DatabaseManager {
    private static final String jdbcPrefix = "jdbc:sqlite:";
    private static final String dbName = "challenge.db";
    private static String connectionString;
    private static Connection conn;
    private static DatabaseManager instance;

    // EP: I wouldn't have these connections in static methods
    static {
        File dbFile = new File(dbName);
        connectionString = jdbcPrefix + dbFile.getAbsolutePath();
    }

    // EP: I wouldn't have these connections in static methods
    @Deprecated
    public static void connect() {
        try {
            Connection connection = DriverManager.getConnection(connectionString);
            System.out.println("Connection to SQLite has been established.");
            conn = connection;
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // EP: SINGLETON IS BETTER
    private DatabaseManager() {
        try {
            File dbFile = new File(dbName);
            connectionString = jdbcPrefix + dbFile.getAbsolutePath();
            this.conn = DriverManager.getConnection(connectionString);
            System.out.println("Connection to SQLite has been established using a singleton.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Thread-safe singleton access
    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    // Schema function to reset the database if needed - do not change
    public static void resetDatabase() {
        try {
            conn.close();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        File dbFile = new File(dbName);
        if (dbFile.exists()) {
            dbFile.delete();
        }
        connectionString = jdbcPrefix + dbFile.getAbsolutePath();
        connect();
        applySchema();
        seedDatabase();
    }

    // Schema function to reset the database if needed - do not change
    private static void applySchema() {
        String itemsSql = "CREATE TABLE IF NOT EXISTS items (\n"
                + "id integer PRIMARY KEY,\n"
                + "name text NOT NULL UNIQUE\n"
                + ");";
        String inventorySql = "CREATE TABLE IF NOT EXISTS inventory (\n"
                + "id integer PRIMARY KEY,\n"
                + "item integer NOT NULL UNIQUE references items(id) ON DELETE CASCADE,\n"
                + "stock integer NOT NULL,\n"
                + "capacity integer NOT NULL\n"
                + ");";
        String distributorSql = "CREATE TABLE IF NOT EXISTS distributors (\n"
                + "id integer PRIMARY KEY,\n"
                + "name text NOT NULL UNIQUE\n"
                + ");";
        String distributorPricesSql = "CREATE TABLE IF NOT EXISTS distributor_prices (\n"
                + "id integer PRIMARY KEY,\n"
                + "distributor integer NOT NULL references distributors(id) ON DELETE CASCADE,\n"
                + "item integer NOT NULL references items(id) ON DELETE CASCADE,\n"
                + "cost float NOT NULL\n" +
                ");";

        try {
            System.out.println("Applying schema");
            conn.createStatement().execute(itemsSql);
            conn.createStatement().execute(inventorySql);
            conn.createStatement().execute(distributorSql);
            conn.createStatement().execute(distributorPricesSql);
            System.out.println("Schema applied");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    // Schema function to reset the database if needed - do not change
    private static void seedDatabase() {
        String itemsSql = "INSERT INTO items (id, name) VALUES (1, 'Licorice'), (2, 'Good & Plenty'),\n"
                + "(3, 'Smarties'), (4, 'Tootsie Rolls'), (5, 'Necco Wafers'), (6, 'Wax Cola Bottles'), (7, 'Circus Peanuts'), (8, 'Candy Corn'),\n"
                + "(9, 'Twix'), (10, 'Snickers'), (11, 'M&Ms'), (12, 'Skittles'), (13, 'Starburst'), (14, 'Butterfinger'), (15, 'Peach Rings'), (16, 'Gummy Bears'), (17, 'Sour Patch Kids')";
        String inventorySql = "INSERT INTO inventory (item, stock, capacity) VALUES\n"
                + "(1, 22, 25), (2, 4, 20), (3, 15, 25), (4, 30, 50), (5, 14, 15), (6, 8, 10), (7, 10, 10), (8, 30, 40), (9, 17, 70), (10, 43, 65),\n" +
                "(11, 32, 55), (12, 25, 45), (13, 8, 45), (14, 10, 60), (15, 20, 30), (16, 15, 35), (17, 14, 60)";
        String distributorSql = "INSERT INTO distributors (id, name) VALUES (1, 'Candy Corp'), (2, 'The Sweet Suite'), (3, 'Dentists Hate Us')";
        String distributorPricesSql = "INSERT INTO distributor_prices (distributor, item, cost) VALUES \n" +
                "(1, 1, 0.81), (1, 2, 0.46), (1, 3, 0.89), (1, 4, 0.45), (2, 2, 0.18), (2, 3, 0.54), (2, 4, 0.67), (2, 5, 0.25), (2, 6, 0.35), (2, 7, 0.23), (2, 8, 0.41), (2, 9, 0.54),\n" +
                "(2, 10, 0.25), (2, 11, 0.52), (2, 12, 0.07), (2, 13, 0.77), (2, 14, 0.93), (2, 15, 0.11), (2, 16, 0.42), (3, 10, 0.47), (3, 11, 0.84), (3, 12, 0.15), (3, 13, 0.07), (3, 14, 0.97),\n" +
                "(3, 15, 0.39), (3, 16, 0.91), (3, 17, 0.85)";

        try {
            System.out.println("Seeding database");
            conn.createStatement().execute(itemsSql);
            conn.createStatement().execute(inventorySql);
            conn.createStatement().execute(distributorSql);
            conn.createStatement().execute(distributorPricesSql);
            System.out.println("Database seeded");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * ADDED FIELDS
    */

    // WILL QUERY ANY TABLE BASED OFF TABLE NAME DEFINED IN THE @ENTITY ANNOTATION
    // AND SEARCH BASED OFF ITS PRIMARY KEY @ID ANNOTATION
    public <T> T findById(Class<T> clazz, Object idValue) throws Exception {
        if (!clazz.isAnnotationPresent(Entity.class)) {
            throw new RuntimeException("Class is not an entity");
        }
        Entity entity = clazz.getAnnotation(Entity.class);
        String tableName = entity.tableName();
        Field idField = getIdField(clazz);
        String idColumn = getColumnName(idField);
        String sql = "SELECT * FROM " + tableName + " WHERE " + idColumn + " = ?";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setObject(1, idValue);
        ResultSet rs = stmt.executeQuery();
        if (!rs.next()) return null;
        T obj = clazz.getDeclaredConstructor().newInstance();
        for (Field field : clazz.getDeclaredFields()) {
            if (field.isAnnotationPresent(Column.class) || field.isAnnotationPresent(Id.class)) {
                field.setAccessible(true);
                String column = getColumnName(field);
                Object value = rs.getObject(column);
                field.set(obj, value);
            }
        }
        return obj;
    }

    private Field getIdField(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (f.isAnnotationPresent(Id.class)) return f;
        }
        throw new RuntimeException("No @Id field found in class " + clazz.getName());
    }

    private String getColumnName(Field field) {
        if (field.isAnnotationPresent(Column.class)) {
            return field.getAnnotation(Column.class).name();
        } else if (field.isAnnotationPresent(Id.class)) {
            return field.getName(); // fallback
        }
        throw new RuntimeException("Field has no column name");
    }

    /**
     * --------------------------- REMOVED STUFF
     */

    /**
     * EP: SEPARATION OF CONCERNS : WHY ARE WE PROCESSING JSON FILE CONVERSIONS IN A DATABASE MANAGEMENT CLASS??
     * I CREATED MY OWN CONVERSION CLASS THAT WOULD WORK ON AN ENTITY AND NOT ON A RESULT SET.
     **/
     /*
    // Helper methods to convert ResultSet to JSON - change if desired, but should not be required
    private static JSONArray convertResultSetToJson(ResultSet rs) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        int columns = md.getColumnCount();
        List<String> colNames = IntStream.range(0, columns)
                .mapToObj(i -> {
                    try {
                        return md.getColumnName(i + 1);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                    return null;
                })
                .collect(Collectors.toList());

        JSONArray jsonArray = new JSONArray();
        while (rs.next()) {
            jsonArray.add(convertRowToJson(rs, colNames));
        }
        return jsonArray;
    }

    private static JSONObject convertRowToJson(ResultSet rs, List<String> colNames) throws SQLException {
        JSONObject obj = new JSONObject();
        for (String colName : colNames) {
            obj.put(colName, rs.getObject(colName));
        }
        return obj;
    }


    public static JSONObject get(String sql) {
        try {
            ResultSet set = conn.createStatement().executeQuery(sql);
            return (JSONObject) convertResultSetToJson(set).get(0);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    public static JSONArray list(String sql) {
        try {
            ResultSet set = conn.createStatement().executeQuery(sql);
            return convertResultSetToJson(set);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }


    /// EP: SEPARATING PERSISTENCE FROM SERVICE LAYER
    @Deprecated
    // Controller functions - add your routes here. getItems is provided as an example
    public static JSONArray getItems() {
        String sql = "SELECT * FROM items";
        try {
            ResultSet set = conn.createStatement().executeQuery(sql);
            return convertResultSetToJson(set);
        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return null;
        }
    }

    */
}
