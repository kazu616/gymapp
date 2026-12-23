package vn.gymapp.client.service.impl;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.response.report.EquipmentResponse;
import vn.gymapp.client.dto.response.report.MonthlyReportResponse;
import vn.gymapp.client.service.ReportService;

public final class ReportServiceImpl implements ReportService {
    private final GymApi gymApi;

    public ReportServiceImpl(GymApi gymApi) {
        this.gymApi = gymApi;
    }

    @Override
    public MonthlyReportResponse report(String month) throws IOException {
        return gymApi.report(month);
    }

    @Override
    public List<EquipmentResponse> equipment() throws IOException {
        return gymApi.equipment();
    }
}
