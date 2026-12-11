t
const product = {
    id: 101,
    name: "Laptop",
    price: 55000,
    inStock: true,
    tags: ["electronics", "computer"],
    createdOn: new Date(),
    discount: undefined,

    getLabel: function() {
        return this.name + " - ₹" + this.price;
    }
};

const jsonString = JSON.stringify(product);

console.log("JSON String:");
console.log(jsonString);

const parsedProduct = JSON.parse(jsonString);

console.log("Parsed Object:");
console.log(parsedProduct);
