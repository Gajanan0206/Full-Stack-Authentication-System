import React, { useState } from "react";

export default function Logout() {
  const [msg, setMsg] = useState("");

  const handleLogout = async () => {
    try {
      const res = await fetch("http://localhost:8080/logout", {
        method: "POST",
        credentials: "include"
      });
      if (res.ok) {
        setMsg("Logged out successfully");
      } else {
        setMsg("Logout failed");
      }
    } catch (err) {
      setMsg("Error occurred");
    }
  };

  // 👇 RUN LOGOUT AUTOMATICALLY ON PAGE LOAD
  React.useEffect(() => {
    handleLogout();
  }, []);

  return (
    <div className="container">
      <h2>{msg}</h2>
    </div>
  );
}
