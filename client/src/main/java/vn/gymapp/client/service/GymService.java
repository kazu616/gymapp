package vn.gymapp.client.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import vn.gymapp.client.data.GymApi;
import java.util.Map;
import java.util.List;
import vn.gymapp.client.dto.request.*;
import vn.gymapp.client.dto.response.*;
import vn.gymapp.client.data.ApiClient;

public final class GymService {
    public record User(String name,String role,String branchId,String tenantId) {
        public boolean platform() { return "PLATFORM_ADMIN".equals(role); }
        public boolean manager() { return "BRANCH_ADMIN".equals(role) || tenantAdmin(); }
        public boolean tenantAdmin() { return "TENANT_ADMIN".equals(role); }
        public boolean attendant() { return "ATTENDANT".equals(role); }
        public boolean coach() { return "PT".equals(role); }
    }

    private final ApiClient api;
    private final GymApi endpoints;
    private final com.fasterxml.jackson.databind.ObjectMapper json = new com.fasterxml.jackson.databind.ObjectMapper();

    public GymService(ApiClient api) {
        this.api = api;
        endpoints = api.endpoints();
    }

    public User login(String username, String password) throws IOException {
        return user(api.execute(endpoints.login(new LoginRequest(username, password))));
    }

    private User user(SessionResponse session) {
        return new User(session.name(), session.role(),
                java.util.Objects.toString(session.branchId(), ""), java.util.Objects.toString(session.tenantId(), ""));
    }

    public User selectBranch(String branch) throws IOException {
        var selection = new BranchSelectionRequest(branch.isBlank() ? null : Long.valueOf(branch));
        return user(api.execute(endpoints.selectBranch(selection)));
    }

    public void logout() throws IOException {
        try { api.execute(endpoints.logout()); }
        finally { api.clearSession(); }
    }

    public JsonNode list(String resource, String keyword, int offset) throws IOException {
        return api.execute(endpoints.list(resource, keyword, offset, null));
    }

    public JsonNode list(String resource, String keyword, int offset, java.util.List<Map<String,String>> filters) throws IOException {
        return api.execute(endpoints.list(resource, keyword, offset, json.writeValueAsString(filters)));
    }

    public ScanResponse scan(String code) throws IOException {
        return api.execute(endpoints.scan(new ScanRequest(code)));
    }

    public JsonNode get(String resource, String id) throws IOException {
        return api.execute(endpoints.get(resource, id));
    }

    public SavedResponse create(String resource, Map<String, Object> body) throws IOException {
        return api.execute(endpoints.create(resource, json.valueToTree(body)));
    }

    public SavedResponse update(String resource, String id, Map<String, Object> body) throws IOException {
        return api.execute(endpoints.update(resource, id, json.valueToTree(body)));
    }

    public Void remove(String resource, String id) throws IOException {
        return api.execute(endpoints.remove(resource, id));
    }

    public SavedResponse createOwner(String tenant, CreateAccountRequest body) throws IOException {
        return api.execute(endpoints.createOwner(tenant, body));
    }

    public SavedResponse createManager(String branch, CreateAccountRequest body) throws IOException {
        return api.execute(endpoints.createManager(branch, body));
    }

    public SavedResponse issueLicense(String branch, IssueLicenseRequest body) throws IOException {
        return api.execute(endpoints.issueLicense(branch, body));
    }

    public Void revokeLicense(String license, RevokeLicenseRequest body) throws IOException {
        return api.execute(endpoints.revokeLicense(license, body));
    }

    public PaymentResponse membership(MembershipRequest body) throws IOException {
        return api.execute(endpoints.membership(body));
    }

    public PaymentResponse upgrade(UpgradeRequest body) throws IOException {
        return api.execute(endpoints.upgrade(body));
    }

    public PaymentResponse dayPass(DayPassRequest body) throws IOException {
        return api.execute(endpoints.dayPass(body));
    }

    public DayOfferResponse dayOffer() throws IOException {
        return api.execute(endpoints.dayOffer());
    }

    public MonthlyReportResponse report(String month) throws IOException {
        return api.execute(endpoints.report(month));
    }

    public List<EquipmentResponse> equipment() throws IOException {
        return api.execute(endpoints.equipment());
    }

    public List<BankResponse> banks() throws IOException {
        return api.execute(endpoints.banks());
    }

    public List<PaymentResponse> payments() throws IOException {
        return api.execute(endpoints.payments());
    }

    public PaymentResponse payment(long id) throws IOException {
        return api.execute(endpoints.payment(id));
    }

    public PaymentResponse paymentAction(long id, String action) throws IOException {
        return api.execute(endpoints.paymentAction(id, action));
    }

    public WorkAttendanceResponse workAttendance(String month) throws IOException {
        return api.execute(endpoints.workAttendance(month));
    }

    public ScanResponse clock() throws IOException {
        return api.execute(endpoints.clock());
    }

    public java.util.List<JsonNode> availableBranches() throws Exception {
        var result=new java.util.ArrayList<JsonNode>();
        for(int offset=0;;offset+=100) {
            var batch=list("branch","",offset);batch.forEach(result::add);
            if(batch.size()<100)return result;
        }
    }

    public java.util.List<JsonNode> availablePlans() throws Exception {
        var result=new java.util.ArrayList<JsonNode>();
        for(int offset=0;;offset+=100) {
            var batch=list("plan","",offset);
            for(var plan:batch)
                if(plan.path("is_active").asBoolean() && plan.path("kind").asText().equals("MEMBERSHIP")) result.add(plan);
            if(batch.size()<100) return result;
        }
    }

}
