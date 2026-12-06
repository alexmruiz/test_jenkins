package com.paymentchain.billing.controller;

import com.paymentchain.billing.common.InvoiceResponseMapper;
import com.paymentchain.billing.entities.Invoice;
import com.paymentchain.billing.exception.BusinessRuleException;
import com.paymentchain.billing.respository.InvoiceRepository;
import com.paymentchain.billing.dto.InvoiceResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceRestControllerTest {

    @Mock
    private InvoiceRepository billingRepository;

    @Mock
    private InvoiceResponseMapper invoiceResponseMapper;

    @InjectMocks
    private InvoiceRestController controller;

    @Test
    void getAllPagedReturnsMappedInvoices() throws BusinessRuleException {
        PageRequest pageable = PageRequest.of(0, 2);
        Invoice invoice = new Invoice();
        InvoiceResponse response = new InvoiceResponse();
        Page<Invoice> invoices = new PageImpl<>(List.of(invoice), pageable, 1);
        when(billingRepository.findAll(pageable)).thenReturn(invoices);
        when(invoiceResponseMapper.InvoiceToInvoiceRespose(invoice)).thenReturn(response);

        Page<InvoiceResponse> result = controller.getAllPaged(0, 2);

        assertEquals(List.of(response), result.getContent());
        assertEquals(0, result.getNumber());
        assertEquals(2, result.getSize());
        verify(billingRepository).findAll(pageable);
    }

    @Test
    void getAllPagedThrowsNotFoundWhenThereAreNoInvoices() {
        PageRequest pageable = PageRequest.of(0, 2);
        when(billingRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

        BusinessRuleException exception = assertThrows(
                BusinessRuleException.class,
                () -> controller.getAllPaged(0, 2));

        assertEquals("NO_FOUND", exception.getCode());
        assertEquals(HttpStatus.NOT_FOUND, exception.getHttpStatus());
    }
}
