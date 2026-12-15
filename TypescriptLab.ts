export {};

// Declare a tuple
let student : [number, string, number] = [101, "Amit", 85];


// Display student details
console.log(`Student ID: ${student[0]}`);
console.log(`Student Name: ${student[1]}`);
console.log(`Marks: ${student[2]}`);


// Use destructuring
const [id, name, marks] = student;

// Display name in uppercase
console.log(`student name in uppercase: ${name.toUpperCase()}`);

interface Product{
    id: number;
    name: string;
    price: number;
    category: string;
}

type ProductKeys = keyof Product;

const laptop: Product = {
    id: 1,
    name: "Laptop",
    price: 55000,
    category: "Electronics",
};

function displayProductProperty<K extends ProductKeys>(product: Product, key: K): Product[K] {
    console.log(`Product Property: ${key}`);
    console.log(`Value: ${product[key]}`);
    return product[key];
}

displayProductProperty(laptop, "name");
console.log();
displayProductProperty(laptop, "price");


interface Book {
    id: number;
    title: string;
    author: string;
    price: number;
}

// Create Partial utility type
type UpdateBook = Partial<Book>;

// Create original book object
const book: Book = {
    id: 1,
    title: "Clean Code",
    author: "Robert C. Martin",
    price: 500,
};

// Create update object
const priceUpdate: UpdateBook = { price: 600 };

// Display updated details
const updatedBook: Book = { ...book, ...priceUpdate };

console.log(`Original Book Price: ${book.price}`);
console.log(`Updated Book Price: ${updatedBook.price}`);



interface Customer {
    id: number;
    name: string;
    email: string;
    password: string;
}

// Use Pick
type CustomerContact = Pick<Customer, "name" | "email">;

// Use Omit
type PublicCustomer = Omit<Customer, "password">;

// Create objects
const contact: CustomerContact = {
    name: "Priya",
    email: "priya@gmail.com",
};

const publicInfo: PublicCustomer = {
    id: 101,
    name: "Priya",
    email: "priya@gmail.com",
};

// Display details
console.log("Customer Contact Information:");
console.log(`Name: ${contact.name}`);
console.log(`Email: ${contact.email}`);
console.log();
console.log("Customer Public Information:");
console.log(`ID: ${publicInfo.id}`);
console.log(`Name: ${publicInfo.name}`);
console.log(`Email: ${publicInfo.email}`);


interface Vehicle {
    id?: number;
    brand?: string;
    model?: string;
}

// Use Required
type RegisteredVehicle = Required<Vehicle>;

// Use Readonly
type LockedVehicle = Readonly<RegisteredVehicle>;

// Create vehicle object
const vehicle: LockedVehicle = {
    id: 101,
    brand: "Toyota",
    model: "Innova",
};

// Display vehicle details
console.log(`Vehicle ID: ${vehicle.id}`);
console.log(`Vehicle Brand: ${vehicle.brand}`);
console.log(`Vehicle Model: ${vehicle.model}`);


function log(originalMethod: any, context: ClassMethodDecoratorContext) {
    const methodName = String(context.name);

    return function (this: any, ...args: any[]) {
        console.log(`Calling ${methodName} with arguments: ${args.join(", ")}`);
        const result = originalMethod.call(this, ...args);
        console.log(`Result: ${result}`);
        return result;
    };
}

// Create the Calculator class
class Calculator {
    @log
    add(a: number, b: number): number {
        return a + b;
    }

    @log
    multiply(a: number, b: number): number {
        return a * b;
    }
}

// Call the methods
const calc = new Calculator();
calc.add(10, 20);
console.log();
calc.multiply(4, 5);

