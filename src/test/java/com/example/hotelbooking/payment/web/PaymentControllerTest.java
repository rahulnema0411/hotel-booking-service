package com.example.hotelbooking.payment.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.example.hotelbooking.booking.model.Booking;
import com.example.hotelbooking.common.error.InvalidStateException;
import com.example.hotelbooking.payment.PaymentService;
import com.example.hotelbooking.payment.PaymentService.Receipt;
import com.example.hotelbooking.payment.model.PaymentMethod;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

	private static final UUID BOOKING_ID = UUID.randomUUID();

	@Autowired
	private MockMvcTester mvc;

	@MockitoBean
	private PaymentService paymentService;

	@Test
	void paysForBooking() {
		given(paymentService.pay(BOOKING_ID, PaymentMethod.UPI)).willReturn(
				new Receipt(UUID.randomUUID(), BOOKING_ID, PaymentMethod.UPI, true, "upi-ref", Booking.Status.CONFIRMED));

		assertThat(pay("""
				{ "method": "UPI" }
				""")).hasStatus(HttpStatus.CREATED).bodyJson().extractingPath("$.bookingStatus").isEqualTo("CONFIRMED");
	}

	@Test
	void rejectsMissingMethod() {
		assertThat(pay("{}")).hasStatus(HttpStatus.BAD_REQUEST);
	}

	@Test
	void returnsConflictWhenBookingIsNotPayable() {
		given(paymentService.pay(BOOKING_ID, PaymentMethod.UPI)).willThrow(new InvalidStateException("Booking is CANCELLED"));

		assertThat(pay("""
				{ "method": "UPI" }
				""")).hasStatus(HttpStatus.CONFLICT);
	}

	private MockMvcTester.MockMvcRequestBuilder pay(String json) {
		return mvc.post()
			.uri("/api/bookings/{bookingId}/payments", BOOKING_ID)
			.contentType(MediaType.APPLICATION_JSON)
			.content(json);
	}

}
