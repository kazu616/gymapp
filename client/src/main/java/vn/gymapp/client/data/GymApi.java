package vn.gymapp.client.data;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.List;
import vn.gymapp.client.dto.request.*;
import vn.gymapp.client.dto.response.*;
import retrofit2.Call;
import retrofit2.http.*;

public interface GymApi {

    @POST("session")
    Call<SessionResponse> login(@Body LoginRequest body);

    @POST("session/branch")
    Call<SessionResponse> selectBranch(@Body BranchSelectionRequest body);

    @DELETE("session")
    Call<Void> logout();

    // Catalog columns depend on the resource and the current user's role.
    @GET("catalog/{resource}")
    Call<ArrayNode> list(@Path("resource") String resource, @Query("q") String q, @Query("offset") int offset, @Query("filters") String filters);

    @GET("catalog/{resource}/{id}")
    Call<ObjectNode> get(@Path("resource") String resource, @Path("id") String id);

    @POST("catalog/{resource}")
    Call<SavedResponse> create(@Path("resource") String resource, @Body ObjectNode body);

    @PUT("catalog/{resource}/{id}")
    Call<SavedResponse> update(@Path("resource") String resource, @Path("id") String id, @Body ObjectNode body);

    @DELETE("catalog/{resource}/{id}")
    Call<Void> remove(@Path("resource") String resource, @Path("id") String id);

    @POST("platform/tenants/{tenant}/owner")
    Call<SavedResponse> createOwner(@Path("tenant") String tenant, @Body CreateAccountRequest body);

    @POST("platform/branches/{branch}/manager")
    Call<SavedResponse> createManager(@Path("branch") String branch, @Body CreateAccountRequest body);

    @POST("platform/branches/{branch}/licenses")
    Call<SavedResponse> issueLicense(@Path("branch") String branch, @Body IssueLicenseRequest body);

    @POST("platform/licenses/{license}/revoke")
    Call<Void> revokeLicense(@Path("license") String license, @Body RevokeLicenseRequest body);

    @POST("memberships")
    Call<PaymentResponse> membership(@Body MembershipRequest body);

    @POST("memberships/upgrade")
    Call<PaymentResponse> upgrade(@Body UpgradeRequest body);

    @POST("day-passes")
    Call<PaymentResponse> dayPass(@Body DayPassRequest body);

    @POST("attendance/scan")
    Call<ScanResponse> scan(@Body ScanRequest body);

    @GET("day-passes/offer")
    Call<DayOfferResponse> dayOffer();

    @GET("reports/month")
    Call<MonthlyReportResponse> report(@Query("month") String month);

    @GET("reports/equipment")
    Call<List<EquipmentResponse>> equipment();

    @GET("banks")
    Call<List<BankResponse>> banks();

    @GET("payments")
    Call<List<PaymentResponse>> payments();

    @GET("payments/{id}")
    Call<PaymentResponse> payment(@Path("id") long id);

    @POST("payments/{id}/{action}")
    Call<PaymentResponse> paymentAction(@Path("id") long id, @Path("action") String action);

    @GET("me/attendance")
    Call<WorkAttendanceResponse> workAttendance(@Query("month") String month);

    @POST("me/attendance/scan")
    Call<ScanResponse> clock();
}
