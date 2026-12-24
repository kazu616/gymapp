package vn.gymapp.client.config;

import vn.gymapp.client.service.account.AuthService;
import vn.gymapp.client.service.attendance.AttendanceService;
import vn.gymapp.client.service.catalog.CatalogService;
import vn.gymapp.client.service.membership.MemberService;
import vn.gymapp.client.service.payment.PaymentService;
import vn.gymapp.client.service.plan.DayPassService;
import vn.gymapp.client.service.platform.PlatformService;
import vn.gymapp.client.service.report.ReportService;

/** Dependencies of the main window, shared across screens in one session. */
public record ClientServices(
        AuthService auth,
        CatalogService catalog,
        MemberService member,
        DayPassService dayPass,
        PaymentService payment,
        AttendanceService attendance,
        ReportService report,
        PlatformService platform) {}
