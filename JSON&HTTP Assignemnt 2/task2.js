
// Function to check whether a string is valid JSON
function isValidJSON(text) {
    try {
        JSON.parse(text);
        return true;
    } catch (error) {
        console.log("JSON Error:", error.message);
        return false;
    }
}

// Test JSON strings
const testStrings = [
    '{"name": "Asha", "age": 25}',
    "{'name': 'Asha'}",
    '{"name": "Asha", "age": 25,}',
    '[1, 2, 3]',
    '{name: "Asha"}'
];

// Check each string
testStrings.forEach((text, index) => {
    console.log(text, "=>", isValidJSON(text));
});

// Invalid JSON explanations:
// String 2: JSON requires double quotes around property names and string values.
// String 3: JSON does not allow trailing commas.
// String 5: JSON property names must be enclosed in double quotes.
