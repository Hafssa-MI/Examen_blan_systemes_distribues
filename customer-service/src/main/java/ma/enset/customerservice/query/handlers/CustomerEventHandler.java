package ma.enset.customerservice.query.handlers;

import ma.enset.commonapi.events.customer.CustomerCreatedEvent;
import ma.enset.commonapi.events.customer.CustomerUpdatedEvent;
import ma.enset.commonapi.queries.customer.GetAllCustomersQuery;
import ma.enset.commonapi.queries.customer.GetCustomerByIdQuery;
import ma.enset.customerservice.query.entities.Customer;
import ma.enset.customerservice.query.entities.CustomerListResponse;
import ma.enset.customerservice.query.repositories.CustomerRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class CustomerEventHandler {

    private final CustomerRepository customerRepository;

    public CustomerEventHandler(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @EventHandler
    public void on(CustomerCreatedEvent event) {
        customerRepository.save(new Customer(
                event.getId(), event.getName(), event.getAddress(),
                event.getEmail(), event.getPhone()));
    }

    @EventHandler
    public void on(CustomerUpdatedEvent event) {
        Customer customer = customerRepository.findById(event.getId()).orElseThrow();
        customer.setName(event.getName());
        customer.setAddress(event.getAddress());
        customer.setEmail(event.getEmail());
        customer.setPhone(event.getPhone());
        customerRepository.save(customer);
    }

//    @QueryHandler
//    public Customer[] handle(GetAllCustomersQuery query) {
//        return customerRepository.findAll().toArray(new Customer[0]);
//    }

    @QueryHandler
    public CustomerListResponse handle(GetAllCustomersQuery query) {
        return new CustomerListResponse(customerRepository.findAll());
    }
}