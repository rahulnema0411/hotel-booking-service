package com.example.hotelbooking.payment.processor;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.example.hotelbooking.common.error.InvalidInputException;
import com.example.hotelbooking.payment.model.PaymentMethod;

@Component
public class ProcessorRegistry {

	private final Map<PaymentMethod, PaymentProcessor> processors = new EnumMap<>(PaymentMethod.class);

	public ProcessorRegistry(List<PaymentProcessor> processors) {
		processors.forEach(processor -> this.processors.put(processor.method(), processor));
	}

	public PaymentProcessor forMethod(PaymentMethod method) {
		PaymentProcessor processor = processors.get(method);
		if (processor == null) {
			throw new InvalidInputException("Unsupported payment method " + method);
		}
		return processor;
	}

}
