package com.example.hotelbooking.payment.web;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.example.hotelbooking.payment.PaymentService;
import com.example.hotelbooking.payment.PaymentService.Receipt;
import com.example.hotelbooking.payment.processor.PaymentProcessor.Method;

@RestController
public class PaymentController {

	private final PaymentService paymentService;

	public PaymentController(PaymentService paymentService) {
		this.paymentService = paymentService;
	}

	@PostMapping("/api/bookings/{bookingId}/payments")
	@ResponseStatus(HttpStatus.CREATED)
	public Receipt pay(@PathVariable UUID bookingId, @Valid @RequestBody PaymentRequest request) {
		return paymentService.pay(bookingId, request.method());
	}

	record PaymentRequest(@NotNull Method method) {
	}

}
