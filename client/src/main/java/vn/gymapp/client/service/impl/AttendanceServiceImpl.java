package vn.gymapp.client.service.impl;

import java.io.IOException;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.request.attendance.ScanRequest;
import vn.gymapp.client.dto.response.attendance.ScanResponse;
import vn.gymapp.client.dto.response.attendance.WorkAttendanceResponse;
import vn.gymapp.client.service.AttendanceService;

public final class AttendanceServiceImpl implements AttendanceService {
    private final GymApi gymApi;

    public AttendanceServiceImpl(GymApi gymApi) {
        this.gymApi = gymApi;
    }

    @Override
    public ScanResponse scan(String code) throws IOException {
        ScanRequest request = new ScanRequest(code);
        return gymApi.scan(request);
    }

    @Override
    public WorkAttendanceResponse workAttendance(String month) throws IOException {
        return gymApi.workAttendance(month);
    }

    @Override
    public ScanResponse clock() throws IOException {
        return gymApi.clock();
    }
}
