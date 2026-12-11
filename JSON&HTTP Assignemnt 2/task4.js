// Available stock
const stock = {
    pen: 10,
    book: 3,
    bag: 0
};

// Function that checks stock using a Promise
function checkStock(item, qty) {
    return new Promise((resolve, reject) => {

        // Simulate a delay of 1 second
        setTimeout(() => {

            if (stock[item] >= qty) {
                resolve(`${qty} ${item}(s) available`);
            } else {
                reject(new Error(`Out of stock: ${item}`));
            }

        }, 1000);
    });
}

console.log("Checking stock...");

// Check pen stock
checkStock("pen", 5)
    .then(message => console.log(message))
    .catch(error => console.log(error.message))
    .finally(() => console.log("Stock check complete"));

// Check book stock
checkStock("book", 5)
    .then(message => console.log(message))
    .catch(error => console.log(error.message))
    .finally(() => console.log("Stock check complete"));

// Check bag stock
checkStock("bag", 1)
    .then(message => console.log(message))
    .catch(error => console.log(error.message))
    .finally(() => console.log("Stock check complete"));

// Explanation:
// "Checking stock..." appears immediately.
// All three Promises run at the same time.
// After approximately 1 second, their results appear.
// finally() executes after each Promise settles,
// whether it resolves or rejects.
