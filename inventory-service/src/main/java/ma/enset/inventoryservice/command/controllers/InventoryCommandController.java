package ma.enset.inventoryservice.command.controllers;

import ma.enset.commonapi.commands.inventory.ChangeProductStateCommand;
import ma.enset.commonapi.commands.inventory.CreateCategoryCommand;
import ma.enset.commonapi.commands.inventory.CreateProductCommand;
import ma.enset.commonapi.commands.inventory.UpdateStockCommand;
import ma.enset.commonapi.dtos.inventory.CategoryRequestDTO;
import ma.enset.commonapi.dtos.inventory.ProductRequestDTO;
import ma.enset.commonapi.enums.ProductState;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/inventory/commands")
public class InventoryCommandController {

    private final CommandGateway commandGateway;

    public InventoryCommandController(CommandGateway commandGateway) {
        this.commandGateway = commandGateway;
    }

    @PostMapping("/categories/create")
    public CompletableFuture<String> createCategory(@RequestBody CategoryRequestDTO request) {
        return commandGateway.send(new CreateCategoryCommand(
                UUID.randomUUID().toString(),
                request.getName(), request.getDescription()));
    }

    @PostMapping("/products/create")
    public CompletableFuture<String> createProduct(@RequestBody ProductRequestDTO request) {
        return commandGateway.send(new CreateProductCommand(
                UUID.randomUUID().toString(),
                request.getName(), request.getPrice(),
                request.getQuantity(), request.getCategoryId()));
    }

    // quantity = delta (ex. 10 pour ajouter, -3 pour retirer)
    @PutMapping("/products/{id}/stock")
    public CompletableFuture<String> updateStock(@PathVariable String id,
                                                 @RequestParam int quantity) {
        return commandGateway.send(new UpdateStockCommand(id, quantity));
    }

    @PutMapping("/products/{id}/state")
    public CompletableFuture<String> changeState(@PathVariable String id,
                                                 @RequestParam ProductState state) {
        return commandGateway.send(new ChangeProductStateCommand(id, state));
    }
}