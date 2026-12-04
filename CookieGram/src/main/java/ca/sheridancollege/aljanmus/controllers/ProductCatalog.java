package ca.sheridancollege.aljanmus.controllers;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

/**
 * Holds the list of cookies CookieGram sells, with their
 * prices, images, ingredients and allergen information.
 */
@Component
public class ProductCatalog {

    // The three cookie bases
    private static final String CLASSIC = "Classic";
    private static final String CHOCOLATE = "Chocolate";
    private static final String DIETARY = "Dietary";

    // All cookies are baked in the same kitchen
    private static final String SHARED_KITCHEN = "Peanuts, Tree nuts";

    /*
     * The cookies we sell, grouped by base.
     * Image files are in src/main/resources/static/images/
     */
    private final List<Product> products = new CopyOnWriteArrayList<>(List.of(

        // Classic base
        new Product(
            "chocolate-chip", CLASSIC,
            "Chocolate Chip",
            "Our classic soft cookie loaded with chocolate chips.",
            new BigDecimal("2.50"),
            "chocolate.jpeg",
            "Wheat flour, butter, brown sugar, sugar, eggs, chocolate chips "
                + "(sugar, cocoa mass, cocoa butter, soy lecithin), vanilla, "
                + "baking soda, salt.",
            "Wheat, Milk, Eggs, Soy",
            SHARED_KITCHEN
        ),

        new Product(
            "sugar", CLASSIC,
            "Sugar Cookie",
            "Soft and buttery, finished with a light sugar sparkle.",
            new BigDecimal("2.25"),
            "Sugar Cookie.jpeg",
            "Wheat flour, butter, sugar, eggs, vanilla, baking powder, salt.",
            "Wheat, Milk, Eggs",
            SHARED_KITCHEN
        ),

        new Product(
            "oatmeal", CLASSIC,
            "Oatmeal",
            "Chewy oats with brown sugar and a hint of cinnamon.",
            new BigDecimal("2.50"),
            "Oatmeal.jpeg",
            "Rolled oats, wheat flour, butter, brown sugar, eggs, cinnamon, "
                + "baking soda, salt.",
            "Wheat, Milk, Eggs",
            SHARED_KITCHEN
        ),

        new Product(
            "peanut-butter", CLASSIC,
            "Peanut Butter",
            "Rich peanut butter cookie with the classic fork-press top.",
            new BigDecimal("2.75"),
            "Peanut Butter.jpeg",
            "Peanut butter (peanuts, salt), wheat flour, butter, sugar, "
                + "brown sugar, eggs, baking soda.",
            "Peanuts, Wheat, Milk, Eggs",
            "Tree nuts"
        ),

        // Chocolate base
        new Product(
            "double-chocolate", CHOCOLATE,
            "Double Chocolate",
            "Rich chocolate dough with dark chocolate chunks.",
            new BigDecimal("3.00"),
            "Double Chocolate.jpeg",
            "Wheat flour, butter, sugar, cocoa powder, eggs, dark chocolate "
                + "chunks (cocoa mass, sugar, soy lecithin), vanilla, "
                + "baking soda, salt.",
            "Wheat, Milk, Eggs, Soy",
            SHARED_KITCHEN
        ),

        new Product(
            "brownie", CHOCOLATE,
            "Brownie",
            "Crackly on top and fudgy inside, like a brownie in cookie form.",
            new BigDecimal("3.25"),
            "Brownie.jpeg",
            "Dark chocolate (cocoa mass, sugar, soy lecithin), sugar, butter, "
                + "eggs, wheat flour, cocoa powder, vanilla, salt.",
            "Wheat, Milk, Eggs, Soy",
            SHARED_KITCHEN
        ),

        new Product(
            "fudge", CHOCOLATE,
            "Fudge",
            "Soft chocolate cookie with a gooey fudge centre.",
            new BigDecimal("3.25"),
            "Fudge.jpeg",
            "Wheat flour, butter, sugar, cocoa powder, eggs, fudge filling "
                + "(sweetened condensed milk, chocolate, soy lecithin), "
                + "vanilla, baking soda, salt.",
            "Wheat, Milk, Eggs, Soy",
            SHARED_KITCHEN
        ),

        new Product(
            "salted-caramel-chocolate", CHOCOLATE,
            "Salted Caramel Chocolate",
            "Chocolate cookie with caramel pieces and a pinch of sea salt.",
            new BigDecimal("3.50"),
            "Salted Caramel Chocolate.jpeg",
            "Wheat flour, butter, sugar, cocoa powder, eggs, caramel pieces "
                + "(sugar, cream, butter), chocolate chips (soy lecithin), "
                + "sea salt, baking soda.",
            "Wheat, Milk, Eggs, Soy",
            SHARED_KITCHEN
        ),

        // Dietary base
        new Product(
            "vegan-chocolate-chip", DIETARY,
            "Vegan Chocolate Chip",
            "Our chocolate chip cookie made with no eggs or dairy.",
            new BigDecimal("3.25"),
            "Vegan Chocolate Chip.jpeg",
            "Wheat flour, plant-based butter (palm and canola oil), brown sugar, "
                + "sugar, ground flaxseed, dairy-free chocolate chips "
                + "(sugar, cocoa mass, cocoa butter, soy lecithin), vanilla, "
                + "baking soda, salt.",
            "Wheat, Soy",
            "Milk, Eggs, Peanuts, Tree nuts"
        ),

        new Product(
            "vegan-double-chocolate", DIETARY,
            "Vegan Double Chocolate",
            "Rich double chocolate cookie made with no eggs or dairy.",
            new BigDecimal("3.50"),
            "Vegan Double Chocolate.jpeg",
            "Wheat flour, plant-based butter (palm and canola oil), sugar, "
                + "cocoa powder, ground flaxseed, dairy-free chocolate chunks "
                + "(cocoa mass, sugar, soy lecithin), vanilla, baking soda, salt.",
            "Wheat, Soy",
            "Milk, Eggs, Peanuts, Tree nuts"
        ),

        new Product(
            "gluten-free-chocolate-chip", DIETARY,
            "Gluten-Free Chocolate Chip",
            "Our chocolate chip cookie made with a gluten-free flour blend.",
            new BigDecimal("3.50"),
            "Gluten-Free Chocolate Chip.jpeg",
            "Gluten-free flour blend (rice flour, tapioca starch, potato starch, "
                + "xanthan gum), butter, brown sugar, sugar, eggs, chocolate chips "
                + "(sugar, cocoa mass, cocoa butter, soy lecithin), vanilla, "
                + "baking soda, salt.",
            "Milk, Eggs, Soy",
            "Wheat, Peanuts, Tree nuts"
        ),

        new Product(
            "dairy-free-oatmeal", DIETARY,
            "Dairy-Free Oatmeal",
            "Chewy oatmeal cookie made without milk or butter.",
            new BigDecimal("3.25"),
            "Dairy-Free Oatmeal.jpeg",
            "Rolled oats, wheat flour, vegetable oil, brown sugar, eggs, "
                + "cinnamon, baking soda, salt.",
            "Wheat, Eggs",
            "Milk, Peanuts, Tree nuts"
        )
    ));

    /**
     * @return a read-only copy of all products
     */
    public List<Product> getProducts() {
        return List.copyOf(products);
    }

    /**
     * Changes the price of one product. Ingredients and allergens are kept.
     *
     * @param productId the product to update
     * @param price     the new price
     * @return true if the product was found and updated
     */
    public synchronized boolean updatePrice(String productId, BigDecimal price) {
        for (int index = 0; index < products.size(); index++) {
            Product product = products.get(index);
            if (product.getId().equals(productId)) {
                products.set(index, product.withPrice(price));
                return true;
            }
        }
        return false;
    }
}