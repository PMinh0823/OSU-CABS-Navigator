const button = document.getElementById('findRoute');

// Run the function when the button is clicked
button.addEventListener('click', function() {

    // Get the values from the input fields
    const origin = document.getElementById('Origin').value;
    const destination = document.getElementById('Destination').value;

    // Check if both origin and destination are provided
    if (origin === '' || destination === '') {
        alert('Please enter both origin and destination.');
    } else {
        alert(`Applying App.java to find route from ${origin} to ${destination}.`);
    }
});