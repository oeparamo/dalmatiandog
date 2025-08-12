package com.topbloc.codechallenge.service;

import org.json.simple.JSONObject;

import java.lang.reflect.Field;

public class JSONService {


    public static JSONObject toJsonObject(Object obj) {
        JSONObject jsonObject = new JSONObject();

        if (obj == null) return jsonObject;

        Class<?> clazz = obj.getClass();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);  // Allow access to private fields
            try {
                Object value = field.get(obj);
                jsonObject.put(field.getName(), value);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }

        return jsonObject;
    }


}
