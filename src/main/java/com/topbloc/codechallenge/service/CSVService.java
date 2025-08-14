package com.topbloc.codechallenge.service;

import java.lang.reflect.Field;
import java.util.List;

// Much easier to do with a library
public class CSVService {

    public static <T> String toCSV(List<T> list) throws IllegalAccessException {
        if (list == null || list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        Class<?> clazz = list.get(0).getClass();
        Field[] fields = clazz.getDeclaredFields();
        // Header
        for (int i = 0; i < fields.length; i++) {
            fields[i].setAccessible(true);
            sb.append(fields[i].getName());
            if (i < fields.length - 1) sb.append(",");
        }
        sb.append("\n");
        // Rows
        for (T obj : list) {
            for (int i = 0; i < fields.length; i++) {
                Object value = fields[i].get(obj);
                sb.append(escapeCSV(value));
                if (i < fields.length - 1) sb.append(",");
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    private static String escapeCSV(Object value) {
        if (value == null) return "";
        String str = value.toString();
        boolean hasSpecial = str.contains(",") || str.contains("\"") || str.contains("\n");
        if (hasSpecial) {
            str = str.replace("\"", "\"\""); // Escape double quotes
            return "\"" + str + "\"";
        }
        return str;
    }

}
