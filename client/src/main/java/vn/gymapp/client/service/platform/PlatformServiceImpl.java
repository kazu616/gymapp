package vn.gymapp.client.service.platform;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.model.dto.request.platform.IssueLicenseRequest;
import vn.gymapp.client.model.dto.request.platform.RevokeLicenseRequest;
import vn.gymapp.client.model.dto.response.common.SavedResponse;
import vn.gymapp.client.repository.PlatformRepository;

public final class PlatformServiceImpl implements PlatformService {
    private final PlatformRepository repository;

    public PlatformServiceImpl(PlatformRepository repository) {
        this.repository = repository;
    }

    @Override
    public SavedResponse createOwner(String tenant, CreateAccountRequest body) throws IOException {
        return repository.createOwner(tenant, body);
    }

    @Override
    public SavedResponse createManager(String branch, CreateAccountRequest body) throws IOException {
        return repository.createManager(branch, body);
    }

    @Override
    public SavedResponse issueLicense(String branch, IssueLicenseRequest body) throws IOException {
        return repository.issueLicense(branch, body);
    }

    @Override
    public Void revokeLicense(String license, RevokeLicenseRequest body) throws IOException {
        repository.revokeLicense(license, body);
        return null;
    }
}
