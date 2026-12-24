package vn.gymapp.client.repository;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import vn.gymapp.client.model.dto.response.report.EquipmentResponse;
import vn.gymapp.client.model.dto.response.report.MonthlyReportResponse;
import vn.gymapp.client.repository.http.ApiClient;

public final class ReportRepository {
    private final ApiClient apiClient;

    public ReportRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public MonthlyReportResponse report(String month) throws IOException {
        String path = "reports/month?month=" + RequestPath.encodeQueryValue(month);
        return apiClient.get(path, MonthlyReportResponse.class);
    }

    public List<EquipmentResponse> equipment() throws IOException {
        EquipmentResponse[] equipment = apiClient.get("reports/equipment", EquipmentResponse[].class);
        return Arrays.asList(equipment);
    }
}
