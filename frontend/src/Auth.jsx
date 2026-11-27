
import { useState } from "react";
import api from "./api";
import { Sparkles, Mail, Lock, UserRound, Eye, EyeOff } from "lucide-react";

function Auth({ onLogin }) {
    const [isLogin, setIsLogin] = useState(true);
    const [name, setName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");localStorage
    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError("");
        setSuccess("");

        if (!isLogin && password.length < 8) {
            setError("Password must be at least 8 characters.");
            return;
        }

        try {
            setLoading(true);

            if (isLogin) {
                const response = await api.post("/api/auth/login", {
                    email,
                    password,
                });

                if (!response.data.token) {
                    throw new Error("Login response does not contain a token.");
                }

                localStorage.setItem("token", response.data.token);
                localStorage.setItem("email", response.data.email);
                localStorage.setItem("email", response.data.email);

                onLogin();
            } else {
                const response = await api.post("/api/auth/register", {
                    name,
                    email,
                    password,
                });

                setSuccess(response.data || "Registration successful. Please log in.");
                setIsLogin(true);
                setPassword("");
            }

        }
     catch (err) {
        console.error("AUTH ERROR:", err);

        if (err.response) {
            console.error("STATUS:", err.response.status);
            console.error("RESPONSE:", err.response.data);

            const data = err.response.data;

            setError(
                typeof data === "string"
                    ? data
                    : data?.message || JSON.stringify(data)
            );
        } else {
            setError(err.message || "Unable to connect to the server.");
        }
     } finally {
            setLoading(false);
        }
    };



    return (
        <div className="auth-container">
            <div className="auth-card">
                <div className="auth-logo">
                    <div className="brand-logo">R</div>
                    <h2>Roshan AI</h2>
                    <p>Your Personal AI Assistant</p>
                </div>

                <div className="auth-heading">
                    <h1>{isLogin ? "Welcome back" : "Create your account"}</h1>
                    <p>
                        {isLogin
                            ? "Sign in to continue to Roshan AI."
                            : "Join Roshan AI and start your journey."}
                    </p>
                </div>

                {error && <div className="auth-error">{error}</div>}
                {success && <div className="auth-success">{success}</div>}

                <form onSubmit={handleSubmit}>
                    {!isLogin && (
                        <div className="auth-input-group">
                            <label>Full Name</label>
                            <div className="auth-input">
                                <UserRound size={18} />
                                <input
                                    type="text"
                                    placeholder="Enter your name"
                                    value={name}
                                    onChange={(e) => setName(e.target.value)}
                                    maxLength={100}
                                    required
                                />
                            </div>
                        </div>
                    )}

                    <div className="auth-input-group">
                        <label>Email Address</label>
                        <div className="auth-input">
                            <Mail size={18} />
                            <input
                                type="email"
                                placeholder="Enter your email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                        </div>
                    </div>

                    <div className="auth-input-group">
                        <label>Password</label>
                        <div className="auth-input">
                            <Lock size={18} />
                            <input
                                type={showPassword ? "text" : "password"}
                                placeholder="Enter your password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                maxLength={100}
                                required
                            />

                            <button
                                type="button"
                                className="password-toggle"
                                onClick={() => setShowPassword(!showPassword)}
                                aria-label="Toggle password visibility"
                            >
                                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                            </button>
                        </div>
                    </div>

                    <button className="auth-submit" type="submit" disabled={loading}>
                        {loading
                            ? "Please wait..."
                            : isLogin
                                ? "Sign In"
                                : "Create Account"}
                    </button>
                </form>

                <div className="auth-switch">
                    {isLogin ? "Don't have an account?" : "Already have an account?"}
                    <button
                        type="button"
                        onClick={() => {
                            setIsLogin(!isLogin);
                            setError("");
                            setSuccess("");
                        }}
                    >
                        {isLogin ? "Create Account" : "Sign In"}
                    </button>
                </div>

                <div className="auth-footer">
                    <Sparkles size={14} />
                    Dream · Ask · Learn · Grow
                </div>
            </div>
        </div>
    );
}

export default Auth;
