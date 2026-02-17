CREATE TABLE IF NOT EXISTS tipos_carta_restaurante (
    id BIGSERIAL PRIMARY KEY,
    restaurante_id BIGINT NOT NULL REFERENCES restaurantes(id),
    codigo VARCHAR(40) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(240) NULL,
    activo BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (restaurante_id, codigo)
);

CREATE TABLE IF NOT EXISTS cartas_lider (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios_cuenta(id),
    restaurante_id BIGINT NOT NULL REFERENCES restaurantes(id),
    tipo_id BIGINT NOT NULL REFERENCES tipos_carta_restaurante(id),
    nombre VARCHAR(120) NOT NULL,
    historia VARCHAR(2000) NULL,
    puntos_ataque INTEGER NOT NULL DEFAULT 0,
    puntos_defensa INTEGER NOT NULL DEFAULT 0,
    puntos_energia INTEGER NOT NULL DEFAULT 0,
    puntos_control INTEGER NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS lider_set_cartas (
    id BIGSERIAL PRIMARY KEY,
    lider_id BIGINT NOT NULL REFERENCES cartas_lider(id) ON DELETE CASCADE,
    carta_id BIGINT NOT NULL REFERENCES cartas(id),
    orden INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (lider_id, carta_id),
    UNIQUE (lider_id, orden)
);

CREATE TABLE IF NOT EXISTS dupla_lider_activa (
    id BIGSERIAL PRIMARY KEY,
    usuario_id BIGINT NOT NULL REFERENCES usuarios_cuenta(id),
    lider_a_id BIGINT NOT NULL REFERENCES cartas_lider(id),
    lider_b_id BIGINT NOT NULL REFERENCES cartas_lider(id),
    fecha_operacion DATE NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (usuario_id, fecha_operacion)
);

INSERT INTO tipos_carta_restaurante (restaurante_id, codigo, nombre, descripcion, activo)
SELECT r.id, 'GUERRERO', 'Guerrero', 'Tipo ofensivo para combate directo', true
FROM restaurantes r
WHERE r.codigo = 'MUNDOCARTA'
ON CONFLICT (restaurante_id, codigo) DO NOTHING;

INSERT INTO tipos_carta_restaurante (restaurante_id, codigo, nombre, descripcion, activo)
SELECT r.id, 'TACTICO', 'Tactico', 'Tipo de control y estrategia', true
FROM restaurantes r
WHERE r.codigo = 'MUNDOCARTA'
ON CONFLICT (restaurante_id, codigo) DO NOTHING;
