package com.apitest.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class TestDataLoader {
    private static final ObjectMapper mapper =
            new ObjectMapper();
    public static JsonNode loadJson(String fileName) {

        try{
            InputStream stream =
                    TestDataLoader.class.getClassLoader().getResourceAsStream("testdata/" + fileName);

            if (stream == null) {
                throw new RuntimeException(
                        "Test data file not found: " + fileName);
            }
           // System.out.println(mapper.readTree(stream).toPrettyString());
            return mapper.readTree(stream);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //conver json array to obj[][] for TestNG Provide
    public static Object[][] toDataProvider(
            String filename , String ... fields){

        JsonNode data = loadJson(filename);
        List<Object[]> rows= new ArrayList<>();

        for(JsonNode node : data){
            Object[] row = new Object[fields.length];
            for (int i = 0; i < fields.length; i++) {
                JsonNode field = node.get(fields[i]);
                if (field == null) {
                    row[i] = null;
                } else if (field.isInt()) {
                    row[i] = field.asInt();
                } else if (field.isBoolean()) {
                    row[i] = field.asBoolean();
                } else {
                    row[i] = field.asText();
                }
            }
            rows.add(row);
        }
        return rows.toArray(new Object[0][]);
    }
}
