package vn.gymapp.client.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.response.common.SavedResponse;
import vn.gymapp.client.service.CatalogService;

public final class CatalogServiceImpl implements CatalogService {
    private final GymApi gymApi;
    private final ObjectMapper json = new ObjectMapper();

    public CatalogServiceImpl(GymApi gymApi) {
        this.gymApi = gymApi;
    }

    @Override
    public JsonNode list(String resource, String keyword, int offset) throws IOException {
        return gymApi.list(resource, keyword, offset, null);
    }

    @Override
    public JsonNode list(String resource, String keyword, int offset, List<Map<String, String>> filters) throws IOException {
        String filterJson = json.writeValueAsString(filters);
        return gymApi.list(resource, keyword, offset, filterJson);
    }

    @Override
    public JsonNode get(String resource, String id) throws IOException {
        return gymApi.get(resource, id);
    }

    @Override
    public SavedResponse create(String resource, Map<String, Object> body) throws IOException {
        ObjectNode request = json.valueToTree(body);
        return gymApi.create(resource, request);
    }

    @Override
    public SavedResponse update(String resource, String id, Map<String, Object> body) throws IOException {
        ObjectNode request = json.valueToTree(body);
        return gymApi.update(resource, id, request);
    }

    @Override
    public Void remove(String resource, String id) throws IOException {
        gymApi.remove(resource, id);
        return null;
    }

    @Override
    public List<JsonNode> availableBranches() throws IOException {
        return all("branch");
    }

    @Override
    public List<JsonNode> all(String resource) throws IOException {
        ArrayList<JsonNode> rows = new ArrayList<JsonNode>();
        for (int offset = 0; ; offset += 100) {
            JsonNode batch = list(resource, "", offset);
            batch.forEach(rows::add);
            if (batch.size() < 100) return rows;
        }
    }
}
