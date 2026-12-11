
// JSON data received from a backend
const orderJSON = `{
    "orderId": 1042,
    "customer": {
        "name": "Ravi",
        "city": "Pune"
    },
    "items": [
        {"item": "Pen", "price": 20, "qty": 5},
        {"item": "Book", "price": 350, "qty": 2},
        {"item": "Bag", "price": 900, "qty": 1}
    ]
}`;

// Convert JSON string into JavaScript object
const order = JSON.parse(orderJSON);

// Print customer details
console.log("Customer Name:", order.customer.name);
console.log("Customer City:", order.customer.city);

// Display each item using map()
const itemDetails = order.items.map(item => {
    return `${item.item} × ${item.qty} = ₹${item.price * item.qty}`;
});

console.log("Order Items:");
itemDetails.forEach(item => console.log(item));

// Calculate total using reduce()
const total = order.items.reduce((sum, item) => {
    return sum + (item.price * item.qty);
}, 0);

console.log("Order Total: ₹" + total);

// Add status property
order.status = "PLACED";

// Display updated order as formatted JSON
console.log("Updated Order:");
console.log(JSON.stringify(order, null, 2));
