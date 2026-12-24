package vn.gymapp.client.service.platform;

import java.io.IOException;
import vn.gymapp.client.model.dto.request.platform.CreateAccountRequest;
import vn.gymapp.client.model.dto.request.platform.IssueLicenseRequest;
import vn.gymapp.client.model.dto.request.platform.RevokeLicenseRequest;
import vn.gymapp.client.model.dto.response.common.SavedResponse;

public interface PlatformService {
    SavedResponse createOwner(String tenant, CreateAccountRequest body) throws IOException;

    SavedResponse createManager(String branch, CreateAccountRequest body) throws IOException;

    SavedResponse issueLicense(String branch, IssueLicenseRequest body) throws IOException;

    Void revokeLicense(String license, RevokeLicenseRequest body) throws IOException;
}
