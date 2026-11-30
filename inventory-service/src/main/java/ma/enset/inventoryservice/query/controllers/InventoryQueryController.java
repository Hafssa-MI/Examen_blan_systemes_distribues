package ma.enset.inventoryservice.query.controllers;

import ma.enset.commonapi.queries.inventory.GetAllCategoriesQuery;
import ma.enset.commonapi.queries.inventory.GetAllProductsQuery;
import ma.enset.commonapi.queries.inventory.GetProductByIdQuery;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.CategoryListResponse;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.entities.ProductListResponse;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/inventory/queries")
public class InventoryQueryController {

    private final QueryGateway queryGateway;

    public InventoryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/categories/all")
    public CompletableFuture<List<Category>> getAllCategories() {
        return queryGateway.query(new GetAllCategoriesQuery(),
                        ResponseTypes.instanceOf(CategoryListResponse.class))
                .thenApply(CategoryListResponse::getCategories);
    }

    @GetMapping("/products/all")
    public CompletableFuture<List<Product>> getAllProducts(
            @RequestParam(required = false) String filter) {
        return queryGateway.query(new GetAllProductsQuery(filter),
                        ResponseTypes.instanceOf(ProductListResponse.class))
                .thenApply(ProductListResponse::getProducts);
    }

    @GetMapping("/products/{id}")
    public CompletableFuture<Product> getProductById(@PathVariable String id) {
        return queryGateway.query(new GetProductByIdQuery(id),
                ResponseTypes.instanceOf(Product.class));
    }
}