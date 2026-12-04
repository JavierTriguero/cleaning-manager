-- Fotos de los partes (sobre todo de incidencias: una puerta rota, un cuarto inundado...).
--
-- Se guardan en la propia base de datos: son pocas y pequenas (el movil las reduce a ~1600 px
-- en JPEG antes de subirlas), y asi una copia de seguridad de PostgreSQL lo incluye todo.
-- Si algun dia pesan demasiado, se mueven a un almacenamiento de ficheros sin tocar la API.
create table parte_fotos (
    id           bigserial    primary key,
    parte_id     bigint       not null references partes (id) on delete cascade,
    content_type varchar(50)  not null,
    tamano       int          not null,
    datos        bytea        not null,
    subida_por   bigint       references users (id) on delete set null,
    created_at   timestamptz  not null default now()
);

create index ix_parte_fotos_parte_id on parte_fotos (parte_id);
