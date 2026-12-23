package vn.gymapp.backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.gymapp.backend.controller.dto.request.platform.AccountRequest;
import vn.gymapp.backend.controller.dto.request.platform.LicenseRequest;
import vn.gymapp.backend.controller.dto.request.platform.RevokeRequest;
import vn.gymapp.backend.controller.dto.response.common.IdResponse;
import vn.gymapp.backend.controller.security.CurrentSession;
import vn.gymapp.backend.service.account.AccessService;
import vn.gymapp.backend.service.account.AccountService;
import vn.gymapp.backend.service.license.LicenseService;

@RestController
@RequestMapping("/api")
public class PlatformController {
    private final CurrentSession currentSession;
    private final AccessService access;
    private final AccountService accounts;
    private final LicenseService licenses;

    public PlatformController(CurrentSession currentSession, AccessService access, AccountService accounts, LicenseService licenses) {
        this.currentSession = currentSession;
        this.access = access;
        this.accounts = accounts;
        this.licenses = licenses;
    }

    @PostMapping("/platform/branches/{branch}/manager")
    public IdResponse manager(@PathVariable long branch,@RequestBody AccountRequest form, HttpServletRequest request) {
        return new IdResponse(accounts.createManager(currentSession.current(request), branch, form.toCommand()));
    }

    @PostMapping("/platform/tenants/{tenant}/owner")
    public IdResponse owner(@PathVariable long tenant,@RequestBody AccountRequest form, HttpServletRequest request) {
        return new IdResponse(accounts.createOwner(currentSession.current(request), tenant, form.toCommand()));
    }

    @PostMapping("/platform/branches/{branch}/licenses")
    public IdResponse issue(@PathVariable long branch,@RequestBody LicenseRequest form, HttpServletRequest request) {
        access.platform(currentSession.current(request));
        return new IdResponse(licenses.issue(branch, access.now(), form.toCommand()));
    }

    @PostMapping("/platform/licenses/{id}/revoke")
    public ResponseEntity<Void> revoke(@PathVariable long id,@RequestBody RevokeRequest form, HttpServletRequest request) {
        access.platform(currentSession.current(request));
        String note = form.note();
        licenses.revoke(id, access.now(), note==null?null:note.strip());
        return ResponseEntity.noContent().build();
    }
}
