//greet is a callback function
function greet(){
    console.log("Hello Javascript");
}

//takes callback function as parameter (higher order function)
function process(callback){
    console.log("Process started");
    callback();
}

process(greet);



function addition(a,b){
    return a+b;
}

function subtraction(a,b){
    return a-b;
}

function multiplication(a,b){
    return a*b;
}

function division(a,b){
    return a /b;

}

//higher order function
function calculate(a,b, operation){
    return operation(a,b);
}

// Calling calculate() with different callback functions
console.log("Addition:", calculate(20, 10, addition));
console.log("Subtraction:", calculate(20, 10, subtraction));
console.log("Multiplication:", calculate(20, 10, multiplication));
console.log("Division:", calculate(20, 10, division));
