package vn.gymapp.client.service;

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
