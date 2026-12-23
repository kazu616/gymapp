package vn.gymapp.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.InputStream;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class BankCatalog {
    public record Bank(String code,String bin,String shortName,String name) {}
    private final List<Bank> banks;
    public BankCatalog(ObjectMapper mapper) throws java.io.IOException {
        try(InputStream input = BankCatalog.class.getResourceAsStream("/vn-banks.json")) {
            if(input==null) throw new java.io.IOException("Thiếu danh sách ngân hàng.");
            banks=List.of(mapper.treeToValue(mapper.readTree(input).path("banks"),Bank[].class));
        }
    }
    public List<Bank> all() { return banks; }
}
