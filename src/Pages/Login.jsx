import React, { useState } from "react";
import axios from "axios";

export default function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");

  // Reset Password State
  const [showResetSection, setShowResetSection] = useState(false);
  const [resetOtp, setResetOtp] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [message, setMessage] = useState("");

  // Login API
  const handleLogin = async () => {
    try {
      const res = await axios.post("http://localhost:8080/login", {
        email,
        password,
      });

      // ✅ Check if response has success field
      if (res.data.success) {
        setMessage("✅ " + res.data.message);
        // You can redirect or store token here
        console.log("Login successful! Token:", res.data.token);
      } else {
        setMessage("❌ " + res.data.message);
      }
    } catch (err) {
      // ✅ Extract message from error response
      const errorMsg = err.response?.data?.message || "Invalid email or password!";
      setMessage("❌ " + errorMsg);
    }
  };

  // Step 1: Send Reset OTP
  const sendResetOtp = async () => {
    try {
      const res = await axios.post("http://localhost:8080/send-reset-otp", {
        email,
      });

      if (res.data.success) {
        setShowResetSection(true);
        setMessage("📩 " + res.data.message);
      } else {
        setMessage("❌ " + res.data.message);
      }
    } catch (err) {
      const errorMsg = err.response?.data?.message || "Email not found!";
      setMessage("❌ " + errorMsg);
    }
  };

  // Step 2: Reset Password
  const resetPassword = async () => {
    try {
      const res = await axios.post("http://localhost:8080/reset-password", {
        email,
        otp: resetOtp,
        newPassword,
      });

      if (res.data.success) {
        setMessage("✅ " + res.data.message);
        setShowResetSection(false);
        setResetOtp("");
        setNewPassword("");
      } else {
        setMessage("❌ " + res.data.message);
      }
    } catch (err) {
      const errorMsg = err.response?.data?.message || "Invalid OTP!";
      setMessage("❌ " + errorMsg);
    }
  };

  return (
    <div style={{
      maxWidth: "450px",
      margin: "auto",
      marginTop: "70px",
      padding: "30px",
      boxShadow: "0 0 15px rgba(0,0,0,0.1)",
      borderRadius: "10px"
    }}>
      <h2 style={{ textAlign: "center", marginBottom: "20px" }}>Login</h2>

      {message && (
        <p style={{ 
          color: message.includes("✅") ? "green" : "red", 
          textAlign: "center",
          padding: "10px",
          backgroundColor: message.includes("✅") ? "#e6ffe6" : "#ffe6e6",
          borderRadius: "5px",
          marginBottom: "15px"
        }}>
          {message}
        </p>
      )}

      {/* Email */}
      <label>Email</label>
      <input
        type="email"
        placeholder="Enter Email"
        className="form-control"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
      />

      {/* Password */}
      {!showResetSection && (
        <>
          <label style={{ marginTop: "15px" }}>Password</label>
          <input
            type="password"
            placeholder="Enter Password"
            className="form-control"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
          />

          <button
            onClick={handleLogin}
            style={{
              marginTop: "20px",
              width: "100%",
              padding: "10px",
              backgroundColor: "#0066ff",
              color: "white",
              border: "none",
              borderRadius: "5px",
              cursor: "pointer"
            }}
          >
            Login
          </button>
        </>
      )}

      {/* Reset Password Button */}
      {!showResetSection && (
        <button
          onClick={sendResetOtp}
          style={{
            marginTop: "20px",
            width: "100%",
            padding: "10px",
            backgroundColor: "#0047b3",
            color: "white",
            border: "none",
            borderRadius: "5px",
            cursor: "pointer"
          }}
        >
          Reset Password
        </button>
      )}

      {/* OTP + New Password Section */}
      {showResetSection && (
        <>
          <label style={{ marginTop: "20px" }}>Enter Reset Password OTP</label>
          <input
            type="text"
            placeholder="Enter OTP"
            className="form-control"
            value={resetOtp}
            onChange={(e) => setResetOtp(e.target.value)}
          />

          <label style={{ marginTop: "15px" }}>New Password</label>
          <input
            type="password"
            placeholder="Enter New Password"
            className="form-control"
            value={newPassword}
            onChange={(e) => setNewPassword(e.target.value)}
          />

          <button
            onClick={resetPassword}
            style={{
              marginTop: "20px",
              width: "100%",
              padding: "10px",
              backgroundColor: "green",
              color: "white",
              border: "none",
              borderRadius: "5px",
              cursor: "pointer"
            }}
          >
            Reset Password
          </button>
        </>
      )}
    </div>
  );
}