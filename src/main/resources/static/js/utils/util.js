// Clears the saved login, and asks the backend to delete the dashboard cookie,
// which JavaScript can't access.
export function clearLogin() {
  if (localStorage.getItem("userRole") === "admin") {
    fetch("/admin/logout", { method: "POST", keepalive: true }).catch(
      console.error,
    );
  }

  localStorage.removeItem("userRole");
  localStorage.removeItem("token");
}

export function tokenCheck(token) {
  if (!token) {
    clearLogin();
    alert("Session expired or invalid login. Please log in again to continue.");
    window.location.href = "/";
    return {
      success: false,
      message: "Session expired or invalid login. ",
    };
  }

  return { success: true, message: "Token verified. " };
}

export async function parseJson(data) {
  return await data.json().catch(() => ({}));
}
