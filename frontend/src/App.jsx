import { Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./auth/AuthContext.jsx";
import Layout from "./components/Layout.jsx";
import { ToastProvider } from "./components/ui.jsx";
import Login from "./pages/Login.jsx";

const INICIO = { ALUNO: "/aluno", PROFESSOR: "/professor", SECRETARIA: "/secretaria" };

function Rotas() {
  const { usuario } = useAuth();
  if (!usuario) return <Login />;
  return (
    <Routes>
      <Route element={<Layout />}>
        <Route path="*" element={<Navigate to={INICIO[usuario.perfil]} replace />} />
      </Route>
    </Routes>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <ToastProvider>
        <Rotas />
      </ToastProvider>
    </AuthProvider>
  );
}
