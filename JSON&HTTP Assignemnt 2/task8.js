
// Data for the new post
const newPost = {
    title: "Learning JavaScript",
    body: "I am learning JSON, Promises and Fetch API.",
    userId: 1
};

// Send POST request
fetch("https://jsonplaceholder.typicode.com/posts", {

    method: "POST",

    headers: {
        "Content-Type": "application/json"
    },

    body: JSON.stringify(newPost)

})
.then(res => {

    console.log("Response Status:", res.status);

    if (!res.ok) {
        throw new Error("Failed to create post");
    }

    // Status 201 means the resource was successfully created.
    return res.json();
})
.then(data => {

    console.log("Server Response:");
    console.log(data);

    console.log("New Post ID:", data.id);

})
.catch(error => {
    console.log("Error:", error.message);
});

// Explanation:
// HTTP status 201 means Created.
// It indicates that the server successfully processed
// the request and created a new resource.
// JSONPlaceholder simulates creating the post;
// it does not permanently save it.
