package ca.sheridancollege.aljanmus.controllers;

import java.math.BigDecimal;

/**
 * A cookie sold by CookieGram, including its ingredient
 * and allergen information.
 */
public class Product {

    private final String id;
    private final String category;
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final String image;
    private final String ingredients;
    private final String allergens;
    private final String mayContain;

    /**
     * Creates a product.
     *
     * @param id          unique product ID
     * @param category    cookie base (Classic, Chocolate, Dietary)
     * @param name        product name
     * @param description short description
     * @param price       price per cookie
     * @param image       image file name, or null
     * @param ingredients full ingredient list (required)
     * @param allergens   allergens it contains, e.g. "Milk, Eggs" ("" if none)
     * @param mayContain  possible cross-contamination, e.g. "Peanuts" ("" if none)
     * @throws IllegalArgumentException if ingredients are missing
     */
    public Product(
            String id,
            String category,
            String name,
            String description,
            BigDecimal price,
            String image,
            String ingredients,
            String allergens,
            String mayContain) {

        // Every product must have ingredients
        if (ingredients == null || ingredients.isBlank()) {
            throw new IllegalArgumentException(
                "Product '" + id + "' must have an ingredient list.");
        }

        this.id = id;
        this.category = category;
        this.name = name;
        this.description = description;
        this.price = price;
        this.image = image;
        this.ingredients = ingredients;
        this.allergens = allergens == null ? "" : allergens;
        this.mayContain = mayContain == null ? "" : mayContain;
    }

    /**
     * Returns a copy of this product with a new price.
     * All other information (including allergens) stays the same.
     *
     * @param newPrice the new price
     * @return a new Product with the updated price
     */
    public Product withPrice(BigDecimal newPrice) {
        return new Product(id, category, name, description, newPrice,
                image, ingredients, allergens, mayContain);
    }

    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getImage() {
        return image;
    }

    public String getIngredients() {
        return ingredients;
    }

    public String getAllergens() {
        return allergens;
    }

    public String getMayContain() {
        return mayContain;
    }
}