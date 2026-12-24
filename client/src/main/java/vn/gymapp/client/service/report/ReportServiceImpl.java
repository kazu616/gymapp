package vn.gymapp.client.service.report;

import java.io.IOException;
import java.util.List;
import vn.gymapp.client.model.dto.response.report.EquipmentResponse;
import vn.gymapp.client.model.dto.response.report.MonthlyReportResponse;
import vn.gymapp.client.repository.ReportRepository;

public final class ReportServiceImpl implements ReportService {
    private final ReportRepository repository;

    public ReportServiceImpl(ReportRepository repository) {
        this.repository = repository;
    }

    @Override
    public MonthlyReportResponse report(String month) throws IOException {
        return repository.report(month);
    }

    @Override
    public List<EquipmentResponse> equipment() throws IOException {
        return repository.equipment();
    }
}
