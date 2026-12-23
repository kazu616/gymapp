package vn.gymapp.backend.controller.catalog;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.request.catalog.CatalogFilterRequest;
import vn.gymapp.backend.controller.dto.response.catalog.CatalogResponse;
import vn.gymapp.backend.controller.dto.response.common.IdResponse;
import vn.gymapp.backend.controller.mapper.CatalogMapper;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.exception.Problem;
import vn.gymapp.backend.model.SessionUser;
import vn.gymapp.backend.model.enums.Resource;
import vn.gymapp.backend.service.catalog.CatalogReadService;
import vn.gymapp.backend.service.catalog.CatalogWriteService;
import vn.gymapp.backend.service.dto.catalog.CatalogFilter;

@Component
public class CatalogRequests {
    private final CurrentSession currentSession;
    private final CatalogReadService reader;
    private final CatalogWriteService writer;
    private final ObjectMapper mapper;
    private final CatalogMapper catalogMapper;

    public CatalogRequests(CurrentSession currentSession, CatalogReadService reader, CatalogWriteService writer,
                            ObjectMapper mapper, CatalogMapper catalogMapper) {
        this.currentSession = currentSession;
        this.reader = reader;
        this.writer = writer;
        this.mapper = mapper;
        this.catalogMapper = catalogMapper;
    }

    List<CatalogResponse> list(HttpServletRequest request, Resource type, String keyword, int offset, String filters) {
        SessionUser user = currentSession.current(request);
        if (offset < 0 || offset > 100_000) throw Problem.invalid("Trang không hợp lệ.");
        List<CatalogFilter> conditions = parseFilters(filters);
        return reader.list(user, type, keyword.strip(), offset, conditions).stream()
                .map(row -> catalogMapper.response(type, row)).toList();
    }

    private List<CatalogFilter> parseFilters(String filters) {
        if (filters.length() > 24000) throw Problem.invalid("Bộ lọc quá dài.");
        try {
            List<CatalogFilterRequest> requests = mapper.readValue(filters, new TypeReference<>() {});
            if (requests == null) throw Problem.invalid("Bộ lọc không hợp lệ.");
            return requests.stream().map(filter -> filter == null ? null : filter.toFilter()).toList();
        } catch (java.io.IOException exception) {
            throw Problem.invalid("Bộ lọc không hợp lệ.");
        }
    }

    CatalogResponse item(HttpServletRequest request, Resource type, String id) {
        SessionUser user = currentSession.current(request);
        return catalogMapper.response(type, reader.get(user, type, id));
    }

    IdResponse save(HttpServletRequest request, Resource type, String id, ObjectNode form) {
        SessionUser user = currentSession.current(request);
        Map<String, Object> changes = catalogMapper.changes(type, form);
        return new IdResponse(writer.save(user, type, id, changes));
    }

    void remove(HttpServletRequest request, Resource type, String id) {
        writer.remove(currentSession.current(request), type, id);
    }
}
