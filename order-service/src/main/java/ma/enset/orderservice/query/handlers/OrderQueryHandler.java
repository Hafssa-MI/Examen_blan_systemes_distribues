package ma.enset.orderservice.query.handlers;

import ma.enset.commonapi.queries.order.GetAllOrderQuery;
import ma.enset.commonapi.queries.order.GetOrderByIdQuery;
import ma.enset.orderservice.query.entities.Order;
import ma.enset.orderservice.query.entities.OrderListResponse;
import ma.enset.orderservice.query.repositories.OrderRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class OrderQueryHandler {

    private final OrderRepository repository;

    public OrderQueryHandler(OrderRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public OrderListResponse handle(GetAllOrderQuery query) {
        String customerId = query.getFilter();
        return new OrderListResponse(customerId == null || customerId.isBlank()
                ? repository.findAll()
                : repository.findByCustomerId(customerId));
    }

    @QueryHandler
    public Order handle(GetOrderByIdQuery query) {
        return repository.findById(query.getId()).orElse(null);
    }
}