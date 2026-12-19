package com.example.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private PaymentGateway gateway;

    @InjectMocks
    private OrderService service;

    @Test
    void successfulPaymentReturnsPaidAndChargesDiscountedTotal() {
        when(gateway.charge("C-100", 108.0)).thenReturn(true);

        Order order = service.checkout("C-100", 2, 60.0);

        assertEquals("PAID", order.getStatus());
        assertEquals(108.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-100", 108.0);
    }

    @Test
    void declinedPaymentReturnsFailed() {
        when(gateway.charge("C-200", 40.0)).thenReturn(false);

        Order order = service.checkout("C-200", 2, 20.0);

        assertEquals("FAILED", order.getStatus());
        assertEquals(40.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-200", 40.0);
    }

    @Test
    void nullCustomerIdIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout(null, 1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void blankCustomerIdIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("   ", 1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroQuantityIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-300", 0, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeQuantityIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-300", -1, 10.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void zeroUnitPriceIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-400", 1, 0.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void negativeUnitPriceIsRejectedWithoutCallingGateway() {
        assertThrows(IllegalArgumentException.class,
                () -> service.checkout("C-400", 1, -5.0));
        verifyNoInteractions(gateway);
    }

    @Test
    void subtotalExactly100DoesNotReceiveDiscount() {
        when(gateway.charge("C-500", 100.0)).thenReturn(true);

        Order order = service.checkout("C-500", 2, 50.0);

        assertEquals(100.0, order.getTotal(), 0.0001);
        verify(gateway).charge("C-500", 100.0);
    }

    @Test
    void subtotalAbove100ReceivesTenPercentDiscount() {
        when(gateway.charge("C-600", 90.009)).thenReturn(true);

        Order order = service.checkout("C-600", 1, 100.01);

        assertEquals(90.009, order.getTotal(), 0.0001);
        verify(gateway).charge("C-600", 90.009);
    }
}
