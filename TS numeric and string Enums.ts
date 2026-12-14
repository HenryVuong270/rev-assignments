console.log("Try clicking the Run button.");

enum Direction{
  Up,
  Down,
  Left,
  Right
}

console.log(Direction.Up);
console.log(Direction.Down);
console.log(Direction.Left);
console.log(Direction.Right);


enum Priority{
    low = 1,
    medium,
    high
}

enum HTTPStatus{
  OK = 200,
  NotFound = 404,
  ServerError = 500
}

console.log(Priority.low);
console.log(Priority.medium);
console.log(Priority.high);


console.log(HTTPStatus.OK);
console.log(HTTPStatus.NotFound);
console.log(HTTPStatus.ServerError);

console.log(Direction[2]);
console.log(Priority[3]);

function isUrgent(priority: Priority): boolean{
   return priority >= Priority.high;
}

console.log(Priority.medium);
console.log(isUrgent(Priority.low));
console.log(isUrgent(Priority.high));


enum OrderStatus {
  Pending = "PENDING",
  Shipped = "SHIPPED",
  Delivered = "DELIVERED"
}

  let orderStat = OrderStatus.Pending;
  orderStat = OrderStatus.Shipped;

console.log(orderStat);



function getMessage(s: OrderStatus): string{
  switch(s){
    case OrderStatus.Pending: return "Your order is being prepared";
    case OrderStatus.Delivered: return "Your order has arrived";
    case OrderStatus.Shipped: return "Your order is on its way";
      
  }
}

console.log(getMessage(OrderStatus.Shipped));

console.log(Object.values(OrderStatus));
console.log(Object.keys(Direction));


console.log(
  Object.keys(Direction).filter(key => isNaN(Number(key)))
);

function toOrderStatus(input: string): OrderStatus | undefined{
  if(input in OrderStatus){
    return OrderStatus[input as keyof typeof OrderStatus];
  }

  return undefined;
}


