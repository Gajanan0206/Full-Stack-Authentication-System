import React, { useState } from "react";
import Register from "./pages/Register";
import Verify from "./pages/Verify";
import Login from "./pages/Login";
import Logout from "./pages/Logout";

export default function App() {
  const [view, setView] = useState("register");

  return (
    <div>
      {/* NAVBAR */}
      <nav className="navbar navbar-expand-lg navbar-dark bg-primary">
        <div className="container-fluid">
          <a className="navbar-brand fw-bold" href="#">Authify</a>

          <div className="d-flex gap-2">
            <button className="btn btn-light btn-sm" onClick={() => setView("register")}>Register</button>
            <button className="btn btn-light btn-sm" onClick={() => setView("verify")}>Verify OTP</button>
            <button className="btn btn-light btn-sm" onClick={() => setView("login")}>Login</button>

            {/* NEW → LOGOUT BUTTON */}
            <button className="btn btn-danger btn-sm" onClick={() => setView("logout")}>
              Logout
            </button>
          </div>
        </div>
      </nav>

      {/* PAGE CONTENT */}
      <div className="container mt-4">
        {view === "register" && <Register />}
        {view === "verify" && <Verify />}
        {view === "login" && <Login />}
        {view === "logout" && <Logout />}   {/* NEW */}
      </div>
    </div>
  );
}
