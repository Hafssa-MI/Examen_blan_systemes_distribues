package ma.enset.customerservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.customer.CreateCustomerCommand;
import ma.enset.commonapi.commands.customer.UpdateCustomerCommand;
import ma.enset.commonapi.events.customer.CustomerCreatedEvent;
import ma.enset.commonapi.events.customer.CustomerUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class CustomerAggregate {

    @AggregateIdentifier
    private String id;
    private String name;
    private String address;
    private String email;
    private String phone;

    @CommandHandler
    public CustomerAggregate(CreateCustomerCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        AggregateLifecycle.apply(new CustomerCreatedEvent(
                command.getId(), command.getName(), command.getAddress(),
                command.getEmail(), command.getPhone()));
    }

    @EventSourcingHandler
    public void on(CustomerCreatedEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }

    @CommandHandler
    public void handle(UpdateCustomerCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du client est obligatoire");
        }
        AggregateLifecycle.apply(new CustomerUpdatedEvent(
                command.getId(), command.getName(), command.getAddress(),
                command.getEmail(), command.getPhone()));
    }

    @EventSourcingHandler
    public void on(CustomerUpdatedEvent event) {
        this.name = event.getName();
        this.address = event.getAddress();
        this.email = event.getEmail();
        this.phone = event.getPhone();
    }
}