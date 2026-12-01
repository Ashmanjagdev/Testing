package com.upi.transactionhistory.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.upi.transactionhistory.config.SecurityConfig;

import com.upi.transactionhistory.TestData;
import com.upi.transactionhistory.domain.StatementPeriod;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionOverview;
import com.upi.transactionhistory.dto.TransactionSearchRequest;
import com.upi.transactionhistory.exception.InvalidFilterException;
import com.upi.transactionhistory.service.TransactionCriteriaFactory;
import com.upi.transactionhistory.service.TransactionExportService;
import com.upi.transactionhistory.service.TransactionOverviewService;
import com.upi.transactionhistory.security.AccountPrincipal;
import com.upi.transactionhistory.service.TransactionQueryService;

@WebMvcTest(TransactionController.class)
@Import(SecurityConfig.class)
class TransactionControllerTest {

    private static final String BASE_URL = "/api/v1/transactions";
    private static final AccountPrincipal RAHUL = new AccountPrincipal("rahul", "secret", "ACC1", "Rahul Sharma");

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionCriteriaFactory criteriaFactory;

    @MockBean
    private TransactionQueryService queryService;

    @MockBean
    private TransactionOverviewService overviewService;

    @MockBean
    private TransactionExportService exportService;

    @Test
    void searchBindsFiltersAndReturnsPage() throws Exception {
        TransactionCriteria criteria = TestData.criteria();
        TransactionSearchRequest expected = new TransactionSearchRequest(StatementPeriod.LAST_MONTH,
                LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 15), new BigDecimal("100"), new BigDecimal("500"));
        when(criteriaFactory.create("ACC1", expected)).thenReturn(criteria);
        when(queryService.search(criteria, 2, 10)).thenReturn(TestData.page("T1"));

        mockMvc.perform(signedIn(get(BASE_URL))
                        .param("period", "LAST_MONTH")
                        .param("fromDate", "2026-10-01")
                        .param("toDate", "2026-10-15")
                        .param("minAmount", "100")
                        .param("maxAmount", "500")
                        .param("page", "2")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.transactions[0].transactionRef").value("T1"))
                .andExpect(jsonPath("$.transactions[0].amount").value(250.50))
                .andExpect(jsonPath("$.transactions[0].createdAt").value("2026-10-10T05:30:00Z"))
                .andExpect(jsonPath("$.hasNext").value(false));
    }

    @Test
    void searchUsesDefaultPeriodAndPaging() throws Exception {
        TransactionCriteria criteria = TestData.criteria();
        when(criteriaFactory.create(eq("ACC1"), any())).thenReturn(criteria);
        when(queryService.search(criteria, 0, 20)).thenReturn(TestData.page("T1"));

        mockMvc.perform(signedIn(get(BASE_URL))).andExpect(status().isOk());

        verify(criteriaFactory).create("ACC1", new TransactionSearchRequest(null, null, null, null, null));
        verify(queryService).search(criteria, 0, 20);
    }

    @Test
    void rejectsPageSizeAboveLimit() throws Exception {
        mockMvc.perform(signedIn(get(BASE_URL)).param("size", "500"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(queryService);
    }

    @Test
    void rejectsNegativeAmount() throws Exception {
        mockMvc.perform(signedIn(get(BASE_URL)).param("minAmount", "-1"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(queryService);
    }

    @Test
    void rejectsInvalidDate() throws Exception {
        mockMvc.perform(signedIn(get(BASE_URL)).param("fromDate", "01-10-2026"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestForInvalidFilter() throws Exception {
        when(criteriaFactory.create(eq("ACC1"), any())).thenThrow(new InvalidFilterException("fromDate must not be after toDate"));

        mockMvc.perform(signedIn(get(BASE_URL)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("fromDate must not be after toDate"));
    }

    @Test
    void overviewReturnsBothMonths() throws Exception {
        when(overviewService.overview("ACC1", 5))
                .thenReturn(new TransactionOverview(TestData.page("OCT"), TestData.page("SEP")));

        mockMvc.perform(signedIn(get(BASE_URL + "/overview").param("size", "5")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastMonth.transactions[0].transactionRef").value("OCT"))
                .andExpect(jsonPath("$.monthBeforeLast.transactions[0].transactionRef").value("SEP"));
    }

    @Test
    void exportStreamsCsvAsynchronously() throws Exception {
        TransactionCriteria criteria = TestData.criteria();
        when(criteriaFactory.create(eq("ACC1"), any())).thenReturn(criteria);
        doAnswer(invocation -> {
            invocation.getArgument(1, OutputStream.class).write("transaction_ref\nT1\n".getBytes(StandardCharsets.UTF_8));
            return null;
        }).when(exportService).export(eq(criteria), any());

        MvcResult result = mockMvc.perform(signedIn(get(BASE_URL + "/export").param("period", "LAST_MONTH")))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/csv")))
                .andExpect(header().string("Content-Disposition", containsString("transactions-ACC1.csv")))
                .andExpect(content().string("transaction_ref\nT1\n"));
    }

    @Test
    void searchRequiresLogin() throws Exception {
        mockMvc.perform(get(BASE_URL)).andExpect(status().isUnauthorized());
        verifyNoInteractions(queryService);
    }

    private static MockHttpServletRequestBuilder signedIn(MockHttpServletRequestBuilder request) {
        return request.with(user(RAHUL));
    }
}
