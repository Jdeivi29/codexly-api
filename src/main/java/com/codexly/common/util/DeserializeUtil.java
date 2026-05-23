package com.codexly.common.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import org.springframework.stereotype.Component;

import java.io.StringReader;

@Component
public class DeserializeUtil {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();

    public <T> T deserialize(Object object, Class<T> type) {
        String json = serialize(object);
        JsonReader reader = new JsonReader(new StringReader(json.trim()));
        return gson.fromJson(reader, type);
    }

    public <T> T deserializeList(Object object, TypeToken<T> type) {
        String json = serialize(object);
        JsonReader reader = new JsonReader(new StringReader(json.trim()));
        return gson.fromJson(reader, type.getType());
    }

    public String serialize(Object object) {
        return gson.toJson(object);
    }
}
