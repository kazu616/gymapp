package vn.gymapp.backend.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.time.DateTimeException;
import java.util.Locale;
import java.util.Map;
import java.util.List;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.data.Catalog.Resource;
import vn.gymapp.backend.data.CatalogFilter;
import vn.gymapp.backend.service.*;

@RestController
@RequestMapping("/api")
public class Api {
    private static final String PRINCIPAL="gym.user.id";
    private static final String SELECTED_BRANCH="gym.branch.id";
    private final Access access;
    private final Directory directory;
    private final Licenses licenses;
    private final Visits visits;
    private final Reports reports;
    private final Payments payments;
    private final BankQr bankQr;
    private final ObjectMapper mapper;
    private final ApplicationAvailability availability;
    private final WorkAttendance workAttendance;

    public Api(Access access,Directory directory,Licenses licenses,Visits visits,Reports reports,Payments payments,BankQr bankQr,
               ApplicationAvailability availability,ObjectMapper mapper,WorkAttendance workAttendance) {
        this.access=access;
        this.directory=directory;
        this.licenses=licenses;
        this.visits=visits;
        this.reports=reports;
        this.payments=payments;
        this.bankQr=bankQr;
        this.mapper=mapper;
        this.availability=availability;
        this.workAttendance=workAttendance;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String,String>> health() {
        boolean ready=availability.getReadinessState()==ReadinessState.ACCEPTING_TRAFFIC;
        return ResponseEntity.status(ready?200:503).body(Map.of("status",ready?"UP":"STARTING"));
    }

    record Credentials(String username,String password) {}

    @PostMapping("/session")
    public Access.User login(@RequestBody Credentials form,HttpServletRequest request) {
        var user=access.login(form.username(),form.password());
        var old=request.getSession(false);
        if(old!=null) old.invalidate();
        request.getSession(true).setAttribute(PRINCIPAL,user.id());
        return user;
    }

    @GetMapping("/session")
    public Access.User session(HttpServletRequest request) { return current(request); }

    record BranchSelection(Long branch_id) {}

    @PostMapping("/session/branch")
    public Access.User selectBranch(@RequestBody BranchSelection form,HttpServletRequest request) {
        var session=request.getSession(false);
        var principal=access.current(session==null?null:(Long)session.getAttribute(PRINCIPAL));
        var selected=access.selectBranch(principal,form.branch_id());
        if(selected.branchId()==null)session.removeAttribute(SELECTED_BRANCH);
        else session.setAttribute(SELECTED_BRANCH,selected.branchId());
        return selected;
    }

    @DeleteMapping("/session")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        var session=request.getSession(false);
        if(session!=null) session.invalidate();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/catalog/{name}")
    public Object list(@PathVariable String name,@RequestParam(defaultValue="") String q,
                       @RequestParam(defaultValue="0") int offset,@RequestParam(defaultValue="[]") String filters,HttpServletRequest request) {
        var user=current(request);
        if(filters.length()>24000) throw Problem.invalid("Bộ lọc quá dài.");
        List<CatalogFilter> parsed;
        try { parsed=mapper.readValue(filters,new TypeReference<>() {}); }
        catch(java.io.IOException e) { throw Problem.invalid("Bộ lọc không hợp lệ."); }
        return directory.list(user,resource(name),q.strip(),offset,parsed);
    }

    @GetMapping("/catalog/{name}/{id}")
    public Object item(@PathVariable String name,@PathVariable String id,HttpServletRequest request) {
        return directory.get(current(request),resource(name),id);
    }

    @PostMapping("/catalog/{name}")
    public Object create(@PathVariable String name,@RequestBody Map<String,Object> form,HttpServletRequest request) {
        return Map.of("id",directory.save(current(request),resource(name),null,form));
    }

    @PutMapping("/catalog/{name}/{id}")
    public Object update(@PathVariable String name,@PathVariable String id,@RequestBody Map<String,Object> form,HttpServletRequest request) {
        return Map.of("id",directory.save(current(request),resource(name),id,form));
    }

    @DeleteMapping("/catalog/{name}/{id}")
    public ResponseEntity<Void> remove(@PathVariable String name,@PathVariable String id,HttpServletRequest request) {
        directory.remove(current(request),resource(name),id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/platform/branches/{branch}/manager")
    public Object manager(@PathVariable long branch,@RequestBody Map<String,Object> form,HttpServletRequest request) {
        return Map.of("id",directory.createManager(current(request),branch,form));
    }

    @PostMapping("/platform/tenants/{tenant}/owner")
    public Object owner(@PathVariable long tenant,@RequestBody Map<String,Object> form,HttpServletRequest request) {
        return Map.of("id",directory.createOwner(current(request),tenant,form));
    }

    @PostMapping("/platform/branches/{branch}/licenses")
    public Object issue(@PathVariable long branch,@RequestBody Map<String,Object> form,HttpServletRequest request) {
        access.platform(current(request));
        return Map.of("id",licenses.issue(branch,access.now(),form));
    }

    @PostMapping("/platform/licenses/{id}/revoke")
    public ResponseEntity<Void> revoke(@PathVariable long id,@RequestBody Map<String,Object> form,HttpServletRequest request) {
        access.platform(current(request));
        Object note=form.get("note");
        licenses.revoke(id,access.now(),note==null?null:note.toString().strip());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/memberships")
    public Object membership(@RequestBody Map<String,Object> form,HttpServletRequest request) {
        return payments.create(current(request),form.get("renewed_from_id")==null?"PURCHASE":"RENEW",form);
    }

    @PostMapping("/day-passes")
    public Object dayPass(@RequestBody Map<String,Object> form,HttpServletRequest request) {
        return payments.create(current(request),"DAY_PASS",form);
    }

    @GetMapping("/day-passes/offer")
    public Object dayOffer(HttpServletRequest request) {return visits.dayOffer(current(request));}

    @PostMapping("/memberships/upgrade")
    public Object upgrade(@RequestBody Map<String,Object> form,HttpServletRequest request) {
        return payments.create(current(request),"UPGRADE",form);
    }

    @GetMapping("/payments")
    public Object payments(HttpServletRequest request) { return payments.recent(current(request)); }

    @GetMapping("/payments/{id}")
    public Object payment(@PathVariable long id,HttpServletRequest request) { return payments.get(current(request),id); }

    @PostMapping({"/payments/{id}/confirm","/payments/{id}/confirm-cash"})
    public Object cash(@PathVariable long id,HttpServletRequest request) { return payments.confirm(current(request),id); }

    @PostMapping("/payments/{id}/cancel")
    public Object cancelPayment(@PathVariable long id,HttpServletRequest request) { return payments.cancel(current(request),id); }

    @GetMapping("/banks")
    public Object banks(HttpServletRequest request) {
        current(request);
        return bankQr.banks();
    }
    @PostMapping("/attendance/scan")
    public Object scan(@RequestBody Map<String,Object> form,HttpServletRequest request) {
        access.sell(current(request));
        Object code=form.containsKey("code")?form.get("code"):form.get("nfc_uid");
        return visits.scan(current(request),code==null?null:code.toString());
    }

    @GetMapping("/me/attendance")
    public Object ownAttendance(@RequestParam(required=false) String month,HttpServletRequest request) {
        return workAttendance.month(current(request),month);
    }

    @PostMapping("/me/attendance/scan")
    public Object clock(HttpServletRequest request) { return workAttendance.clock(current(request)); }

    @GetMapping("/reports/month")
    public Object report(@RequestParam String month,HttpServletRequest request) {
        return reports.month(current(request),month);
    }

    @GetMapping("/reports/equipment")
    public Object equipment(HttpServletRequest request) { return reports.equipment(current(request)); }

    private Access.User current(HttpServletRequest request) {
        HttpSession session=request.getSession(false);
        return access.current(session==null?null:(Long)session.getAttribute(PRINCIPAL),session==null?null:(Long)session.getAttribute(SELECTED_BRANCH));
    }

    private Resource resource(String name) {
        try { return Resource.valueOf(name.replace('-','_').toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw Problem.missing("Không tìm thấy danh mục."); }
    }

    @ExceptionHandler(Problem.class)
    public ResponseEntity<Map<String,String>> problem(Problem e) {
        return ResponseEntity.status(e.status).body(Map.of("code",e.code,"message",e.getMessage()));
    }

    @ExceptionHandler({IllegalArgumentException.class,DateTimeException.class})
    public ResponseEntity<Map<String,String>> invalid(RuntimeException e) {
        return ResponseEntity.badRequest().body(Map.of("code","INVALID_INPUT","message","Dữ liệu nhập không đúng định dạng."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String,String>> conflict(DataIntegrityViolationException e) {
        return ResponseEntity.status(409).body(Map.of("code","DATA_CONFLICT","message","Dữ liệu bị trùng, thiếu hoặc có liên kết cần giữ."));
    }
}
