package stream.api;

import common.test.tool.annotation.Difficult;
import common.test.tool.annotation.Easy;
import common.test.tool.dataset.ClassicOnlineStore;
import common.test.tool.entity.Customer;
import common.test.tool.entity.Item;

import org.junit.Test;

import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.*;

public class Exercise9Test extends ClassicOnlineStore {

    @Easy
    @Test
    public void simplestStringJoin() {
        List<Customer> customerList = this.mall.getCustomerList();

        /**
         * Collector to join customer names into a CSV string
         */
        Collector<String, StringJoiner, String> toCsv = Collector.of(
                () -> new StringJoiner(","),          // supplier
                StringJoiner::add,                    // accumulator
                StringJoiner::merge,                  // combiner
                StringJoiner::toString                 // finisher
        );

        String nameAsCsv = customerList.stream()
                .map(Customer::getName)
                .collect(toCsv);

        assertThat(nameAsCsv, is("Joe,Steven,Patrick,Diana,Chris,Kathy,Alice,Andrew,Martin,Amy"));
    }

    @Difficult
    @Test
    public void mapKeyedByItems() {
        List<Customer> customerList = this.mall.getCustomerList();

        /**
         * Collector to create Map<String, Set<String>> where
         * key = item name, value = set of customer names who want that item
         */
        Collector<Customer, ?, Map<String, Set<String>>> toItemAsKey =
                Collector.of(
                        HashMap::new,                                  // supplier
                        (map, customer) -> {                           // accumulator
                            customer.getWantToBuy().forEach(item -> {
                                map.computeIfAbsent(item.getName(), k -> new HashSet<>())
                                        .add(customer.getName());
                            });
                        },
                        (map1, map2) -> {                              // combiner
                            map2.forEach((item, customers) ->
                                    map1.merge(item, customers, (s1, s2) -> { s1.addAll(s2); return s1; }));
                            return map1;
                        }
                );

        Map<String, Set<String>> itemMap = customerList.stream()
                .parallel()
                .collect(toItemAsKey);

        assertThat(itemMap.get("plane"), containsInAnyOrder("Chris"));
        assertThat(itemMap.get("onion"), containsInAnyOrder("Patrick", "Amy"));
        assertThat(itemMap.get("ice cream"), containsInAnyOrder("Patrick", "Steven"));
        assertThat(itemMap.get("earphone"), containsInAnyOrder("Steven"));
        assertThat(itemMap.get("plate"), containsInAnyOrder("Joe", "Martin"));
        assertThat(itemMap.get("fork"), containsInAnyOrder("Joe", "Martin"));
        assertThat(itemMap.get("cable"), containsInAnyOrder("Diana", "Steven"));
        assertThat(itemMap.get("desk"), containsInAnyOrder("Alice"));
    }
}
