import { removeUser } from "./auth";

export const logout = () => {
  removeUser();
  // Relativa desde src/utils/ → src/pages/auth/login/
  window.location.href = "../pages/auth/login/login.html";
};
