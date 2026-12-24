package vn.gymapp.client.service.report;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.model.dto.response.report.EquipmentResponse;
import vn.gymapp.client.model.dto.response.report.MonthlyReportResponse;

public interface ReportService {
    MonthlyReportResponse report(String month) throws IOException;

    List<EquipmentResponse> equipment() throws IOException;
}
