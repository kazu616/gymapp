package vn.gymapp.client.service.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import vn.gymapp.client.model.dto.response.catalog.CostDefaultsResponse;
import vn.gymapp.client.model.dto.response.common.SavedResponse;
import vn.gymapp.client.repository.CatalogRepository;

public final class CatalogServiceImpl implements CatalogService {
    private final CatalogRepository repository;
    private final ObjectMapper json = new ObjectMapper();

    public CatalogServiceImpl(CatalogRepository repository) {
        this.repository = repository;
    }

    @Override
    public CostDefaultsResponse costDefaults() throws IOException {
        return repository.costDefaults();
    }

    @Override
    public JsonNode list(String resource, String keyword, int offset) throws IOException {
        return repository.list(resource, keyword, offset, null);
    }

    @Override
    public JsonNode list(String resource, String keyword, int offset, List<Map<String, String>> filters) throws IOException {
        String filterJson = json.writeValueAsString(filters);
        return repository.list(resource, keyword, offset, filterJson);
    }

    @Override
    public JsonNode get(String resource, String id) throws IOException {
        return repository.get(resource, id);
    }

    @Override
    public SavedResponse create(String resource, Map<String, Object> body) throws IOException {
        ObjectNode request = json.valueToTree(body);
        return repository.create(resource, request);
    }

    @Override
    public SavedResponse update(String resource, String id, Map<String, Object> body) throws IOException {
        ObjectNode request = json.valueToTree(body);
        return repository.update(resource, id, request);
    }

    @Override
    public Void remove(String resource, String id) throws IOException {
        repository.remove(resource, id);
        return null;
    }

    @Override
    public List<JsonNode> availableBranches() throws IOException {
        return all("branch");
    }

    @Override
    public List<JsonNode> branchesForTenant(String tenantId) throws IOException {
        return all("branch", List.of(Map.of("field", "tenant_id", "operator", "eq", "value", tenantId, "end", "")));
    }

    @Override
    public List<JsonNode> all(String resource) throws IOException {
        return all(resource, List.of());
    }

    private List<JsonNode> all(String resource, List<Map<String,String>> filters) throws IOException {
        ArrayList<JsonNode> rows = new ArrayList<JsonNode>();
        for (int offset = 0; ; offset += 100) {
            JsonNode batch = list(resource, "", offset, filters);
            batch.forEach(rows::add);
            if (batch.size() < 100) return rows;
        }
    }
}
