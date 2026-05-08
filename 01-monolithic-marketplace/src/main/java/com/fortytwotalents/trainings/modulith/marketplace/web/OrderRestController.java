package com.fortytwotalents.trainings.modulith.marketplace.web;

import com.fortytwotalents.trainings.modulith.marketplace.exceptions.OrderNotFoundException;
import com.fortytwotalents.trainings.modulith.marketplace.models.CreateOrderRequest;
import com.fortytwotalents.trainings.modulith.marketplace.models.CreateOrderResponse;
import com.fortytwotalents.trainings.modulith.marketplace.models.OrderDto;
import com.fortytwotalents.trainings.modulith.marketplace.models.OrderView;
import com.fortytwotalents.trainings.modulith.marketplace.services.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
class OrderRestController {

	private static final Logger log = LoggerFactory.getLogger(OrderRestController.class);

	private final OrderService orderService;

	OrderRestController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	CreateOrderResponse placeOrder(@Valid @RequestBody CreateOrderRequest request) {
		return orderService.placeOrder(request);
	}

	@GetMapping("/{orderNumber}")
	OrderDto getOrder(@PathVariable("orderNumber") String orderNumber) {
		log.info("Fetching order by orderNumber: {}", orderNumber);
		return orderService.findOrder(orderNumber)
			.orElseThrow(() -> OrderNotFoundException.forOrderNumber(orderNumber));
	}

	@GetMapping
	List<OrderView> getOrders() {
		return orderService.findAllOrders();
	}

}
