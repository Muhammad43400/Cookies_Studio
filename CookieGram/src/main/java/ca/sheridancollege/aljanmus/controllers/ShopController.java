package ca.sheridancollege.aljanmus.controllers;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;

/*
 * Products, cart and checkout (for customers and guests).
 */
@Controller
public class ShopController {

    private static final String EMAIL_PATTERN =
            "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$";

    // The visitor's cart (one per session)
    private final Cart cart;

    /*
     * Stores all placed orders (customers and guests).
     * This list resets when the application restarts.
     */
    private final List<Map<String, Object>> orders =
            new CopyOnWriteArrayList<>();

    private final ProductCatalog productCatalog;

    // Checks which delivery dates the bakery can deliver on
    private final DeliveryDateService deliveryDateService;

    public ShopController(
            Cart cart,
            ProductCatalog productCatalog,
            DeliveryDateService deliveryDateService) {

        this.cart = cart;
        this.productCatalog = productCatalog;
        this.deliveryDateService = deliveryDateService;
    }

    // Product list page (open to everyone)
    @GetMapping("/products")
    public String products(Model model) {

        Map<String, List<Product>> productsByCategory = productCatalog.getProducts().stream()
                .collect(Collectors.groupingBy(
                    Product::getCategory,
                    LinkedHashMap::new,
                    Collectors.toList()
                ));

        model.addAttribute("productsByCategory", productsByCategory);
        model.addAttribute("cartCount", cart.getCount());

        return "products";
    }

    // Add a product to the cart
    @PostMapping("/cart/add")
    public String addToCart(
            @RequestParam String productId,
            @RequestParam(defaultValue = "1") int quantity,
            RedirectAttributes redirectAttributes) {

        Product product = findProduct(productId);

        if (product == null || quantity < 1 || quantity > 20) {

            redirectAttributes.addFlashAttribute(
                "error",
                "Please choose a valid cookie and a quantity between 1 and 20."
            );

            return "redirect:/products";
        }

        cart.add(productId, quantity);

        redirectAttributes.addFlashAttribute(
            "success",
            quantity + " × " + product.getName() + " added to your cart."
        );

        return "redirect:/products";
    }

    // Cart page (open to everyone)
    @GetMapping("/cart")
    public String viewCart(Model model, HttpServletRequest request) {

        addCartDetails(model);

        model.addAttribute(
                "isCustomer", request.isUserInRole("CUSTOMER"));

        return "cart";
    }

