const WebSocket = require('ws');
const readline = require('readline');

// WebSocket-Client erstellen
const ws = new WebSocket('ws://localhost:8080');

// Terminal-Eingabe vorbereiten
const rl = readline.createInterface({
    input: process.stdin,
    output: process.stdout
});

ws.on('open', () => {
    console.log('Connected to the Java WebSocket server!');
    askForInput(); // Starte Benutzereingabe
});

ws.on('message', (data) => {
    console.log(`Message from server: ${data}`);
});

ws.on('close', () => {
    console.log('Disconnected from the server.');
    rl.close();
});

ws.on('error', (err) => {
    console.error('WebSocket error:', err);
});

// Benutzer-Eingabe verarbeiten
function askForInput() {
    rl.question('Enter a message (or type "exit" to quit): ', (message) => {
        if (message.toLowerCase() === 'exit') {
            ws.close();
        } else {
            ws.send(message); // Nachricht an den Server senden
            askForInput(); // Wieder auf Eingabe warten
        }
    });
}