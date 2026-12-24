package vn.gymapp.client.repository;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import vn.gymapp.client.model.dto.response.catalog.CostDefaultsResponse;
import vn.gymapp.client.model.dto.response.common.SavedResponse;
import vn.gymapp.client.repository.http.ApiClient;

public final class CatalogRepository {
    private final ApiClient apiClient;

    public CatalogRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public CostDefaultsResponse costDefaults() throws IOException {
        return apiClient.get("catalog/cost/defaults", CostDefaultsResponse.class);
    }

    public ArrayNode list(String resource, String keyword, int offset, String filters) throws IOException {
        String path = catalogPath(resource) + "?offset=" + offset;
        if (keyword != null) {
            path += "&q=" + RequestPath.encodeQueryValue(keyword);
        }
        if (filters != null) {
            path += "&filters=" + RequestPath.encodeQueryValue(filters);
        }
        return apiClient.get(path, ArrayNode.class);
    }

    public ObjectNode get(String resource, String identifier) throws IOException {
        String path = catalogItemPath(resource, identifier);
        return apiClient.get(path, ObjectNode.class);
    }

    public SavedResponse create(String resource, ObjectNode request) throws IOException {
        String path = catalogPath(resource);
        return apiClient.post(path, request, SavedResponse.class);
    }

    public SavedResponse update(String resource, String identifier, ObjectNode request) throws IOException {
        String path = catalogItemPath(resource, identifier);
        return apiClient.post(path, request, SavedResponse.class);
    }

    public void remove(String resource, String identifier) throws IOException {
        String path = catalogItemPath(resource, identifier);
        apiClient.delete(path);
    }

    private String catalogPath(String resource) {
        return "catalog/" + RequestPath.pathSegment(resource);
    }

    private String catalogItemPath(String resource, String identifier) {
        return catalogPath(resource) + "/" + RequestPath.pathSegment(identifier);
    }
}
