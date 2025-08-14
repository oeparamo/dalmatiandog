package com.topbloc.codechallenge.service;

import com.topbloc.codechallenge.annotation.Entity;
import com.topbloc.codechallenge.annotation.Id;
import com.topbloc.codechallenge.exception.JsonProcessingException;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JSONService {

    /**
     * EP: I would just use JSON or Jackson.
     * I decided to put the implementation here to adhere to the NO external libraries.
     * After all, this is for demonstration purposes.
     * I also created my own Exception Typically I would use JsonProcessingException from Jackson
     */

    private static final Logger logger = LoggerFactory.getLogger(JSONService.class);

    // CONVERTS JAVA OBJECT TO JSON
    public static JSONObject toJSON(Object obj) {
        JSONObject jsonObject = new JSONObject();
        if (obj == null) return jsonObject;
        if (obj instanceof ArrayList<?>) {
            JSONArray jsonArray = new JSONArray();
            for (Object item : (ArrayList<?>) obj) {
                if (item == null) {
                    jsonArray.add(null);
                } else if (isPrimitiveOrWrapper(item) || item instanceof String) {
                    jsonArray.add(item);
                } else {
                    jsonArray.add(toJSON(item)); // Recursively convert each object
                }
            }
            // Wrap list inside a JSON object under a key
            jsonObject.put("data", jsonArray);
            return jsonObject;
        }
        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);  // Allow access to private fields
            try {
                Object value = field.get(obj);
                if (field.getType().isAnnotationPresent(Entity.class)) {
                    Field idField = Arrays.stream(field.getType().getDeclaredFields()).filter(e -> e.isAnnotationPresent(Id.class)).findFirst().get();
                    idField.setAccessible(true);
                    JSONObject nestedJSONObject = new JSONObject();
                    nestedJSONObject.put("id", idField.get(value));
                    jsonObject.put(field.getName(), nestedJSONObject);
                } else {
                    jsonObject.put(field.getName(), value);
                }
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
        return jsonObject;
    }

    // METHOD OVERRIDE TO CONVERT FROM STRING
    public static <T> T toObject(String jsonString, Class<T> clazz) throws JsonProcessingException, ParseException {
        try {
            JSONParser parser = new JSONParser();
            JSONObject jsonObject = (JSONObject) parser.parse(jsonString);
            return toObject(jsonObject, clazz);
        } catch (ParseException e) {
            logger.error("Error Parsing JSON String to a POJO Object", e);
            throw e;
        }
    }

    public static void isJSONEntityValid(JSONObject jsonObject, Class<?> clazz) throws JsonProcessingException {
        //EP: VALIDATE THE JSON HAS ALL THE POJO FIELDS
        //TODO: Validate the fields are required. With a required annotation and have a separate message from db required = true
        List<String> entityFieldNames = Arrays.stream(clazz.getDeclaredFields()).map(e -> e.getName()).collect(Collectors.toList());
        List<String> unrecognizedFields = new ArrayList<>();
        jsonObject.keySet().forEach(k -> {
            if (!entityFieldNames.contains(k.toString())) {
                unrecognizedFields.add(k.toString());
            }
        });
        if (unrecognizedFields.size() > 0) {
            throw new JsonProcessingException("unrecognized JSON Fields: " + unrecognizedFields);
        }
    }

    // CONVERTS JSON TO JAVA OBJECT
    public static <T> T toObject(JSONObject json, Class<T> clazz) throws JsonProcessingException {
        try {
            T obj = clazz.getDeclaredConstructor().newInstance();
            isJSONEntityValid(json, clazz);
            for (Field field : clazz.getDeclaredFields()) {
                field.setAccessible(true);
                String key = field.getName();
                if (!json.containsKey(key) || json.get(key) == null) continue;
                Object value = json.get(key);
                Class<?> fieldType = field.getType();
                // IS THIS AN ENTITY
                if (fieldType.isAnnotationPresent(Entity.class)) {
                    Object reference = fieldType.getDeclaredConstructor().newInstance();
                    Field idField = Arrays.stream(reference.getClass().getDeclaredFields()).filter(e -> e.isAnnotationPresent(Id.class)).findFirst().get();
                    idField.setAccessible(true);
                    Object nestedId = ((JSONObject) value).get("id");
                    //TODO: REMOVE THIS TO STRING
                    idField.set(reference, Integer.valueOf(nestedId.toString()));
                    field.set(obj, reference);
                }
                // Handle primitives and String
                else if (fieldType == int.class || fieldType == Integer.class) {
                    field.set(obj, ((Number) value).intValue());
                } else if (fieldType == long.class || fieldType == Long.class) {
                    field.set(obj, ((Number) value).longValue());
                } else if (fieldType == double.class || fieldType == Double.class) {
                    field.set(obj, ((Number) value).doubleValue());
                } else if (fieldType == boolean.class || fieldType == Boolean.class) {
                    field.set(obj, value);
                } else if (fieldType == String.class) {
                    field.set(obj, value.toString());
                }
                // Handle nested object
                else if (value instanceof JSONObject) {
                    //EP: USING RECURSION FOR NESTED OBJECTS
                    Object nested = toObject((JSONObject) value, fieldType);
                    field.set(obj, nested);
                }
                // Handle list/array
                else if (value instanceof JSONArray && List.class.isAssignableFrom(fieldType)) {
                    JSONArray array = (JSONArray) value;
                    Type genericType = field.getGenericType();
                    if (genericType instanceof ParameterizedType) {
                        ParameterizedType pt = (ParameterizedType) genericType;
                        Class<?> genericClass = (Class<?>) pt.getActualTypeArguments()[0];
                        List<Object> list = new ArrayList<>();
                        for (Object item : array) {
                            if (isPrimitiveOrWrapper(genericClass)) {
                                list.add(item);
                            } else if (item instanceof JSONObject) {
                                Object nestedItem = toObject((JSONObject) item, genericClass);
                                list.add(nestedItem);
                            }
                        }
                        field.set(obj, list);
                    }
                }
            }
            return obj;
        } catch (Exception e) {
            logger.error("Error Parsing JSON String from request", e);
            throw new JsonProcessingException(e.getMessage());
        }
    }

    private static boolean isPrimitiveOrWrapper(Object obj) {
        if (obj == null) return false;
        Class<?> clazz = obj.getClass();
        return clazz.isPrimitive()
                || clazz == Boolean.class
                || clazz == Byte.class
                || clazz == Character.class
                || clazz == Short.class
                || clazz == Integer.class
                || clazz == Long.class
                || clazz == Float.class
                || clazz == Double.class;
    }

}
