package vn.gymapp.client.repository;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.attendance.ScanRequest;
import vn.gymapp.client.model.dto.response.attendance.ScanResponse;
import vn.gymapp.client.model.dto.response.attendance.WorkAttendanceResponse;
import vn.gymapp.client.repository.http.ApiClient;

public final class AttendanceRepository {
    private final ApiClient apiClient;

    public AttendanceRepository(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    public ScanResponse scan(ScanRequest request) throws IOException {
        return apiClient.post("attendance/scan", request, ScanResponse.class);
    }

    public WorkAttendanceResponse workAttendance(String month) throws IOException {
        String path = "me/attendance";
        if (month != null) {
            path += "?month=" + RequestPath.encodeQueryValue(month);
        }
        return apiClient.get(path, WorkAttendanceResponse.class);
    }

    public ScanResponse clock() throws IOException {
        return apiClient.postWithoutBody("me/attendance/scan", ScanResponse.class);
    }
}
