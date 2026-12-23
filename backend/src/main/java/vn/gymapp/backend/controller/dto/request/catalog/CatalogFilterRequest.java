package vn.gymapp.backend.controller.dto.request.catalog;

import vn.gymapp.backend.model.enums.FilterOperator;
import vn.gymapp.backend.service.dto.catalog.CatalogFilter;

public record CatalogFilterRequest(String field, String operator, String value, String end) {
    public CatalogFilter toFilter() {
        return new CatalogFilter(field, FilterOperator.fromCode(operator), value, end);
    }
}
