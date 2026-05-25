import axios from "axios";

const api = axios.create({
  baseURL: "/api",
});

export function isValidJwt(token: string | null): token is string {
  return (
    typeof token === "string" &&
    token !== "undefined" &&
    token !== "null" &&
    token.split(".").length === 3
  );
}

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("token");

  if (isValidJwt(token)) {
    config.headers.set("Authorization", `Bearer ${token}`);
  } else {
    localStorage.removeItem("token");
    config.headers.delete("Authorization");
  }

  return config;
});

export default api;