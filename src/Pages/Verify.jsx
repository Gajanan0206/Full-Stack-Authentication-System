import React, { useState } from "react";

export default function Verify() {
  const [email, setEmail] = useState("");
  const [otp, setOtp] = useState("");
  const [msg, setMsg] = useState(null);

  // VERIFY OTP
  const verifyOtp = async (e) => {
    e.preventDefault();
    setMsg(null);

    try {
      const res = await fetch("http://localhost:8080/verify-otp", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        credentials: "include",
        body: JSON.stringify({ email, otp }),
      });

      // ✅ Check if response has content
      if (!res.ok) {
        let errorText = await res.text();
        try {
          const errorJson = JSON.parse(errorText);
          throw new Error(errorJson.message || "Verification failed");
        } catch {
          throw new Error(errorText || "Verification failed");
        }
      }

      const data = await res.json();
      setMsg("✅ " + data.message);
    } catch (err) {
      setMsg("❌ " + err.message);
    }
  };

  // SEND RESET OTP
  const sendResetOtp = async () => {
    setMsg(null);

    try {
      const res = await fetch("http://localhost:8080/send-reset-otp", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        credentials: "include",
        body: JSON.stringify({ email }),
      });

      // ✅ Check if response has content
      if (!res.ok) {
        let errorText = await res.text();
        try {
          const errorJson = JSON.parse(errorText);
          throw new Error(errorJson.message || "Failed to send OTP");
        } catch {
          throw new Error(errorText || "Failed to send OTP");
        }
      }

      const data = await res.json();
      setMsg("📩 " + data.message);
    } catch (err) {
      setMsg("❌ " + err.message);
    }
  };

  return (
    <div className="card shadow p-4 mx-auto" style={{ maxWidth: "450px" }}>
      <h3 className="text-center mb-3">Verify OTP</h3>

      <div className="mb-3">
        <label className="form-label">Email</label>
        <input
          className="form-control"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="you@example.com"
          required
        />
      </div>

      <div className="mb-3">
        <label className="form-label">OTP</label>
        <input
          className="form-control"
          value={otp}
          onChange={(e) => setOtp(e.target.value)}
          placeholder="Enter OTP"
        />
      </div>

      <button onClick={verifyOtp} className="btn btn-success w-100 mb-3">
        Verify OTP
      </button>

      <button onClick={sendResetOtp} className="btn btn-primary w-100 mb-3">
        Send Reset OTP
      </button>

      {msg && (
        <div className={`alert ${msg.includes("✅") || msg.includes("📩") ? "alert-success" : "alert-danger"} mt-3`}>
          {msg}
        </div>
      )}
    </div>
  );
}