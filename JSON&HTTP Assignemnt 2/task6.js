
// Get HTML elements
const button = document.getElementById("loadUsers");
const result = document.getElementById("result");

// Function to load users
function loadUsers() {

    result.textContent = "Loading...";

    fetch("https://jsonplaceholder.typicode.com/users")
        .then(response => {
            if (!response.ok) {
                throw new Error("Failed to load users");
            }

            return response.json();
        })
        .then(users => {

            result.textContent = "";

            // Create a card for every user
            users.forEach(user => {

                const card = document.createElement("div");

                const name = document.createElement("h3");
                name.textContent = user.name;

                const email = document.createElement("p");
                email.textContent = "Email: " + user.email;

                const city = document.createElement("p");
                city.textContent = "City: " + user.address.city;

                card.appendChild(name);
                card.appendChild(email);
                card.appendChild(city);

                result.appendChild(card);
            });
        })
        .catch(error => {
            result.textContent = "Error: " + error.message;
        });
}

// Button click event
button.addEventListener("click", loadUsers);
