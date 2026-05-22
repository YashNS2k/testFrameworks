package pages;

import org.openqa.selenium.By;

import java.util.List;
import java.util.stream.Collectors;

public class CartPage extends BasePage {

    private static final By CART_ITEMS  = By.className("inventory_item_name");
    private static final By CHECKOUT_BTN = By.id("checkout");

    public List<String> getCartItemNames() {
        return driver.findElements(CART_ITEMS).stream()
                .map(e -> e.getText())
                .collect(Collectors.toList());
    }

    public CheckoutPage proceedToCheckout() {
        log.info("Proceeding to checkout");
        click(CHECKOUT_BTN);
        return new CheckoutPage();
    }
}
