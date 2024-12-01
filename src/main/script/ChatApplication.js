import blessed from 'blessed';
import WebSocket from 'ws';

// WebSocket-Client erstellen
const ws = new WebSocket('ws://localhost:8080');

// Benutzerliste und Chat-Tabs
const users = ['User1', 'User2', 'User3'];
const chatTabs = {};
let selectedUser = null;

// Erstelle einen Bildschirm mit Blessed
const screen = blessed.screen({
    smartCSR: true,
    title: 'Chat Application',
});

// Benutzerliste
const userList = blessed.list({
    label: ' Benutzerliste ',
    width: '30%',
    height: '100%',
    left: 0,
    border: { type: 'line' },
    style: {
        border: { fg: 'cyan' },
        selected: { bg: 'cyan', fg: 'black' },
        item: { fg: 'white' },
    },
    items: users,
    keys: true, // Ermöglicht Pfeiltasten-Navigation
    mouse: true, // Ermöglicht Klick-Auswahl
    interactive: true,
});

// Chat-Box
const chatBox = blessed.box({
    label: ' Chat ',
    width: '70%',
    height: '85%',
    left: '30%',
    top: 0,
    border: { type: 'line' },
    scrollable: true,
    alwaysScroll: true,
    scrollbar: {
        style: { bg: 'blue' },
    },
    content: 'Wähle einen Benutzer, um den Chat zu starten!',
});

// Eingabebox
const inputBox = blessed.textbox({
    label: ' Eingabe ',
    width: '70%',
    height: '15%',
    left: '30%',
    top: '85%',
    border: { type: 'line' },
    inputOnFocus: true,
    style: { fg: 'white', border: { fg: 'cyan' } },
});

// WebSocket-Ereignisse
ws.on('open', () => {
    chatBox.setContent('Connected to server!');
    screen.render();
});

ws.on('message', (data) => {
    const message = typeof data === 'string' ? data : data.toString();
    if (selectedUser && chatTabs[selectedUser]) {
        chatTabs[selectedUser].push(message);
        updateChatBox();
    }
});

ws.on('close', () => {
    chatBox.setContent('Disconnected from server.');
    screen.render();
});

// Benutzer auswählen
userList.on('select', (item, index) => {
    selectedUser = users[index];
    if (!chatTabs[selectedUser]) {
        chatTabs[selectedUser] = [];
    }
    updateChatBox();
    inputBox.focus(); // Fokus auf Eingabebox setzen
});

// Nachricht senden
inputBox.on('submit', (message) => {
    if (selectedUser && message.trim() !== '') {
        const formattedMessage = `Du: ${message}`;
        if (!chatTabs[selectedUser]) {
            chatTabs[selectedUser] = [];
        }
        chatTabs[selectedUser].push(formattedMessage);
        ws.send(`${selectedUser}: ${message}`);
        updateChatBox();
    }
    inputBox.clearValue();
    inputBox.focus();
});

// Aktualisiere den Chat
function updateChatBox() {
    if (selectedUser && chatTabs[selectedUser]) {
        chatBox.setContent(chatTabs[selectedUser].join('\n'));
    } else {
        chatBox.setContent('Keine Nachrichten');
    }
    screen.render();
}

// Beenden
screen.key(['escape', 'q', 'C-c'], () => process.exit(0));

// Elemente dem Bildschirm hinzufügen
screen.append(userList);
screen.append(chatBox);
screen.append(inputBox);

// Fokus auf die Benutzerliste setzen
userList.focus();

// Rendern
screen.render();
