package vn.gymapp.client.data;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import vn.gymapp.client.dto.request.attendance.ScanRequest;
import vn.gymapp.client.dto.request.auth.BranchSelectionRequest;
import vn.gymapp.client.dto.request.auth.LoginRequest;
import vn.gymapp.client.dto.request.payment.DayPassRequest;
import vn.gymapp.client.dto.request.payment.MembershipRequest;
import vn.gymapp.client.dto.request.payment.UpgradeRequest;
import vn.gymapp.client.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.dto.request.platform.IssueLicenseRequest;
import vn.gymapp.client.dto.request.platform.RevokeLicenseRequest;
import vn.gymapp.client.dto.response.attendance.ScanResponse;
import vn.gymapp.client.dto.response.attendance.WorkAttendanceResponse;
import vn.gymapp.client.dto.response.auth.SessionResponse;
import vn.gymapp.client.dto.response.common.SavedResponse;
import vn.gymapp.client.dto.response.payment.BankResponse;
import vn.gymapp.client.dto.response.payment.DayOfferResponse;
import vn.gymapp.client.dto.response.payment.PaymentResponse;
import vn.gymapp.client.dto.response.report.EquipmentResponse;
import vn.gymapp.client.dto.response.report.MonthlyReportResponse;

public final class GymApi {
    private final ApiClient apiClient;

    public GymApi(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public SessionResponse login(LoginRequest request) throws IOException {
        String path = "session";
        return apiClient.post(path, request, SessionResponse.class);
    }

    public SessionResponse selectBranch(BranchSelectionRequest request) throws IOException {
        String path = "session/branch";
        return apiClient.post(path, request, SessionResponse.class);
    }

    public void logout() throws IOException {
        try {
            apiClient.delete("session");
        } finally {
            apiClient.clearSession();
        }
    }

    public ArrayNode list(String resource, String keyword, int offset, String filters) throws IOException {
        String path = catalogPath(resource) + "?offset=" + offset;
        if (keyword != null) {
            path += "&q=" + encodeQueryValue(keyword);
        }
        if (filters != null) {
            path += "&filters=" + encodeQueryValue(filters);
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
        return "catalog/" + pathSegment(resource);
    }

    private String catalogItemPath(String resource, String identifier) {
        return catalogPath(resource) + "/" + pathSegment(identifier);
    }

    public SavedResponse createOwner(String tenantId, CreateAccountRequest request) throws IOException {
        String path = "platform/tenants/" + pathSegment(tenantId) + "/owner";
        return apiClient.post(path, request, SavedResponse.class);
    }

    public SavedResponse createManager(String branchId, CreateAccountRequest request) throws IOException {
        String path = "platform/branches/" + pathSegment(branchId) + "/manager";
        return apiClient.post(path, request, SavedResponse.class);
    }

    public SavedResponse issueLicense(String branchId, IssueLicenseRequest request) throws IOException {
        String path = "platform/branches/" + pathSegment(branchId) + "/licenses";
        return apiClient.post(path, request, SavedResponse.class);
    }

    public void revokeLicense(String licenseId, RevokeLicenseRequest request) throws IOException {
        String path = "platform/licenses/" + pathSegment(licenseId) + "/revoke";
        apiClient.post(path, request, Void.class);
    }

    public PaymentResponse membership(MembershipRequest request) throws IOException {
        return apiClient.post("memberships", request, PaymentResponse.class);
    }

    public PaymentResponse upgrade(UpgradeRequest request) throws IOException {
        return apiClient.post("memberships/upgrade", request, PaymentResponse.class);
    }

    public PaymentResponse dayPass(DayPassRequest request) throws IOException {
        return apiClient.post("day-passes", request, PaymentResponse.class);
    }

    public DayOfferResponse dayOffer() throws IOException {
        return apiClient.get("day-passes/offer", DayOfferResponse.class);
    }

    public ScanResponse scan(ScanRequest request) throws IOException {
        return apiClient.post("attendance/scan", request, ScanResponse.class);
    }

    public WorkAttendanceResponse workAttendance(String month) throws IOException {
        String path = "me/attendance";
        if (month != null) {
            path += "?month=" + encodeQueryValue(month);
        }
        return apiClient.get(path, WorkAttendanceResponse.class);
    }

    public ScanResponse clock() throws IOException {
        return apiClient.postWithoutBody("me/attendance/scan", ScanResponse.class);
    }

    public MonthlyReportResponse report(String month) throws IOException {
        String path = "reports/month?month=" + encodeQueryValue(month);
        return apiClient.get(path, MonthlyReportResponse.class);
    }

    public List<EquipmentResponse> equipment() throws IOException {
        EquipmentResponse[] equipment = apiClient.get("reports/equipment", EquipmentResponse[].class);
        return Arrays.asList(equipment);
    }

    public List<BankResponse> banks() throws IOException {
        BankResponse[] banks = apiClient.get("banks", BankResponse[].class);
        return Arrays.asList(banks);
    }

    public List<PaymentResponse> payments() throws IOException {
        PaymentResponse[] payments = apiClient.get("payments", PaymentResponse[].class);
        return Arrays.asList(payments);
    }

    public PaymentResponse payment(long paymentId) throws IOException {
        String path = "payments/" + paymentId;
        return apiClient.get(path, PaymentResponse.class);
    }

    public PaymentResponse paymentAction(long paymentId, String action) throws IOException {
        String path = "payments/" + paymentId + "/" + pathSegment(action);
        return apiClient.postWithoutBody(path, PaymentResponse.class);
    }

    private String encodeQueryValue(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private String pathSegment(String value) {
        if (value == null || !value.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Thành phần đường dẫn không hợp lệ.");
        }
        return value;
    }
}
