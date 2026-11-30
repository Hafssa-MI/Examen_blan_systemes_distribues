package ma.enset.inventoryservice.query.handlers;

import ma.enset.commonapi.events.inventory.CategoryCreatedEvent;
import ma.enset.commonapi.events.inventory.ProductCreatedEvent;
import ma.enset.commonapi.events.inventory.ProductStateChangedEvent;
import ma.enset.commonapi.events.inventory.StockUpdatedEvent;
import ma.enset.commonapi.queries.inventory.GetAllCategoriesQuery;
import ma.enset.commonapi.queries.inventory.GetAllProductsQuery;
import ma.enset.commonapi.queries.inventory.GetProductByIdQuery;
import ma.enset.inventoryservice.query.entities.Category;
import ma.enset.inventoryservice.query.entities.CategoryListResponse;
import ma.enset.inventoryservice.query.entities.Product;
import ma.enset.inventoryservice.query.entities.ProductListResponse;
import ma.enset.inventoryservice.query.repositories.CategoryRepository;
import ma.enset.inventoryservice.query.repositories.ProductRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventHandler {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public InventoryEventHandler(CategoryRepository categoryRepository,
                                 ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    // ---------- Événements ----------

    @EventHandler
    public void on(CategoryCreatedEvent event) {
        categoryRepository.save(new Category(
                event.getId(), event.getName(), event.getDescription()));
    }

    @EventHandler
    public void on(ProductCreatedEvent event) {
        productRepository.save(new Product(
                event.getId(), event.getName(), event.getPrice(),
                event.getQuantity(), event.getCategoryId(), event.getState()));
    }

    @EventHandler
    public void on(StockUpdatedEvent event) {
        Product product = productRepository.findById(event.getId()).orElseThrow();
        product.setQuantity(event.getQuantity());
        product.setState(event.getState());
        productRepository.save(product);
    }

    @EventHandler
    public void on(ProductStateChangedEvent event) {
        Product product = productRepository.findById(event.getId()).orElseThrow();
        product.setState(event.getState());
        productRepository.save(product);
    }

    // ---------- Requêtes ----------

    @QueryHandler
    public CategoryListResponse handle(GetAllCategoriesQuery query) {
        return new CategoryListResponse(categoryRepository.findAll());
    }

    @QueryHandler
    public ProductListResponse handle(GetAllProductsQuery query) {
        if (query.getFilter() == null || query.getFilter().isBlank()) {
            return new ProductListResponse(productRepository.findAll());
        }
        return new ProductListResponse(
                productRepository.findByNameContainingIgnoreCase(query.getFilter()));
    }

    @QueryHandler
    public Product handle(GetProductByIdQuery query) {
        return productRepository.findById(query.getId()).orElseThrow();
    }
}