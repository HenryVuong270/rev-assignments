class Book{
  title: string;
  author: string;

  constructor(title: string, author: string){
    this.title = title;
    this.author = author;
  }

  getInfo(): string{
    return `${this.title} ${this.author}`;
  }
}

let book = new Book("harryPotter", "hemmingway");
console.log(book.getInfo());

class LibraryMember {
    readonly memberId: string;
    private borrowedCount = 0;

    constructor(memberId: string) {
        this.memberId = memberId;
    }

    borrow(): void {
        if (this.borrowedCount < 3) {
            this.borrowedCount++;
        } else {
            console.log("Limit reached: you can borrow only 3 books");
        }
    }

    getBorrowedCount(): number {
        return this.borrowedCount;
    }
}

const member = new LibraryMember("M001");
member.borrow();
member.borrow();
member.borrow();
member.borrow();
console.log("Borrowed books:", member.getBorrowedCount());





class Laptop{
  constructor(
        public brand: string,
        private price: number
    ) {}

  priceAfterDiscount(percent: number): number{
      return this.price - (this.price * percent / 100);
  }
  
}

const laptop = new Laptop("Dell", 50000);
console.log("3.", laptop.brand, "after 10% discount:", laptop.priceAfterDiscount(10));


class Result {
  constructor(private _score = 0){}
  
     set score(value: number) {
        if (value < 0 || value > 100) {
            console.log("4. Invalid score:", value);
        } else {
            this._score = value;
        }
    }


get grade(): string{
  if(this._score >= 90){
    return "A";
  }else if (this._score >= 75){
    return "B";
  }else if (this._score >= 50){
    return "C";
  }
  else{
    return "F";
  }
}

}

const result = new Result();
result.score = 120;
result.score = 82;
console.log("4. Grade:", result.grade);



class IdGenerator{
  static nextId = 1;

  static generate(): string {
      IdGenerator.nextId++;
    return "EMP-<number>";
  }
}

console.log(IdGenerator.generate());
console.log(IdGenerator.generate());
console.log(IdGenerator.generate());


class Employee {
    constructor(public name: string,public salary: number) {}

    describe(): string {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
   constructor(name: string, salary: number, public teamSize: number) {
        super(name, salary);
    }
  override describe(): string {
        return `${super.describe()} and manages ${this.teamSize} people`;
    }
}


const employee = new Employee("Ravi", 40000);
const manager = new Manager("Meera", 90000, 5);


console.log("6.", employee.describe());
console.log("6.", manager.describe());


abstract class Vehicle {
  constructor(public name: string){}

  abstract wheels(): number;
   info(): string {
        return `${this.name} has ${this.wheels()} wheels`;
   }
}


class Car extends Vehicle {
    wheels(): number {
        return 4;
    }
}

class Bike extends Vehicle {
    wheels(): number {
        return 2;
    }
}


const car = new Car("Swift");
const bike = new Bike("Pulsar");

const vehicles: Vehicle[] = [car, bike];

for (const vehicle of vehicles) {
    console.log("7.", vehicle.info());
}


interface Payable {
  pay(amount: number): string;
}

class UpiPayment implements Payable{
  constructor(public upiId: string){
    
  }
  pay(amount: number): string{
    return `Paid ₹${amount} using UPI (${this.upiId})`;
  }
}

class CardPayment implements Payable{
  constructor(public lastFourDigits: string) {}

    pay(amount: number): string {
        return `Paid ₹${amount} using card ending ${this.lastFourDigits}`;
    }
}

const upi = new UpiPayment("asha@okbank");
const card = new CardPayment("4321");
const payments: Payable[] = [upi, card];
for (const payment of payments) {
    console.log("8.", payment.pay(500));
}
