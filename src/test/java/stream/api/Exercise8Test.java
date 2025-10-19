package stream.api;

import common.test.tool.annotation.Difficult;
import common.test.tool.dataset.ClassicOnlineStore;
import common.test.tool.entity.Customer;
import common.test.tool.entity.Item;
import common.test.tool.entity.Shop;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.Test;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.Assert.*;

public class Exercise8Test extends ClassicOnlineStore {

    @Difficult
    @Test
    public void itemsNotOnSale() {
        // Collect all item names that are on sale in any shop
        Set<String> itemsOnSale = this.mall.getShopList().stream()
                .flatMap(shop -> shop.getItemList().stream())
                .map(Item::getName)
                .collect(Collectors.toSet());

        // Collect all desired item names by customers that are NOT on sale
        Set<String> itemSetNotOnSale = this.mall.getCustomerList().stream()
                .flatMap(customer -> customer.getWantToBuy().stream())
                .map(Item::getName)
                .filter(name -> !itemsOnSale.contains(name))
                .collect(Collectors.toSet());

        assertThat(itemSetNotOnSale, hasSize(3));
        assertThat(itemSetNotOnSale, hasItems("bag", "pants", "coat"));
    }

    @Difficult
    @Test
    public void havingEnoughMoney() {
        // Map of item name -> cheapest price across all shops
        var cheapestItems = this.mall.getShopList().stream()
                .flatMap(shop -> shop.getItemList().stream())
                .collect(Collectors.groupingBy(
                        Item::getName,
                        Collectors.mapping(
                                item -> (long) item.getPrice(), // explicit cast to long
                                Collectors.minBy(Long::compare)
                        )
                ));

        // Filter customers who can afford all items they want
        List<String> customerNameList = this.mall.getCustomerList().stream()
                .filter(customer -> {
                    long totalCost = customer.getWantToBuy().stream()
                            .map(Item::getName)
                            .mapToLong(name -> cheapestItems.getOrDefault(name, Optional.of(0L)).orElse(0L))
                            .sum();
                    // Use the 'money' field from Customer class
                    return totalCost <= customer.money;
                })
                .map(Customer::getName)
                .collect(Collectors.toList());

        assertThat(customerNameList, hasSize(7));
        assertThat(customerNameList, hasItems("Joe", "Patrick", "Chris", "Kathy", "Alice", "Andrew", "Amy"));
    }
}
