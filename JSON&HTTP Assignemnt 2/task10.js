
const button = document.getElementById("showDashboard");
const result = document.getElementById("result");

// Dashboard function using Promise.all
async function showDashboard(id) {

    result.textContent = "Loading dashboard...";

    try {

        // Start all three requests at the same time
        console.time("Parallel Requests");

        const [userRes, postsRes, todosRes] = await Promise.all([

            fetch(`https://jsonplaceholder.typicode.com/users/${id}`),

            fetch(`https://jsonplaceholder.typicode.com/posts?userId=${id}`),

            fetch(`https://jsonplaceholder.typicode.com/todos?userId=${id}`)

        ]);

        console.timeEnd("Parallel Requests");

        // Check all responses
        if (!userRes.ok || !postsRes.ok || !todosRes.ok) {
            throw new Error("Failed to load dashboard data");
        }

        // Convert responses into JSON
        const [user, posts, todos] = await Promise.all([
            userRes.json(),
            postsRes.json(),
            todosRes.json()
        ]);

        // Calculate completed todos using filter()
        const completedTodos = todos.filter(todo => todo.completed);

        // Display dashboard
        result.textContent = "";

        // User information
        const userHeading = document.createElement("h2");
        userHeading.textContent = "User: " + user.name;

        const company = document.createElement("p");
        company.textContent = "Company: " + user.company.name;

        result.appendChild(userHeading);
        result.appendChild(company);

        // Post information
        const postHeading = document.createElement("h3");
        postHeading.textContent = "Posts: " + posts.length;

        result.appendChild(postHeading);

        const postList = document.createElement("ul");

        posts.slice(0, 3).forEach(post => {
            const li = document.createElement("li");
            li.textContent = post.title;
            postList.appendChild(li);
        });

        result.appendChild(postList);

        // Todo information
        const todoInfo = document.createElement("p");

        todoInfo.textContent =
            `${completedTodos.length} of ${todos.length} completed`;

        result.appendChild(todoInfo);

        // Compare parallel requests with sequential requests
        console.time("Sequential Requests");

        const userSequential = await fetch(
            `https://jsonplaceholder.typicode.com/users/${id}`
        );

        if (!userSequential.ok) {
            throw new Error("Failed to load user");
        }

        await userSequential.json();

        const postsSequential = await fetch(
            `https://jsonplaceholder.typicode.com/posts?userId=${id}`
        );

        if (!postsSequential.ok) {
            throw new Error("Failed to load posts");
        }

        await postsSequential.json();

        const todosSequential = await fetch(
            `https://jsonplaceholder.typicode.com/todos?userId=${id}`
        );

        if (!todosSequential.ok) {
            throw new Error("Failed to load todos");
        }

        await todosSequential.json();

        console.timeEnd("Sequential Requests");

        // Explanation:
        // Promise.all sends all three requests simultaneously.
        // Sequential await waits for each request before starting
        // the next one.
        // Therefore, Promise.all is generally faster because
        // the requests run in parallel.
        // Actual times depend on network speed and server response.

    } catch (error) {

        result.textContent = "Error: " + error.message;

    }
}

// Button click event
button.addEventListener("click", () => {

    const id = Number(document.getElementById("userId").value);

    if (!Number.isInteger(id) || id < 1 || id > 10) {
        result.textContent = "Please enter a user ID between 1 and 10.";
        return;
    }

    showDashboard(id);
});
