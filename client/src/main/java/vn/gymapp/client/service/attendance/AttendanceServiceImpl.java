package vn.gymapp.client.service.attendance;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.attendance.ScanRequest;
import vn.gymapp.client.model.dto.response.attendance.ScanResponse;
import vn.gymapp.client.model.dto.response.attendance.WorkAttendanceResponse;
import vn.gymapp.client.repository.AttendanceRepository;

public final class AttendanceServiceImpl implements AttendanceService {
    private final AttendanceRepository repository;

    public AttendanceServiceImpl(AttendanceRepository repository) {
        this.repository = repository;
    }

    @Override
    public ScanResponse scan(String code) throws IOException {
        ScanRequest request = new ScanRequest(code);
        return repository.scan(request);
    }

    @Override
    public WorkAttendanceResponse workAttendance(String month) throws IOException {
        return repository.workAttendance(month);
    }

    @Override
    public ScanResponse clock() throws IOException {
        return repository.clock();
    }
}
