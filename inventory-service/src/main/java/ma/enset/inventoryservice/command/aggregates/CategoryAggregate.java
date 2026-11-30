package ma.enset.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.inventory.CreateCategoryCommand;
import ma.enset.commonapi.events.inventory.CategoryCreatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class CategoryAggregate {

    @AggregateIdentifier
    private String id;
    private String name;
    private String description;

    @CommandHandler
    public CategoryAggregate(CreateCategoryCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire");
        }
        AggregateLifecycle.apply(new CategoryCreatedEvent(
                command.getId(), command.getName(), command.getDescription()));
    }

    @EventSourcingHandler
    public void on(CategoryCreatedEvent event) {
        this.id = event.getId();
        this.name = event.getName();
        this.description = event.getDescription();
    }
}