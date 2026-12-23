package vn.gymapp.client.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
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
    public GymService(ApiClient api) { this.api=api; }

    public User login(String username,String password) throws Exception {
        var user=api.request("POST","/session",Map.of("username",username,"password",password));
        return user(user);
    }

    private User user(JsonNode data) {
        return new User(data.path("name").asText(),data.path("role").asText(),data.path("branchId").asText(""),data.path("tenantId").asText(""));
    }

    public User selectBranch(String branch) throws Exception {
        var form=new java.util.LinkedHashMap<String,Object>();form.put("branch_id",branch.isBlank()?null:Long.valueOf(branch));
        return user(api.request("POST","/session/branch",form));
    }

    public java.util.List<JsonNode> availableBranches() throws Exception {
        var result=new java.util.ArrayList<JsonNode>();
        for(int offset=0;;offset+=100) {
            var batch=list("branch","",offset);batch.forEach(result::add);
            if(batch.size()<100)return result;
        }
    }

    public void logout() throws Exception {
        try { api.request("DELETE","/session",null); }
        finally { api.clearSession(); }
    }

    public JsonNode list(String resource,String keyword,int offset) throws Exception {
        return api.request("GET","/catalog/"+resource+"?q="+encode(keyword)+"&offset="+offset,null);
    }

    public JsonNode list(String resource,String keyword,int offset,java.util.List<Map<String,String>> filters) throws Exception {
        String encoded=new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(filters);
        return api.request("GET","/catalog/"+resource+"?q="+encode(keyword)+"&offset="+offset+"&filters="+encode(encoded),null);
    }

    public JsonNode get(String resource,String id) throws Exception {
        return api.request("GET","/catalog/"+resource+"/"+encode(id),null);
    }

    public JsonNode create(String resource,Map<String,Object> fields) throws Exception {
        return api.request("POST","/catalog/"+resource,fields);
    }

    public JsonNode update(String resource,String id,Map<String,Object> fields) throws Exception {
        return api.request("PUT","/catalog/"+resource+"/"+encode(id),fields);
    }

    public JsonNode remove(String resource,String id) throws Exception {
        return api.request("DELETE","/catalog/"+resource+"/"+encode(id),null);
    }

    public JsonNode action(String path,Map<String,Object> form) throws Exception { return api.request("POST",path,form); }
    public JsonNode scan(String code) throws Exception { return action("/attendance/scan",Map.of("code",code)); }
    public JsonNode dayOffer() throws Exception { return api.request("GET","/day-passes/offer",null); }
    public JsonNode report(String month) throws Exception {
        return api.request("GET","/reports/month?month="+encode(month),null);
    }
    public JsonNode equipment() throws Exception { return api.request("GET","/reports/equipment",null); }
    public JsonNode payments() throws Exception { return api.request("GET","/payments",null); }
    public JsonNode banks() throws Exception { return api.request("GET","/banks",null); }
    public JsonNode workAttendance(String month) throws Exception { return api.request("GET","/me/attendance?month="+encode(month),null); }
    public JsonNode clock() throws Exception { return api.request("POST","/me/attendance/scan",Map.of()); }
    public JsonNode payment(long id) throws Exception { return api.request("GET","/payments/"+id,null); }
    public JsonNode paymentAction(long id,String action) throws Exception {
        return api.request("POST","/payments/"+id+"/"+action,Map.of());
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

    private String encode(String value) { return URLEncoder.encode(value,StandardCharsets.UTF_8); }
}
