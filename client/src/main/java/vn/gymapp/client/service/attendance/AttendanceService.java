package vn.gymapp.client.service.attendance;

import java.io.IOException;
import vn.gymapp.client.model.dto.response.attendance.ScanResponse;
import vn.gymapp.client.model.dto.response.attendance.WorkAttendanceResponse;

public interface AttendanceService {
    ScanResponse scan(String code) throws IOException;

    WorkAttendanceResponse workAttendance(String month) throws IOException;

    ScanResponse clock() throws IOException;
}
