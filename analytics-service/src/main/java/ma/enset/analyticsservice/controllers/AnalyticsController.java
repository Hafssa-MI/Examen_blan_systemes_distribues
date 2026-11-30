package ma.enset.analyticsservice.controllers;

import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RestController
public class AnalyticsController {

    private final StreamsBuilderFactoryBean factory;

    public AnalyticsController(StreamsBuilderFactoryBean factory) {
        this.factory = factory;
    }

    public record OrderStats(Instant windowStart, long count, BigDecimal total) {
    }

    @GetMapping("/api/analytics/orders")
    public List<OrderStats> stats() {
        ReadOnlyWindowStore<String, String> store = factory.getKafkaStreams().store(
                StoreQueryParameters.fromNameAndType(
                        "orders-stats", QueryableStoreTypes.windowStore()));

        List<OrderStats> result = new ArrayList<>();
        Instant now = Instant.now();
        try (var iterator = store.fetchAll(now.minus(Duration.ofMinutes(10)), now)) {
            iterator.forEachRemaining(entry -> {
                String[] parts = entry.value.split(";");
                result.add(new OrderStats(entry.key.window().startTime(),
                        Long.parseLong(parts[0]), new BigDecimal(parts[1])));
            });
        }
        return result;
    }
}