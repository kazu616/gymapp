package vn.gymapp.client.service.impl;

import java.io.IOException;
import vn.gymapp.client.data.GymApi;
import vn.gymapp.client.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.dto.request.platform.IssueLicenseRequest;
import vn.gymapp.client.dto.request.platform.RevokeLicenseRequest;
import vn.gymapp.client.dto.response.common.SavedResponse;
import vn.gymapp.client.service.PlatformService;

public final class PlatformServiceImpl implements PlatformService {
    private final GymApi gymApi;

    public PlatformServiceImpl(GymApi gymApi) {
        this.gymApi = gymApi;
    }

    @Override
    public SavedResponse createOwner(String tenant, CreateAccountRequest body) throws IOException {
        return gymApi.createOwner(tenant, body);
    }

    @Override
    public SavedResponse createManager(String branch, CreateAccountRequest body) throws IOException {
        return gymApi.createManager(branch, body);
    }

    @Override
    public SavedResponse issueLicense(String branch, IssueLicenseRequest body) throws IOException {
        return gymApi.issueLicense(branch, body);
    }

    @Override
    public Void revokeLicense(String license, RevokeLicenseRequest body) throws IOException {
        gymApi.revokeLicense(license, body);
        return null;
    }
}
