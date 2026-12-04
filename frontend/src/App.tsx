import { Navigate, Route, Routes } from 'react-router-dom'

import { AdminRoute, OperarioRoute, ProtectedRoute } from '@/auth/ProtectedRoute'
import { useAuth } from '@/auth/useAuth'
import { AppLayout } from '@/components/AppLayout'
import { ClienteDetailPage } from '@/pages/clientes/ClienteDetailPage'
import { ClienteFormPage } from '@/pages/clientes/ClienteFormPage'
import { ClientesPage } from '@/pages/clientes/ClientesPage'
import { HojaFirmasPage } from '@/pages/clientes/HojaFirmasPage'
import { ContratoFormPage } from '@/pages/contratos/ContratoFormPage'
import { ContratosPage } from '@/pages/contratos/ContratosPage'
import { CuentaPage } from '@/pages/CuentaPage'
import { EmpleadoFormPage } from '@/pages/empleados/EmpleadoFormPage'
import { EmpleadosPage } from '@/pages/empleados/EmpleadosPage'
import { LoginPage } from '@/pages/LoginPage'
import { MiJornadaPage } from '@/pages/MiJornadaPage'
import { NotFoundPage } from '@/pages/NotFoundPage'
import { PartesPage } from '@/pages/partes/PartesPage'
import { PresupuestoFormPage } from '@/pages/presupuestos/PresupuestoFormPage'
import { PresupuestosPage } from '@/pages/presupuestos/PresupuestosPage'

function Home() {
  const { isAdmin } = useAuth()
  return <Navigate to={isAdmin ? '/partes' : '/mi-jornada'} replace />
}

export function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route element={<ProtectedRoute />}>
        {/* Paginas para imprimir: sin cabecera ni menu. */}
        <Route element={<AdminRoute />}>
          <Route path="/clientes/:id/hoja-firmas" element={<HojaFirmasPage />} />
        </Route>

        <Route element={<AppLayout />}>
          <Route path="/" element={<Home />} />
          <Route path="/cuenta" element={<CuentaPage />} />
          <Route element={<OperarioRoute />}>
            <Route path="/mi-jornada" element={<MiJornadaPage />} />
          </Route>

          <Route element={<AdminRoute />}>
            <Route path="/partes" element={<PartesPage />} />
            <Route path="/clientes" element={<ClientesPage />} />
            <Route path="/clientes/nuevo" element={<ClienteFormPage />} />
            <Route path="/clientes/:id" element={<ClienteDetailPage />} />
            <Route path="/clientes/:id/editar" element={<ClienteFormPage />} />
            <Route path="/presupuestos" element={<PresupuestosPage />} />
            <Route path="/presupuestos/nuevo" element={<PresupuestoFormPage />} />
            <Route path="/presupuestos/:id" element={<PresupuestoFormPage />} />
            <Route path="/contratos" element={<ContratosPage />} />
            <Route path="/contratos/nuevo" element={<ContratoFormPage />} />
            <Route path="/contratos/:id" element={<ContratoFormPage />} />
            <Route path="/empleados" element={<EmpleadosPage />} />
            <Route path="/empleados/nuevo" element={<EmpleadoFormPage />} />
            <Route path="/empleados/:id" element={<EmpleadoFormPage />} />
          </Route>
        </Route>
      </Route>

      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  )
}
