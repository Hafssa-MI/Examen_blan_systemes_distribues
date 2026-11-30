package ma.enset.orderservice.query.controllers;

import ma.enset.commonapi.queries.order.GetAllOrderQuery;
import ma.enset.commonapi.queries.order.GetOrderByIdQuery;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderListResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/order/queries")
public class OrderQueryController {

    private final QueryGateway queryGateway;

    public OrderQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Order>> all(@RequestParam(required = false) String filter) {
        return queryGateway.query(new GetAllOrderQuery(filter),
                        ResponseTypes.instanceOf(OrderListResponse.class))
                .thenApply(OrderListResponse::getOrders);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Order> byId(@PathVariable String id) {
        return queryGateway.query(new GetOrderByIdQuery(id),
                ResponseTypes.instanceOf(Order.class));
    }
}