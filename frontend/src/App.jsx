import { Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./auth/AuthContext.jsx";
import Layout from "./components/Layout.jsx";
import { ToastProvider } from "./components/ui.jsx";
import Login from "./pages/Login.jsx";
import PainelAluno from "./pages/aluno/PainelAluno.jsx";
import HistoricoAluno from "./pages/aluno/HistoricoAluno.jsx";
import Turmas from "./pages/professor/Turmas.jsx";

const INICIO = { ALUNO: "/aluno", PROFESSOR: "/professor", SECRETARIA: "/secretaria" };

function Rotas() {
  const { usuario } = useAuth();
  if (!usuario) return <Login />;
  return (
    <Routes>
      <Route element={<Layout />}>
        {usuario.perfil === "ALUNO" && (
          <>
            <Route path="/aluno" element={<PainelAluno />} />
            <Route path="/aluno/historico" element={<HistoricoAluno />} />
          </>
        )}
        {usuario.perfil === "PROFESSOR" && <Route path="/professor" element={<Turmas />} />}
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
