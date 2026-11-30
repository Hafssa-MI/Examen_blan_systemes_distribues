package ma.enset.inventoryservice.command.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.commonapi.commands.inventory.ChangeProductStateCommand;
import ma.enset.commonapi.commands.inventory.CreateProductCommand;
import ma.enset.commonapi.commands.inventory.UpdateStockCommand;
import ma.enset.commonapi.enums.ProductState;
import ma.enset.commonapi.events.inventory.ProductCreatedEvent;
import ma.enset.commonapi.events.inventory.ProductStateChangedEvent;
import ma.enset.commonapi.events.inventory.StockUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

@Aggregate
@NoArgsConstructor
public class ProductAggregate {

    @AggregateIdentifier
    private String id;
    private int quantity;
    private ProductState state;

    @CommandHandler
    public ProductAggregate(CreateProductCommand command) {
        if (command.getName() == null || command.getName().isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
        if (command.getPrice() == null || command.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le prix doit être positif ou nul");
        }
        if (command.getQuantity() < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        if (command.getCategoryId() == null || command.getCategoryId().isBlank()) {
            throw new IllegalArgumentException("La catégorie est obligatoire");
        }
        ProductState initialState = command.getQuantity() > 0
                ? ProductState.AVAILABLE : ProductState.OUT_OF_STOCK;
        AggregateLifecycle.apply(new ProductCreatedEvent(
                command.getId(), command.getName(), command.getPrice(),
                command.getQuantity(), command.getCategoryId(), initialState));
    }

    @EventSourcingHandler
    public void on(ProductCreatedEvent event) {
        this.id = event.getId();
        this.quantity = event.getQuantity();
        this.state = event.getState();
    }

    @CommandHandler
    public void handle(UpdateStockCommand command) {
        int newQuantity = this.quantity + command.getQuantity();
        if (newQuantity < 0) {
            throw new IllegalStateException("Stock insuffisant : disponible = "
                    + this.quantity + ", demandé = " + (-command.getQuantity()));
        }
        ProductState newState = this.state;
        if (this.state == ProductState.AVAILABLE || this.state == ProductState.OUT_OF_STOCK) {
            newState = newQuantity > 0 ? ProductState.AVAILABLE : ProductState.OUT_OF_STOCK;
        }
        AggregateLifecycle.apply(new StockUpdatedEvent(command.getId(), newQuantity, newState));
    }

    @EventSourcingHandler
    public void on(StockUpdatedEvent event) {
        this.quantity = event.getQuantity();
        this.state = event.getState();
    }

    @CommandHandler
    public void handle(ChangeProductStateCommand command) {
        if (command.getState() == null) {
            throw new IllegalArgumentException("L'état du produit est obligatoire");
        }
        AggregateLifecycle.apply(new ProductStateChangedEvent(command.getId(), command.getState()));
    }

    @EventSourcingHandler
    public void on(ProductStateChangedEvent event) {
        this.state = event.getState();
    }
}