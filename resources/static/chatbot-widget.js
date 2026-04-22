/* ============================================
   FLOATING CHATBOT WIDGET - JAVASCRIPT
   ============================================ */

let chatbotOpen = false;

function initChatbotWidget() {
    // Create chatbot widget HTML
    const widgetHTML = `
        <div class="chatbot-widget">
            <button class="chatbot-button" id="chatbotToggle" onclick="toggleChatbot()" title="Chat with us!">
                💬
            </button>
            <div class="chatbot-panel" id="chatbotPanel">
                <div class="chatbot-header">
                    <h3>ShopBot Assistant</h3>
                    <button class="chatbot-close" onclick="toggleChatbot()">×</button>
                </div>
                <div class="chatbot-messages" id="chatbotMessages"></div>
                <div class="chatbot-input-area">
                    <input type="text" id="chatbotInput" placeholder="Ask me anything..." onkeypress="handleChatbotEnter(event)">
                    <button onclick="sendChatbotMessage()">Send</button>
                </div>
            </div>
        </div>
    `;
    
    document.body.insertAdjacentHTML('beforeend', widgetHTML);
    
    // Initialize chat with welcome message
    addChatbotMessage("Hi! 👋 I'm ShopBot. How can I help you today? Ask me about products, orders, shipping, or anything else!", 'bot');
}

function toggleChatbot() {
    const panel = document.getElementById('chatbotPanel');
    const button = document.getElementById('chatbotToggle');
    
    if (!panel || !button) return;
    
    chatbotOpen = !chatbotOpen;
    
    if (chatbotOpen) {
        panel.classList.add('active');
        button.classList.add('active');
        document.getElementById('chatbotInput').focus();
    } else {
        panel.classList.remove('active');
        button.classList.remove('active');
    }
}

function sendChatbotMessage() {
    const input = document.getElementById('chatbotInput');
    if (!input) return;
    
    const message = input.value.trim();
    if (!message) return;
    
    // Display user message
    addChatbotMessage(message, 'user');
    input.value = '';
    
    // Send to backend
    sendChatbotToBackend(message);
}

async function sendChatbotToBackend(userQuery) {
    try {
        const response = await fetch('http://localhost:8080/api/chatbot', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                query: userQuery,
                session_id: currentSessionId || ''
            })
        });
        
        const data = await response.json();
        
        if (data.success) {
            addChatbotMessage(data.response, 'bot');
        } else {
            addChatbotMessage('Sorry, I encountered an error. Please try again.', 'bot');
        }
    } catch (error) {
        addChatbotMessage('Sorry, I could not process your request.', 'bot');
        console.error('Chat error:', error);
    }
}

function addChatbotMessage(message, sender) {
    const messagesContainer = document.getElementById('chatbotMessages');
    if (!messagesContainer) return;
    
    const messageDiv = document.createElement('div');
    messageDiv.className = `chatbot-message ${sender}`;
    messageDiv.textContent = message;
    
    messagesContainer.appendChild(messageDiv);
    
    // Auto scroll to bottom
    setTimeout(() => {
        messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }, 0);
}

function handleChatbotEnter(event) {
    if (event.key === 'Enter') {
        sendChatbotMessage();
    }
}

// Initialize on DOM load
document.addEventListener('DOMContentLoaded', () => {
    // Small delay to ensure script.js is loaded
    setTimeout(() => {
        initChatbotWidget();
    }, 100);
});
