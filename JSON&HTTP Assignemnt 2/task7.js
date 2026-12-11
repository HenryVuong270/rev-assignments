
const button = document.getElementById("searchPost");
const result = document.getElementById("result");

// Function to fetch a post by ID
function getPost(id) {

    result.textContent = "Loading...";

    fetch(`https://jsonplaceholder.typicode.com/posts/${id}`)
        .then(res => {

            // Check if the response was successful
            if (!res.ok) {
                throw new Error(`Post not found (${res.status})`);
            }

            return res.json();
        })
        .then(post => {

            result.textContent = "";

            const title = document.createElement("h2");
            title.textContent = post.title;

            const body = document.createElement("p");
            body.textContent = post.body;

            result.appendChild(title);
            result.appendChild(body);
        })
        .catch(error => {
            result.textContent = error.message;
        });
}

// Button event
button.addEventListener("click", () => {
    const id = document.getElementById("postId").value;

    if (!id) {
        result.textContent = "Please enter a post ID.";
        return;
    }

    getPost(id);
});

// Explanation:
// Fetch does not automatically reject when the server returns
// an HTTP error such as 404.
// It only rejects for network errors and similar failures.
// Therefore, we must check res.ok manually.
