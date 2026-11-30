package ma.enset.customerservice.query.controllers;

import ma.enset.commonapi.queries.customer.GetAllCustomersQuery;
import ma.enset.commonapi.queries.customer.GetCustomerByIdQuery;
import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.entities.CustomerListResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/customers/queries")
public class CustomerQueryController {

    private final QueryGateway queryGateway;

    public CustomerQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Customer>> getAllCustomers() {
        return queryGateway.query(new GetAllCustomersQuery(),
                        ResponseTypes.instanceOf(CustomerListResponse.class))
                .thenApply(CustomerListResponse::getCustomers);
    }

    @GetMapping("/{id}")
    public CompletableFuture<Customer> getCustomerById(@PathVariable String id) {
        return queryGateway.query(new GetCustomerByIdQuery(id),
                ResponseTypes.instanceOf(Customer.class));
    }
}