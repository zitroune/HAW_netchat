const blessed = require('blessed');

// Erstelle ein Bildschirmobjekt
const screen = blessed.screen({
    smartCSR: true,
    title: 'Simple Chat Application'
});

// Erstelle einen Bereich für den Chatverlauf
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
    alwaysScroll: true
});

// Eingabebox
const inputBox = blessed.textbox({
    bottom: 0,
    left: 'left',
    width: '100%',
    height: 3,
    label: 'Type your message (Press Enter)',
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

// Hinzufügen von Widgets
screen.append(chatBox);
screen.append(inputBox);

// Eingaben verarbeiten
inputBox.key('enter', function () {
    const message = inputBox.getValue();
    chatBox.setContent(chatBox.getContent() + '\n' + 'You: ' + message);
    inputBox.clearValue();
    screen.render();
});

// Beenden mit Escape oder Strg+C
screen.key(['escape', 'C-c'], function () {
    process.exit(0);
});

// Fokus auf Eingabebox setzen
inputBox.focus();
screen.render();