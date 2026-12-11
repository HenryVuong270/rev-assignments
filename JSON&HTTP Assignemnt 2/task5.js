
// Login function
function login(username) {
    return new Promise((resolve, reject) => {
        setTimeout(() => {
            if (username) {
                resolve({
                    id: 1,
                    name: username
                });
            } else {
                reject(new Error("Username cannot be empty"));
            }
        }, 500);
    });
}

// Get cart function
function getCart(user) {
    return new Promise((resolve) => {
        setTimeout(() => {
            console.log("Getting cart for:", user.name);

            resolve([
                { name: "Laptop", price: 50000 },
                { name: "Mouse", price: 500 }
            ]);
        }, 500);
    });
}

// Place order function
function placeOrder(cart) {
    return new Promise((resolve) => {
        setTimeout(() => {
            const total = cart.reduce((sum, item) => {
                return sum + item.price;
            }, 0);

            const receipt = `Order placed successfully!
Items: ${cart.length}
Total: ₹${total}`;

            resolve(receipt);
        }, 500);
    });
}

// Run checkout with valid username
console.log("Checkout with valid username:");

login("Ravi")
    .then(user => {
        console.log("Login successful:", user);
        return getCart(user);
    })
    .then(cart => {
        console.log("Cart:", cart);
        return placeOrder(cart);
    })
    .then(receipt => {
        console.log(receipt);
    })
    .catch(error => {
        console.log("Error:", error.message);
    });

// Run checkout with empty username
console.log("Checkout with empty username:");

login("")
    .then(user => {
        return getCart(user);
    })
    .then(cart => {
        return placeOrder(cart);
    })
    .then(receipt => {
        console.log(receipt);
    })
    .catch(error => {
        console.log("Error:", error.message);
    });

// Explanation:
// With a valid username, all three steps execute.
// With an empty username, login rejects the Promise.
// The remaining then() steps are skipped.
// The catch() handles the error.
