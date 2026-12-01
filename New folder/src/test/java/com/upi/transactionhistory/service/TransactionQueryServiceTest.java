package com.upi.transactionhistory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;

import com.upi.transactionhistory.TestData;
import com.upi.transactionhistory.dto.TransactionCriteria;
import com.upi.transactionhistory.dto.TransactionPage;
import com.upi.transactionhistory.dto.TransactionResponse;
import com.upi.transactionhistory.repository.TransactionRepository;

class TransactionQueryServiceTest {

    private final TransactionRepository repository = mock(TransactionRepository.class);
    private final TransactionQueryService service = new TransactionQueryService(repository);

    @Test
    void mapsSliceToPage() {
        TransactionCriteria criteria = TestData.criteria();
        List<TransactionResponse> rows = List.of(TestData.response("T1", "Lunch"), TestData.response("T2", "Fuel"));
        PageRequest pageable = PageRequest.of(1, 2);
        when(repository.search(criteria.accountId(), criteria.from(), criteria.to(),
                criteria.minAmount(), criteria.maxAmount(), pageable))
                .thenReturn(new SliceImpl<>(rows, pageable, true));

        TransactionPage page = service.search(criteria, 1, 2);

        assertThat(page.transactions()).containsExactlyElementsOf(rows);
        assertThat(page.page()).isEqualTo(1);
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.hasNext()).isTrue();
    }
}
