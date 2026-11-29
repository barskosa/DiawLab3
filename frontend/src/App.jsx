import { Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./auth/AuthContext.jsx";
import Layout from "./components/Layout.jsx";
import { ToastProvider } from "./components/ui.jsx";
import Login from "./pages/Login.jsx";
import PainelAluno from "./pages/aluno/PainelAluno.jsx";
import HistoricoAluno from "./pages/aluno/HistoricoAluno.jsx";
import Turmas from "./pages/professor/Turmas.jsx";
import Cobrancas from "./pages/secretaria/Cobrancas.jsx";
import Cursos from "./pages/secretaria/Cursos.jsx";
import Curriculos from "./pages/secretaria/Curriculos.jsx";
import Disciplinas from "./pages/secretaria/Disciplinas.jsx";
import Usuarios from "./pages/secretaria/Usuarios.jsx";
import Visao from "./pages/secretaria/Visao.jsx";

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
        {usuario.perfil === "SECRETARIA" && (
          <>
            <Route path="/secretaria" element={<Visao />} />
            <Route path="/secretaria/curriculos" element={<Curriculos />} />
            <Route path="/secretaria/cursos" element={<Cursos />} />
            <Route path="/secretaria/disciplinas" element={<Disciplinas />} />
            <Route path="/secretaria/usuarios" element={<Usuarios />} />
            <Route path="/secretaria/cobrancas" element={<Cobrancas />} />
          </>
        )}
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
