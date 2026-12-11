
const button = document.getElementById("searchPost");
const result = document.getElementById("result");
const loading = document.getElementById("loading");

// Async function to fetch one post
async function getPostAsync(id) {

    loading.textContent = "Loading...";
    result.textContent = "";

    try {

        const res = await fetch(
            `https://jsonplaceholder.typicode.com/posts/${id}`
        );

        if (!res.ok) {
            throw new Error(`Post not found (${res.status})`);
        }

        const post = await res.json();

        const title = document.createElement("h2");
        title.textContent = post.title;

        const body = document.createElement("p");
        body.textContent = post.body;

        result.appendChild(title);
        result.appendChild(body);

    } catch (error) {

        result.textContent = error.message;

    } finally {

        // Hide loading message after success or failure
        loading.textContent = "";

    }
}

// Button event
button.addEventListener("click", () => {

    const id = document.getElementById("postId").value;

    if (!id) {
        result.textContent = "Please enter a post ID.";
        return;
    }

    getPostAsync(id);
});

// Load posts 1, 2 and 3 one after another
async function loadMultiplePosts() {

    const multipleResults =
        document.getElementById("multipleResults");

    multipleResults.textContent = "Loading posts...";

    try {

        multipleResults.textContent = "";

        // for...of with await executes requests sequentially
        for (const id of [1, 2, 3]) {

            const res = await fetch(
                `https://jsonplaceholder.typicode.com/posts/${id}`
            );

            if (!res.ok) {
                throw new Error(`Failed to load post ${id}: ${res.status}`);
            }

            const post = await res.json();

            console.log("Post " + id + ":", post.title);

            const paragraph = document.createElement("p");
            paragraph.textContent = `Post ${id}: ${post.title}`;

            multipleResults.appendChild(paragraph);
        }

    } catch (error) {

        multipleResults.textContent = "Error: " + error.message;

    }
}

// Button event for multiple posts
document.getElementById("loadMultiple")
    .addEventListener("click", loadMultiplePosts);
