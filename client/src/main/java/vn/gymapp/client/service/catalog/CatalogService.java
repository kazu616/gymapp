package vn.gymapp.client.service.catalog;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import vn.gymapp.client.model.dto.response.catalog.CostDefaultsResponse;
import vn.gymapp.client.model.dto.response.common.SavedResponse;

public interface CatalogService {
    CostDefaultsResponse costDefaults() throws IOException;

    JsonNode list(String resource, String keyword, int offset) throws IOException;

    JsonNode list(String resource, String keyword, int offset, List<Map<String, String>> filters) throws IOException;

    JsonNode get(String resource, String id) throws IOException;

    SavedResponse create(String resource, Map<String, Object> body) throws IOException;

    SavedResponse update(String resource, String id, Map<String, Object> body) throws IOException;

    Void remove(String resource, String id) throws IOException;

    List<JsonNode> availableBranches() throws IOException;

    List<JsonNode> branchesForTenant(String tenantId) throws IOException;

    List<JsonNode> all(String resource) throws IOException;
}
