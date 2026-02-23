import api from "./api";
import axios from "axios";

export const useAuthService = () => {
    const login = (user) => {
        const formData = new URLSearchParams();
        formData.append("email", user.email);
        formData.append("password", user.password);

        return api.post("/auth/login", formData, {
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
        });
    };

    const refresh = ({ refreshToken }) => {
        return axios.post(
            "/api/auth/refresh",
            { refreshToken },
            { headers: { "Content-Type": "application/json" } }
        );
    };

    const logout = () => {};

    return { login, refresh, logout };
};