    // Remove a product from the cart
    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam String productId) {

        cart.remove(productId);

        return "redirect:/cart";
    }

    // Update the quantity of an existing item
    @PostMapping("/cart/update")
    public String updateCartQuantity(
            @RequestParam String productId,
            @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {

        if (findProduct(productId) == null
                || !cart.getItems().containsKey(productId)) {

            redirectAttributes.addFlashAttribute(
                    "error", "That cookie is not in your cart.");

            return "redirect:/cart";
        }

        if (quantity < 1 || quantity > 50) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Please enter a valid quantity between 1 and 50."
            );

            return "redirect:/cart";
        }

        cart.updateQuantity(productId, quantity);

        redirectAttributes.addFlashAttribute(
                "success", "Cart quantity updated successfully.");

        return "redirect:/cart";
    }

    /**
     * Shows the checkout page for a logged-in customer, including the
     * list of dates the bakery can deliver on.
     *
     * @param model              used to send the cart, total and available dates to the page
     * @param principal          the logged-in customer
     * @param redirectAttributes used to show an error if the cart is empty
     * @return the payment template, or a redirect to the cart if it is empty
     */
    @GetMapping("/customer/payment")
    public String customerCheckout(
            Model model,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        if (cart.isEmpty()) {
            return emptyCartRedirect(redirectAttributes);
        }

        addCartDetails(model);

        model.addAttribute("availableDates", deliveryDateService.getAvailableDates());

        String username = principal.getName();

        model.addAttribute(
                "email", username.contains("@") ? username : "");

        return "payment";
    }

    /**
     * Places an order for a logged-in customer.
     * <p>
     * If the customer chooses delivery, the order is sent to the
     * third-party delivery page; otherwise the normal order
     * confirmation page is shown.
     *
     * @param name                the customer's full name
     * @param email               the customer's email address
     * @param address             the delivery address
     * @param specialInstructions optional notes for the bakery
     * @param fulfillment         {@code "delivery"} or {@code "pickup"}
     *                            (defaults to pickup if not sent)
     * @param deliveryDate        the date chosen by the customer (yyyy-MM-dd)
     * @param redirectAttributes  used to pass order details to the next page
     * @return a redirect to the delivery page, the confirmation page,
     *         or back to the form if there is an error
     */
    @PostMapping("/customer/payment")
    public String placeCustomerOrder(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String address,
            @RequestParam(defaultValue = "") String specialInstructions,
            @RequestParam(defaultValue = "pickup") String fulfillment,
            @RequestParam(defaultValue = "") String deliveryDate,
            RedirectAttributes redirectAttributes) {

        return placeOrder(
            name, email, address, specialInstructions, fulfillment, deliveryDate,
            "Customer",
            "/customer/payment", "/customer/confirmation", "/customer/delivery",
            redirectAttributes
        );
    }

    // Order confirmation for customers
    @GetMapping("/customer/confirmation")
    public String customerConfirmation() {
        return "order-confirmation";
    }

    /**
     * Shows the delivery status page after a logged-in customer
     * places a delivery order.
     * <p>
     * This is a placeholder page until CookieGram is connected to a
     * real delivery service (such as DoorDash Drive or Uber Direct).
     *
     * @return the name of the delivery status template
     */
    @GetMapping("/customer/delivery")
    public String customerDelivery() {
        return "delivery-status";
    }

    /**
     * Shows the guest checkout page, so visitors can buy cookies
     * without creating an account. Includes the list of dates the
     * bakery can deliver on.
     *
     * @param model              used to send the cart, total and available dates to the page
     * @param redirectAttributes used to show an error if the cart is empty
     * @return the guest checkout template, or a redirect to the cart
     *         if the cart is empty
     */
    @GetMapping("/guest/checkout")
    public String guestCheckout(
            Model model,
            RedirectAttributes redirectAttributes) {

        if (cart.isEmpty()) {
            return emptyCartRedirect(redirectAttributes);
        }

        addCartDetails(model);

        model.addAttribute("availableDates", deliveryDateService.getAvailableDates());

        return "guest-checkout";
    }

    /**
     * Places an order for a guest (a visitor without an account).
     * <p>
     * If the guest chooses delivery, the order is sent to the
     * third-party delivery page; otherwise the normal order
     * confirmation page is shown.
     *
     * @param name                the guest's full name
     * @param email               the guest's email address
     * @param address             the delivery address
     * @param specialInstructions optional notes for the bakery
     * @param fulfillment         {@code "delivery"} or {@code "pickup"}
     *                            (defaults to pickup if not sent)
     * @param deliveryDate        the date chosen by the guest (yyyy-MM-dd)
     * @param redirectAttributes  used to pass order details to the next page
     * @return a redirect to the delivery page, the confirmation page,
     *         or back to the form if there is an error
     */
    @PostMapping("/guest/checkout")
    public String placeGuestOrder(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String address,
            @RequestParam(defaultValue = "") String specialInstructions,
            @RequestParam(defaultValue = "pickup") String fulfillment,
            @RequestParam(defaultValue = "") String deliveryDate,
            RedirectAttributes redirectAttributes) {

        return placeOrder(
            name, email, address, specialInstructions, fulfillment, deliveryDate,
            "Guest",
            "/guest/checkout", "/guest/confirmation", "/guest/delivery",
            redirectAttributes
        );
    }

    /**
     * Shows the order confirmation page after a guest places a
     * pickup order.
     *
     * @return the name of the order confirmation template
     */
    @GetMapping("/guest/confirmation")
    public String guestConfirmation() {
        return "order-confirmation";
    }

    /**
     * Shows the delivery status page after a guest places a
     * delivery order.
     * <p>
     * This is a placeholder page until CookieGram is connected to a
     * real delivery service (such as DoorDash Drive or Uber Direct).
     *
     * @return the name of the delivery status template
     */
    @GetMapping("/guest/delivery")
    public String guestDelivery() {
        return "delivery-status";
    }

    // View all customer and guest orders (Baker dashboard)
    @GetMapping("/employee/orders")
    public String viewEmployeeOrders(Model model) {

        model.addAttribute("orders", orders);

        return "employee-orders";
    }

    // Update an order's status
    @PostMapping("/employee/orders/status")
    public String updateOrderStatus(
            @RequestParam int orderIndex,
            @RequestParam String status,
            RedirectAttributes redirectAttributes) {

        List<String> validStatuses =
                List.of("Pending", "Preparing", "Ready", "Completed");

        if (orderIndex < 0 || orderIndex >= orders.size()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Order could not be found.");

            return "redirect:/employee/orders";
        }

        if (!validStatuses.contains(status)) {

            redirectAttributes.addFlashAttribute(
                    "error", "Please select a valid order status.");

            return "redirect:/employee/orders";
        }

        orders.get(orderIndex).put("status", status);

        redirectAttributes.addFlashAttribute(
                "success", "Order status updated successfully.");

        return "redirect:/employee/orders";
    }

    /**
     * Shared order logic for customers and guests.
     * <p>
     * Checks the form and the chosen delivery date, saves the order,
     * and empties the cart. Delivery orders get a tracking number and
     * are sent to the delivery page; pickup orders go to the
     * confirmation page.
     *
     * @param name                the customer's full name
     * @param email               the customer's email address
     * @param address             the delivery address
     * @param specialInstructions optional notes for the bakery
     * @param fulfillment         {@code "delivery"} or {@code "pickup"}
     * @param deliveryDate        the date chosen by the customer (yyyy-MM-dd)
     * @param orderType           {@code "Customer"} or {@code "Guest"}
     * @param formUrl             where to go back to if the form has errors
     * @param confirmationUrl     where to go after a pickup order
     * @param deliveryUrl         where to go after a delivery order
     * @param redirectAttributes  used to pass messages and order details
     *                            to the next page
     * @return a redirect to the delivery page, the confirmation page,
     *         the form (if there is an error), or the cart (if it is empty)
     */
    private String placeOrder(
            String name,
            String email,
            String address,
            String specialInstructions,
            String fulfillment,
            String deliveryDate,
            String orderType,
            String formUrl,
            String confirmationUrl,
            String deliveryUrl,
            RedirectAttributes redirectAttributes) {

        // The cart may be empty if the form was submitted twice
        if (cart.isEmpty()) {
            return emptyCartRedirect(redirectAttributes);
        }

        name = name.trim();
        email = email.trim().toLowerCase(Locale.ROOT);
        address = address.trim();
        specialInstructions = specialInstructions.trim();

        // Only "delivery" counts as delivery; anything else is pickup
        boolean isDelivery = "delivery".equals(fulfillment);

        // Check required fields and email format
        if (name.isBlank()
                || email.isBlank()
                || address.isBlank()
                || !email.matches(EMAIL_PATTERN)) {

            redirectAttributes.addFlashAttribute(
                "error",
                "Please enter your name, a valid email and your address."
            );

            return "redirect:" + formUrl;
        }

        // Check field lengths
        if (name.length() > 100
                || email.length() > 150
                || address.length() > 300
                || specialInstructions.length() > 500) {

            redirectAttributes.addFlashAttribute(
                "error",
                "One of the fields is too long. Please check your information."
            );

            return "redirect:" + formUrl;
        }

        // Check the delivery date against the bakery's rules
        LocalDate chosenDate;

        try {
            chosenDate = LocalDate.parse(deliveryDate);
        } catch (DateTimeParseException e) {
            chosenDate = null;
        }

        String dateError = deliveryDateService.checkDate(chosenDate);

        if (dateError != null) {

            redirectAttributes.addFlashAttribute("error", dateError);

            return "redirect:" + formUrl;
        }

        // Example: "Friday, December 4"
        String dateLabel = deliveryDateService.format(chosenDate);

        List<CartItem> items = getCartItems();

        BigDecimal total = getTotal(items);

        // Example: "2 × Chocolate Chip, 1 × Sugar Cookie"
        String itemSummary = items.stream()
                .map(item -> item.getQuantity() + " × "
                        + item.getProduct().getName())
                .collect(Collectors.joining(", "));

        // Save the order with an initial status and special instructions
        Map<String, Object> order = new LinkedHashMap<>();

        order.put("type", orderType);
        order.put("name", name);
        order.put("email", email);
        order.put("address", address);
        order.put("items", itemSummary);
        order.put("total", total);
        order.put("status", "Pending");
        order.put("specialInstructions", specialInstructions);
        order.put("fulfillment", isDelivery ? "Delivery" : "Pickup");
        order.put("deliveryDate", dateLabel);

        // Delivery orders get a tracking number (placeholder for now)
        String trackingNumber = null;

        if (isDelivery) {

            trackingNumber = "DD-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);

            order.put("trackingNumber", trackingNumber);
        }

        orders.add(order);

        cart.clear();

        redirectAttributes.addFlashAttribute("name", name);
        redirectAttributes.addFlashAttribute("orderItems", itemSummary);
        redirectAttributes.addFlashAttribute("orderTotal", total);
        redirectAttributes.addFlashAttribute("deliveryDate", dateLabel);

        // Delivery orders go to the delivery page
        if (isDelivery) {

            redirectAttributes.addFlashAttribute("address", address);
            redirectAttributes.addFlashAttribute("trackingNumber", trackingNumber);

            return "redirect:" + deliveryUrl;
        }

        return "redirect:" + confirmationUrl;
    }

    private String emptyCartRedirect(
            RedirectAttributes redirectAttributes) {

        redirectAttributes.addFlashAttribute(
            "error",
            "Your cart is empty. Please add some cookies first."
        );

        return "redirect:/cart";
    }

    // Adds the cart lines, total and count to the page
    private void addCartDetails(Model model) {

        List<CartItem> items = getCartItems();

        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", getTotal(items));
        model.addAttribute("cartCount", cart.getCount());
    }

    // Turns the cart into cart lines with products
    private List<CartItem> getCartItems() {

        List<CartItem> items = new ArrayList<>();

        cart.getItems().forEach((productId, quantity) -> {

            Product product = findProduct(productId);

            if (product != null) {
                items.add(new CartItem(product, quantity));
            }
        });

        return items;
    }

    private BigDecimal getTotal(List<CartItem> items) {

        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Product findProduct(String productId) {

        return productCatalog.getProducts().stream()
                .filter(product -> product.getId().equals(productId))
                .findFirst()
                .orElse(null);
    }


    // View the details of one customer order
    @GetMapping("/employee/orders/details")
    public String viewOrderDetails(
            @RequestParam int orderIndex,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (orderIndex < 0 || orderIndex >= orders.size()) {

            redirectAttributes.addFlashAttribute(
                    "error", "Order could not be found.");

            return "redirect:/employee/orders";
        }

        model.addAttribute("order", orders.get(orderIndex));

        return "order-details";
    }

}