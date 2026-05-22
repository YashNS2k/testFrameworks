package pages;

import org.openqa.selenium.By;

public class InventoryPage extends BasePage {

    private static final By PAGE_TITLE  = By.className("title");
    private static final By CART_BADGE  = By.className("shopping_cart_badge");
    private static final By CART_LINK   = By.className("shopping_cart_link");

    private By addToCartButton(String itemName) {
        String id = "add-to-cart-" + itemName.toLowerCase().replace(" ", "-");
        return By.id(id);
    }

    public boolean isLoaded() {
        return isDisplayed(PAGE_TITLE) && getText(PAGE_TITLE).equalsIgnoreCase("Products");
    }

    public InventoryPage addItemToCart(String itemName) {
        log.info("Add to cart | item={}", itemName);
        click(addToCartButton(itemName));
        return this;
    }

    public int getCartCount() {
        if (!isDisplayed(CART_BADGE)) return 0;
        return Integer.parseInt(getText(CART_BADGE));
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage();
    }
}
