package vn.gymapp.backend.controller.catalog;

import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.response.catalog.CatalogResponse;
import vn.gymapp.backend.controller.dto.response.common.IdResponse;
import vn.gymapp.backend.model.enums.Resource;

public abstract class CatalogController {
    private final Resource type;
    private final CatalogRequests requests;

    protected CatalogController(Resource type, CatalogRequests requests) {
        this.type = type;
        this.requests = requests;
    }

    @GetMapping
    public List<CatalogResponse> list(@RequestParam(defaultValue = "") String q,
                                      @RequestParam(defaultValue = "0") int offset,
                                      @RequestParam(defaultValue = "[]") String filters,
                                      HttpServletRequest request) {
        return requests.list(request, type, q, offset, filters);
    }

    @GetMapping("/{id}")
    public CatalogResponse item(@PathVariable String id, HttpServletRequest request) {
        return requests.item(request, type, id);
    }

    @PostMapping
    public IdResponse create(@RequestBody ObjectNode form, HttpServletRequest request) {
        return requests.save(request, type, null, form);
    }

    @PostMapping("/{id}")
    public IdResponse update(@PathVariable String id, @RequestBody ObjectNode form, HttpServletRequest request) {
        return requests.save(request, type, id, form);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable String id, HttpServletRequest request) {
        requests.remove(request, type, id);
        return ResponseEntity.noContent().build();
    }
}
