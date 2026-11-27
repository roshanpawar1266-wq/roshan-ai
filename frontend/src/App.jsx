
import { useState, useEffect } from "react";
import api from "./api";
import Auth from "./Auth.jsx";

import {
    Menu,
    Plus,
    MessageSquare,
    Brain,
    Settings,
    Mic,
    Send,
    Sparkles,
    Paperclip,
    PanelLeftClose,
    Copy,
    Pencil,
    Trash2,
    X,
    Check,
} from "lucide-react";

import "./App.css";

function App() {
    // 1. Application states
    const [activePage, setActivePage] = useState("New Chat");
    const [message, setMessage] = useState("");
    const [messages, setMessages] = useState([]);

    // Authentication state
    const [isAuthenticated, setIsAuthenticated] = useState(
        Boolean(localStorage.getItem("token"))
    );

    // Conversation states
    const [conversationId, setConversationId] = useState(null);
    const [conversations, setConversations] = useState([]);
    const [historyLoading, setHistoryLoading] = useState(false);
    const [isLoading, setIsLoading] = useState(false);
    const [sidebarOpen, setSidebarOpen] = useState(true);

    // Daily usage state
    const [remainingMessages, setRemainingMessages] = useState(null);
    const DAILY_LIMIT = 20;

    // Memory states
    const [memories, setMemories] = useState([]);
    const [memoryLoading, setMemoryLoading] = useState(false);
    const [memoryError, setMemoryError] = useState("");
    const [newMemory, setNewMemory] = useState("");
    const [editingMemoryId, setEditingMemoryId] = useState(null);
    const [editingMemoryContent, setEditingMemoryContent] = useState("");

    // 2. Authentication
    const handleLogin = () => {
        setIsAuthenticated(Boolean(localStorage.getItem("token")));
        setRemainingMessages(null);
    };

    const handleLogout = () => {
        localStorage.removeItem("token");
        localStorage.removeItem("email");

        setIsAuthenticated(false);
        setMessages([]);
        setConversationId(null);
        setMemories([]);
        setRemainingMessages(null);
        setMessage("");
        setActivePage("New Chat");
    };

    // 3. Memories
    const fetchMemories = async () => {
        try {
            setMemoryLoading(true);
            setMemoryError("");

            const response = await api.get("/api/memories");

            setMemories(
                Array.isArray(response.data) ? response.data : []
            );
        } catch (error) {
            console.error("Error loading memories:", error);
            setMemoryError("Unable to load memories. Please try again.");
        } finally {
            setMemoryLoading(false);
        }
    };

    const handleAddMemory = async (event) => {
        event.preventDefault();

        const content = newMemory.trim();

        if (!content) {
            setMemoryError("Please enter something to remember.");
            return;
        }

        try {
            setMemoryError("");

            const response = await api.post("/api/memories", {
                content,
            });

            if (response.data) {
                setMemories((previousMemories) => [
                    response.data,
                    ...previousMemories,
                ]);

                setNewMemory("");
            } else {
                setMemoryError("This memory already exists.");
            }
        } catch (error) {
            console.error("Error adding memory:", error);

            setMemoryError(
                error.response?.data?.message ||
                "Unable to save memory. Please try again."
            );
        }
    };

    const startEditingMemory = (memory) => {
        setEditingMemoryId(memory.id);
        setEditingMemoryContent(memory.content);
        setMemoryError("");
    };

    const cancelEditingMemory = () => {
        setEditingMemoryId(null);
        setEditingMemoryContent("");
    };

    const handleUpdateMemory = async (event, id) => {
        event.preventDefault();

        const content = editingMemoryContent.trim();

        if (!content) {
            setMemoryError("Memory content cannot be empty.");
            return;
        }

        try {
            setMemoryError("");

            const response = await api.put(`/api/memories/${id}`, {
                content,
            });

            setMemories((previousMemories) =>
                previousMemories.map((memory) =>
                    memory.id === id ? response.data : memory
                )
            );

            cancelEditingMemory();
        } catch (error) {
            console.error("Error updating memory:", error);

            setMemoryError(
                error.response?.data?.message ||
                "Unable to update memory. Please try again."
            );
        }
    };

    const handleDeleteMemory = async (id) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this memory?"
        );

        if (!confirmed) {
            return;
        }

        try {
            setMemoryError("");

            await api.delete(`/api/memories/${id}`);

            setMemories((previousMemories) =>
                previousMemories.filter((memory) => memory.id !== id)
            );

            if (editingMemoryId === id) {
                cancelEditingMemory();
            }
        } catch (error) {
            console.error("Error deleting memory:", error);

            setMemoryError(
                error.response?.data?.message ||
                "Unable to delete memory. Please try again."
            );
        }
    };

    // Load memories when the Memories page opens
    useEffect(() => {
        if (activePage === "Memories" && isAuthenticated) {
            fetchMemories();
        }
    }, [activePage, isAuthenticated]);

    // 4. Navigation
    const navigation = [
        { name: "New Chat", icon: Plus },
        { name: "Chat History", icon: MessageSquare },
        { name: "Memories", icon: Brain },
        { name: "Settings", icon: Settings },
    ];

    const startNewChat = () => {
        setMessages([]);
        setMessage("");
        setConversationId(null);
        setActivePage("New Chat");
    };

    // 5. Chat history
    const loadConversations = async () => {
        setHistoryLoading(true);

        try {
            const response = await api.get("/api/conversations");
            setConversations(response.data);
        } catch (error) {
            console.error("Error loading conversations:", error);
        } finally {
            setHistoryLoading(false);
        }
    };

    const openConversation = async (id) => {
        try {
            setHistoryLoading(true);

            const response = await api.get(`/api/chat/history/${id}`);
            const conversationMessages = [];

            response.data.forEach((item) => {
                conversationMessages.push({
                    id: `${item.id}-user`,
                    text: item.message,
                    sender: "user",
                });

                conversationMessages.push({
                    id: `${item.id}-assistant`,
                    text: item.reply,
                    sender: "assistant",
                });
            });

            setMessages(conversationMessages);
            setConversationId(id);
            setActivePage("New Chat");
        } catch (error) {
            console.error("Error loading conversation:", error);
        } finally {
            setHistoryLoading(false);
        }
    };

    // 6. Send chat message
    const sendMessage = async (event) => {
        event.preventDefault();

        if (!message.trim() || isLoading) {
            return;
        }

        const userMessage = message.trim();

        // Display the user's message
        setMessages((previous) => [
            ...previous,
            {
                id: Date.now(),
                text: userMessage,
                sender: "user",
            },
        ]);

        setMessage("");
        setActivePage("New Chat");
        setIsLoading(true);

        try {
            const response = await api.post("/api/chat", {
                message: userMessage,
                conversationId: conversationId,
            });

            console.log("Chat API Response:", response.data);

            const aiReply = response.data.reply;

            // Update remaining daily messages
            if (typeof response.data.remainingMessages === "number") {
                setRemainingMessages(response.data.remainingMessages);
            }

            // Update conversation ID
            if (response.data.conversationId) {
                setConversationId(response.data.conversationId);
            }

            if (typeof aiReply !== "string" || !aiReply.trim()) {
                throw new Error(
                    "Backend returned an empty or invalid reply."
                );
            }

            // Display AI response
            setMessages((previous) => [
                ...previous,
                {
                    id: Date.now() + 1,
                    text: aiReply,
                    sender: "assistant",
                },
            ]);
        } catch (error) {
            console.error("Chat API Error:", error);
            console.error("Response Status:", error.response?.status);
            console.error("Response Data:", error.response?.data);

            // Handle daily usage limit
            const errorMessage =
                error.response?.status === 429
                    ? "You've reached your daily limit of 20 messages. Please come back tomorrow!"
                    : "Sorry, something went wrong. Please try again.";

            if (error.response?.status === 429) {
                setRemainingMessages(0);
            }

            setMessages((previous) => [
                ...previous,
                {
                    id: Date.now() + 1,
                    text: errorMessage,
                    sender: "assistant",
                },
            ]);
        } finally {
            setIsLoading(false);
        }
    };

    // Show login/register screen
    if (!isAuthenticated || !localStorage.getItem("token")) {
        return <Auth onLogin={handleLogin} />;
    }

    // 7. Main application interface
    return (
        <div className="app-container">
            {sidebarOpen && (
                <aside className="sidebar">
                    <div className="brand">
                        <div className="brand-logo">R</div>

                        <div>
                            <h2>Roshan AI</h2>
                            <span>Your Personal AI</span>
                        </div>

                        <button
                            className="icon-button sidebar-close"
                            onClick={() => setSidebarOpen(false)}
                            aria-label="Close sidebar"
                        >
                            <PanelLeftClose size={19} />
                        </button>
                    </div>

                    <button
                        className="new-chat-button"
                        onClick={startNewChat}
                    >
                        <Plus size={19} />
                        <span>New Chat</span>
                    </button>

                    <div className="sidebar-label">WORKSPACE</div>

                    <nav className="navigation">
                        {navigation.map((item) => {
                            const Icon = item.icon;

                            return (
                                <button
                                    key={item.name}
                                    className={`nav-item ${
                                        activePage === item.name ? "active" : ""
                                    }`}
                                    onClick={() => {
                                        if (item.name === "New Chat") {
                                            startNewChat();
                                        } else {
                                            setActivePage(item.name);

                                            if (item.name === "Chat History") {
                                                loadConversations();
                                            }
                                        }
                                    }}
                                >
                                    <Icon size={19} />
                                    <span>{item.name}</span>
                                </button>
                            );
                        })}
                    </nav>

                    <div className="sidebar-bottom">
                        <div className="usage-card">
                            <div className="usage-heading">
                                <span>Free Plan</span>
                                <Sparkles size={16} />
                            </div>

                            <p>
                                {remainingMessages === null
                                    ? "Send a message to check your usage."
                                    : `${remainingMessages} of ${DAILY_LIMIT} messages remaining today.`}
                            </p>

                            <div className="usage-progress">
                                <div
                                    style={{
                                        width: `${
                                            remainingMessages === null
                                                ? 0
                                                : ((DAILY_LIMIT - remainingMessages) /
                                                DAILY_LIMIT) * 100
                                        }%`,
                                    }}
                                />
                            </div>

                            <span className="usage-caption">
                                Daily limit: 20 messages · Resets at midnight IST
                            </span>
                        </div>

                        <button
                            className="profile-button"
                            onClick={() => setActivePage("Settings")}
                        >
                            <div className="avatar">R</div>

                            <div className="profile-info">
                                <strong>Your Profile</strong>
                                <span>Personal account</span>
                            </div>

                            <Settings size={17} />
                        </button>

                        <button
                            type="button"
                            className="nav-item"
                            onClick={handleLogout}
                        >
                            <span>Log out</span>
                        </button>
                    </div>
                </aside>
            )}

            <main className="main-area">
                <header className="topbar">
                    <div className="topbar-left">
                        {!sidebarOpen && (
                            <button
                                className="icon-button"
                                onClick={() => setSidebarOpen(true)}
                                aria-label="Open sidebar"
                            >
                                <Menu size={21} />
                            </button>
                        )}

                        <span className="breadcrumb">Workspace</span>
                        <span className="breadcrumb-divider">/</span>
                        <strong>{activePage}</strong>
                    </div>

                    <div className="topbar-right">
                        <span className="online-indicator" />
                        <span className="online-text">Local preview</span>
                        <div className="top-avatar">R</div>
                    </div>
                </header>

                <section className="content-area">
                    {activePage === "New Chat" && (
                        <div className="chat-container">
                            {messages.length === 0 ? (
                                <div className="welcome-section">
                                    <div className="welcome-logo">
                                        <Sparkles size={29} />
                                    </div>

                                    <span className="welcome-tag">
                                        YOUR PERSONAL AI ASSISTANT
                                    </span>

                                    <h1>
                                        Hello! Welcome to
                                        <br />
                                        <span>Roshan AI.</span>
                                    </h1>

                                    <p className="welcome-description">
                                        Your personal space to ask questions,
                                        explore ideas, learn new things and
                                        get things done.
                                    </p>

                                    <div className="feature-grid">
                                        <div className="feature-card">
                                            <MessageSquare size={21} />
                                            <strong>Smart Conversations</strong>
                                            <span>
                                                Ask questions and explore ideas.
                                            </span>
                                        </div>

                                        <div className="feature-card">
                                            <Brain size={21} />
                                            <strong>Personal Memory</strong>
                                            <span>
                                                Manage information you want remembered.
                                            </span>
                                        </div>

                                        <div className="feature-card">
                                            <Mic size={21} />
                                            <strong>Voice Assistant</strong>
                                            <span>
                                                Voice interaction is coming soon.
                                            </span>
                                        </div>
                                    </div>
                                </div>
                            ) : (
                                <div className="messages-area">
                                    {messages.map((item) => (
                                        <div
                                            className="message-row"
                                            key={item.id}
                                        >
                                            <div className="message-avatar">
                                                {item.sender === "user" ? "Y" : "R"}
                                            </div>

                                            <div className="message-content">
                                                <strong>
                                                    {item.sender === "user"
                                                        ? "You"
                                                        : "Roshan AI"}
                                                </strong>

                                                <p>{item.text}</p>

                                                {item.sender === "assistant" && (
                                                    <button
                                                        type="button"
                                                        className="copy-button"
                                                        onClick={() => {
                                                            navigator.clipboard.writeText(
                                                                item.text
                                                            );
                                                        }}
                                                        title="Copy response"
                                                    >
                                                        <Copy size={15} />
                                                        Copy
                                                    </button>
                                                )}
                                            </div>
                                        </div>
                                    ))}

                                    {isLoading && (
                                        <div className="message-row">
                                            <div className="message-avatar">R</div>

                                            <div className="message-content">
                                                <strong>Roshan AI</strong>
                                                <p>Thinking...</p>
                                            </div>
                                        </div>
                                    )}
                                </div>
                            )}

                            <div className="composer-wrapper">
                                <form
                                    className="message-composer"
                                    onSubmit={sendMessage}
                                >
                                    <button
                                        type="button"
                                        className="composer-icon"
                                        aria-label="Attach file"
                                        title="File attachments coming soon"
                                    >
                                        <Paperclip size={19} />
                                    </button>

                                    <input
                                        type="text"
                                        value={message}
                                        onChange={(event) =>
                                            setMessage(event.target.value)
                                        }
                                        placeholder="Message Roshan AI..."
                                        aria-label="Message Roshan AI"
                                    />

                                    <button
                                        type="button"
                                        className="composer-icon microphone-button"
                                        aria-label="Voice input"
                                        title="Voice input coming soon"
                                    >
                                        <Mic size={20} />
                                    </button>

                                    <button
                                        type="submit"
                                        className="send-button"
                                        disabled={!message.trim() || isLoading}
                                        aria-label="Send message"
                                    >
                                        <Send size={18} />
                                    </button>
                                </form>

                                <p className="composer-caption">
                                    Roshan AI can make mistakes. Check important information.
                                </p>
                            </div>
                        </div>
                    )}

                    {activePage === "Chat History" && (
                        <div className="empty-page">
                            <MessageSquare size={35} />
                            <h2>Your Chat History</h2>

                            {historyLoading ? (
                                <p>Loading your conversations...</p>
                            ) : conversations.length === 0 ? (
                                <>
                                    <p>
                                        No conversations found. Start chatting
                                        with Roshan AI!
                                    </p>

                                    <button
                                        className="primary-button"
                                        onClick={startNewChat}
                                    >
                                        <Plus size={18} />
                                        Start a new chat
                                    </button>
                                </>
                            ) : (
                                <div className="conversation-list">
                                    {conversations.map((conversation) => (
                                        <button
                                            key={conversation.id}
                                            className="conversation-item"
                                            onClick={() =>
                                                openConversation(conversation.id)
                                            }
                                        >
                                            <MessageSquare size={18} />
                                            <span>
                                                {conversation.title ||
                                                    `Conversation ${conversation.id}`}
                                            </span>
                                        </button>
                                    ))}
                                </div>
                            )}
                        </div>
                    )}

                    {activePage === "Memories" && (
                        <div className="empty-page">
                            <Brain size={35} />
                            <h2>Your Personal Memories</h2>
                            <p>
                                Manage information you want Roshan AI to remember.
                            </p>

                            <form
                                onSubmit={handleAddMemory}
                                style={{
                                    width: "100%",
                                    maxWidth: "650px",
                                    display: "flex",
                                    gap: "10px",
                                    margin: "20px auto",
                                }}
                            >
                                <input
                                    type="text"
                                    value={newMemory}
                                    onChange={(event) =>
                                        setNewMemory(event.target.value)
                                    }
                                    placeholder="Write something you want Roshan AI to remember..."
                                    aria-label="New memory"
                                    style={{
                                        flex: 1,
                                        minWidth: 0,
                                        padding: "12px",
                                        borderRadius: "8px",
                                    }}
                                />

                                <button
                                    type="submit"
                                    className="primary-button"
                                    disabled={!newMemory.trim()}
                                >
                                    <Plus size={18} />
                                    Add Memory
                                </button>
                            </form>

                            {memoryError && (
                                <p role="alert" style={{ color: "#ef4444" }}>
                                    {memoryError}
                                </p>
                            )}

                            {memoryLoading ? (
                                <p>Loading memories...</p>
                            ) : memories.length === 0 ? (
                                <p>No memories saved yet.</p>
                            ) : (
                                <div
                                    style={{
                                        width: "100%",
                                        maxWidth: "650px",
                                        display: "grid",
                                        gap: "12px",
                                    }}
                                >
                                    {memories.map((memory) => (
                                        <div
                                            key={memory.id}
                                            className="memory-item"
                                            style={{
                                                textAlign: "left",
                                                padding: "16px",
                                                borderRadius: "10px",
                                            }}
                                        >
                                            {editingMemoryId === memory.id ? (
                                                <form
                                                    onSubmit={(event) =>
                                                        handleUpdateMemory(
                                                            event,
                                                            memory.id
                                                        )
                                                    }
                                                >
                                                    <input
                                                        type="text"
                                                        value={editingMemoryContent}
                                                        onChange={(event) =>
                                                            setEditingMemoryContent(
                                                                event.target.value
                                                            )
                                                        }
                                                        aria-label="Edit memory"
                                                        style={{
                                                            width: "100%",
                                                            padding: "10px",
                                                            borderRadius: "8px",
                                                        }}
                                                    />

                                                    <div
                                                        style={{
                                                            display: "flex",
                                                            gap: "8px",
                                                            marginTop: "10px",
                                                        }}
                                                    >
                                                        <button
                                                            type="submit"
                                                            className="primary-button"
                                                        >
                                                            <Check size={16} />
                                                            Save
                                                        </button>

                                                        <button
                                                            type="button"
                                                            className="icon-button"
                                                            onClick={cancelEditingMemory}
                                                        >
                                                            <X size={16} />
                                                            Cancel
                                                        </button>
                                                    </div>
                                                </form>
                                            ) : (
                                                <>
                                                    <p>{memory.content}</p>

                                                    <small>
                                                        {memory.createdAt
                                                            ? new Date(
                                                                memory.createdAt
                                                            ).toLocaleString()
                                                            : ""}
                                                    </small>

                                                    <div
                                                        style={{
                                                            display: "flex",
                                                            gap: "8px",
                                                            marginTop: "10px",
                                                        }}
                                                    >
                                                        <button
                                                            type="button"
                                                            className="icon-button"
                                                            onClick={() =>
                                                                startEditingMemory(
                                                                    memory
                                                                )
                                                            }
                                                            aria-label="Edit memory"
                                                        >
                                                            <Pencil size={16} />
                                                            Edit
                                                        </button>

                                                        <button
                                                            type="button"
                                                            className="icon-button"
                                                            onClick={() =>
                                                                handleDeleteMemory(
                                                                    memory.id
                                                                )
                                                            }
                                                            aria-label="Delete memory"
                                                        >
                                                            <Trash2 size={16} />
                                                            Delete
                                                        </button>
                                                    </div>
                                                </>
                                            )}
                                        </div>
                                    ))}
                                </div>
                            )}
                        </div>
                    )}

                    {activePage === "Settings" && (
                        <div className="empty-page">
                            <Settings size={35} />
                            <h2>Settings</h2>

                            <p>
                                Account preferences, appearance and security
                                settings will be available here.
                            </p>

                            <button
                                type="button"
                                className="primary-button"
                                onClick={handleLogout}
                            >
                                Log out
                            </button>
                        </div>
                    )}
                </section>

                <footer className="app-footer">
                    <span>Roshan AI</span>
                    <span>Dream · Ask · Learn · Grow</span>
                </footer>
            </main>
        </div>
    );
}

export default App;
