-- Esquema inicial de la gestion de la empresa de limpieza.
--
-- Convenciones:
--   * Los enumerados se guardan como texto (EnumType.STRING): legibles y sin depender del orden.
--   * Los textos largos son varchar(n) y no text para que el validador de Hibernate no discuta.
--   * Las fechas de trabajo (dia del parte, hora prevista) son date/time locales: un parte del
--     lunes a las 7:00 es el lunes a las 7:00 en Elche, no un instante UTC.

-- ---------------------------------------------------------------------------------------------
-- Usuarios: solo los crea un administrador. No hay registro publico.
-- ---------------------------------------------------------------------------------------------
create table users (
    id            bigserial    primary key,
    username      varchar(50)  not null,
    password_hash varchar(255) not null,
    display_name  varchar(100) not null,
    enabled       boolean      not null default true,
    created_at    timestamptz  not null default now()
);

create unique index ux_users_username on users (lower(username));

create table user_roles (
    user_id bigint      not null references users (id) on delete cascade,
    role    varchar(50) not null,
    primary key (user_id, role)
);

-- ---------------------------------------------------------------------------------------------
-- Personal
-- ---------------------------------------------------------------------------------------------
create table empleados (
    id         bigserial    primary key,
    nombre     varchar(100) not null,
    apellidos  varchar(150) not null,
    dni        varchar(20),
    telefono   varchar(20)  not null,
    fecha_alta date         not null,
    activo     boolean      not null default true,
    notas      varchar(2000),
    -- Cuenta para entrar en la aplicacion movil. Opcional: no todos la necesitan.
    user_id    bigint       unique references users (id) on delete set null,
    created_at timestamptz  not null default now(),
    updated_at timestamptz  not null default now()
);

create unique index ux_empleados_dni on empleados (upper(dni)) where dni is not null;

-- ---------------------------------------------------------------------------------------------
-- Clientes: cada CIF es un cliente. Una comunidad y su garaje con CIF propio son dos clientes.
-- ---------------------------------------------------------------------------------------------
create table clientes (
    id                     bigserial    primary key,
    nombre                 varchar(200) not null,
    cif                    varchar(20)  not null,
    tipo                   varchar(20)  not null,
    direccion              varchar(255) not null,
    codigo_postal          varchar(10),
    poblacion              varchar(100) not null,
    -- Administrador de fincas: si existe, la factura va a el.
    administrador_nombre   varchar(150),
    administrador_telefono varchar(20),
    administrador_email    varchar(255),
    -- Persona de contacto (presidente/a de la comunidad, responsable de la oficina...).
    contacto_nombre        varchar(150),
    contacto_cargo         varchar(100),
    contacto_telefono      varchar(20),
    contacto_email         varchar(255),
    instrucciones_acceso   varchar(2000),
    tiene_alarma           boolean      not null default false,
    activo                 boolean      not null default true,
    notas                  varchar(2000),
    created_at             timestamptz  not null default now(),
    updated_at             timestamptz  not null default now()
);

create unique index ux_clientes_cif on clientes (upper(cif));

-- Llaves de acceso. Sin empleado = esta en la oficina.
create table llaves (
    id           bigserial    primary key,
    cliente_id   bigint       not null references clientes (id) on delete cascade,
    etiqueta     varchar(50)  not null,
    descripcion  varchar(200),
    empleado_id  bigint       references empleados (id) on delete set null,
    entregada_el date,
    created_at   timestamptz  not null default now()
);

create index ix_llaves_cliente_id on llaves (cliente_id);
create index ix_llaves_empleado_id on llaves (empleado_id);

-- ---------------------------------------------------------------------------------------------
-- Presupuestos y contratos. Las lineas describen el trabajo recurrente:
-- "Limpieza de escalera completa, lunes y jueves a las 8:00, 90 minutos".
-- `dias` guarda los dias de la semana separados por comas (MONDAY,THURSDAY).
-- ---------------------------------------------------------------------------------------------
create table presupuestos (
    id              bigserial     primary key,
    numero          varchar(20)   not null unique,
    cliente_id      bigint        not null references clientes (id),
    fecha           date          not null,
    estado          varchar(20)   not null,
    importe_mensual numeric(10, 2) not null,
    notas           varchar(2000),
    created_at      timestamptz   not null default now(),
    updated_at      timestamptz   not null default now()
);

create index ix_presupuestos_cliente_id on presupuestos (cliente_id);

create table presupuesto_lineas (
    id               bigserial    primary key,
    presupuesto_id   bigint       not null references presupuestos (id) on delete cascade,
    orden            int          not null,
    descripcion      varchar(200) not null,
    dias             varchar(100) not null,
    hora_inicio      time,
    duracion_minutos int          not null
);

create table contratos (
    id              bigserial     primary key,
    numero          varchar(20)   not null unique,
    cliente_id      bigint        not null references clientes (id),
    presupuesto_id  bigint        unique references presupuestos (id),
    fecha_firma     date,
    fecha_inicio    date          not null,
    fecha_fin       date,
    estado          varchar(20)   not null,
    importe_mensual numeric(10, 2) not null,
    notas           varchar(2000),
    created_at      timestamptz   not null default now(),
    updated_at      timestamptz   not null default now()
);

create index ix_contratos_cliente_id on contratos (cliente_id);

create table contrato_lineas (
    id               bigserial    primary key,
    contrato_id      bigint       not null references contratos (id) on delete cascade,
    orden            int          not null,
    descripcion      varchar(200) not null,
    dias             varchar(100) not null,
    hora_inicio      time,
    duracion_minutos int          not null,
    -- Operario que hace habitualmente este trabajo; los partes se le asignan a el.
    empleado_id      bigint       references empleados (id) on delete set null
);

-- ---------------------------------------------------------------------------------------------
-- Partes de trabajo: cada visita concreta. Los recurrentes salen de una linea de contrato;
-- los puntuales (una limpieza de obra, un abrillantado) se crean a mano y no tienen linea.
-- ---------------------------------------------------------------------------------------------
create table partes (
    id                  bigserial    primary key,
    fecha               date         not null,
    cliente_id          bigint       not null references clientes (id),
    contrato_linea_id   bigint       references contrato_lineas (id) on delete set null,
    empleado_id         bigint       references empleados (id) on delete set null,
    descripcion         varchar(200) not null,
    hora_prevista       time,
    duracion_minutos    int,
    estado              varchar(20)  not null,
    hora_inicio_real    time,
    hora_fin_real       time,
    trabajos_realizados varchar(2000),
    incidencia          varchar(2000),
    created_at          timestamptz  not null default now(),
    updated_at          timestamptz  not null default now()
);

-- Generar los partes dos veces para el mismo dia no debe duplicarlos.
create unique index ux_partes_linea_fecha on partes (contrato_linea_id, fecha)
    where contrato_linea_id is not null;
create index ix_partes_fecha on partes (fecha);
create index ix_partes_cliente_fecha on partes (cliente_id, fecha);
create index ix_partes_empleado_fecha on partes (empleado_id, fecha);
