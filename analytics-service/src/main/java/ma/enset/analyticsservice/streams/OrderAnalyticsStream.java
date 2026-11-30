package ma.enset.analyticsservice.streams;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.TopicBuilder;

import java.math.BigDecimal;
import java.time.Duration;

@Configuration
@EnableKafkaStreams
public class OrderAnalyticsStream {

    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name("orders-topic").partitions(1).replicas(1).build();
    }

    @Bean
    public KStream<String, String> ordersStream(StreamsBuilder builder) {
        KStream<String, String> stream =
                builder.stream("orders-topic", Consumed.with(Serdes.String(), Serdes.String()));

        stream.groupByKey(Grouped.with(Serdes.String(), Serdes.String()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
                .aggregate(
                        () -> "0;0",                       // nombre;total
                        (key, amount, current) -> {
                            String[] parts = current.split(";");
                            long count = Long.parseLong(parts[0]) + 1;
                            BigDecimal total = new BigDecimal(parts[1]).add(new BigDecimal(amount));
                            return count + ";" + total.toPlainString();
                        },
                        Materialized.<String, String, WindowStore<Bytes, byte[]>>as("orders-stats")
                                .withKeySerde(Serdes.String())
                                .withValueSerde(Serdes.String()))
                .toStream()
                .foreach((window, value) -> System.out.println(
                        "Fenetre " + window.window().startTime() + " -> " + value));

        return stream;
    }
}