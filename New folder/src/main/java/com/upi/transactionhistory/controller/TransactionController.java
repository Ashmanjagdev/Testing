package com.upi.transactionhistory.controller;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.upi.transactionhistory.dto.AccountProfile;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionOverview;
import com.upi.transactionhistory.dto.TransactionPage;
import com.upi.transactionhistory.dto.TransactionSearchRequest;
import com.upi.transactionhistory.security.AccountPrincipal;
import com.upi.transactionhistory.service.TransactionCriteriaFactory;
import com.upi.transactionhistory.service.TransactionExportService;
import com.upi.transactionhistory.service.TransactionOverviewService;
import com.upi.transactionhistory.service.TransactionQueryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
public class TransactionController {

    private static final MediaType TEXT_CSV = new MediaType("text", "csv");

    private final TransactionCriteriaFactory criteriaFactory;
    private final TransactionQueryService queryService;
    private final TransactionOverviewService overviewService;
    private final TransactionExportService exportService;

    public TransactionController(TransactionCriteriaFactory criteriaFactory,
                                 TransactionQueryService queryService,
                                 TransactionOverviewService overviewService,
                                 TransactionExportService exportService) {
        this.criteriaFactory = criteriaFactory;
        this.queryService = queryService;
        this.overviewService = overviewService;
        this.exportService = exportService;
    }

    @GetMapping("/api/v1/me")
    public AccountProfile me(Authentication authentication) {
        AccountPrincipal principal = principal(authentication);
        return new AccountProfile(principal.getUsername(), principal.getDisplayName(), principal.getAccountId());
    }

    @GetMapping("/api/v1/transactions")
    public TransactionPage search(Authentication authentication,
                                  @Valid TransactionSearchRequest request,
                                  @RequestParam(defaultValue = "0") @Min(0) int page,
                                  @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return queryService.search(criteriaFactory.create(principal(authentication).getAccountId(), request), page, size);
    }

    @GetMapping("/api/v1/transactions/overview")
    public TransactionOverview overview(Authentication authentication,
                                        @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return overviewService.overview(principal(authentication).getAccountId(), size);
    }

    @GetMapping("/api/v1/transactions/export")
    public ResponseEntity<StreamingResponseBody> export(Authentication authentication,
                                                        @Valid TransactionSearchRequest request) {
        AccountPrincipal principal = principal(authentication);
        TransactionCriteria criteria = criteriaFactory.create(principal.getAccountId(), request);
        StreamingResponseBody body = outputStream -> exportService.export(criteria, outputStream);
        String fileName = "transactions-" + principal.getAccountId() + ".csv";
        return ResponseEntity.ok()
                .contentType(TEXT_CSV)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                .body(body);
    }

    private static AccountPrincipal principal(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof AccountPrincipal principal) {
            return principal;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
    }
}
