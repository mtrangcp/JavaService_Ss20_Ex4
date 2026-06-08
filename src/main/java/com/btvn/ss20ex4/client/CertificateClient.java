package com.btvn.ss20ex4.client;

import com.btvn.ss20ex4.dto.CertificateRequest;
import com.btvn.ss20ex4.dto.CertificateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "certificateClient", url = "${feign.client.config.certificateClient.url}")
public interface CertificateClient {

    @PostMapping("/certificates")
    CertificateResponse issueCertificate(@RequestBody CertificateRequest request);
}