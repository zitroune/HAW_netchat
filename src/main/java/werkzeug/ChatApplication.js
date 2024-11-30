const blessed = require('blessed');
const io = require('socket.io-client');

// Erstelle eine Verbindung zum Java-Server (Socket.IO)
const socket = io('http://localhost:3000');

// Erstelle ein Bildschirmobjekt.
const screen = blessed.screen({
    smartCSR: true,
    title: 'Chat Application'
});

// Erstelle einen Bereich für den Chatverlauf.
const chatBox = blessed.box({
    top: 'top',
    left: 'left',
    width: '100%',
    height: '80%',
    label: 'Chat',
    border: {
        type: 'line'
    },
    style: {
        fg: 'white',
        border: {
            fg: '#f0f0f0'
        }
    },
    scrollable: true,
    alwaysScroll: true,
    scrollbar: {
        style: {
            bg: 'blue'
        }
    }
});

// Eingabebox, in der der Benutzer seine Nachricht eingibt.
const inputBox = blessed.textbox({
    bottom: 0,
    left: 'left',
    width: '100%',
    height: 3,
    label: 'Type your message (Press Enter to send)',
    border: {
        type: 'line'
    },
    style: {
        fg: 'white',
        border: {
            fg: '#f0f0f0'
        }
    },
    inputOnFocus: true
});

// Füge den Chatverlauf und die Eingabebox zum Bildschirm hinzu.
screen.append(chatBox);
screen.append(inputBox);

// Nachrichtenhandler für eingehende Nachrichten
socket.on('message', (message) => {
    chatBox.setContent(chatBox.getContent() + '\n' + message);
    screen.render();
});

// Verarbeite Benutzer-Eingaben
inputBox.key('enter', function() {
    const message = inputBox.getValue().trim();
    if (message) {
        const userMessage = `You: ${message}`;
        chatBox.setContent(chatBox.getContent() + '\n' + userMessage);
        socket.emit('message', message); // Sende die Nachricht an den Java-Server
        inputBox.clearValue();
        screen.render();
    }
});

// Bildschirmsteuerung hinzufügen
screen.key(['escape', 'q', 'C-c'], function() {
    return process.exit(0);
});

// Setze den Fokus auf die Eingabebox beim Start.
inputBox.focus();

// Bildschirm rendern
screen.render();
