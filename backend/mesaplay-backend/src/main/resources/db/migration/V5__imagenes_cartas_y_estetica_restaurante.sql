CREATE TABLE IF NOT EXISTS restaurante_estetica (
    id BIGSERIAL PRIMARY KEY,
    restaurante_id BIGINT NOT NULL UNIQUE REFERENCES restaurantes(id),
    palette VARCHAR(240) NULL,
    mood VARCHAR(160) NULL,
    referencias VARCHAR(400) NULL,
    negative_prompt VARCHAR(600) NULL,
    logo_rules VARCHAR(400) NULL,
    estilo_principal VARCHAR(120) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS carta_imagenes (
    id BIGSERIAL PRIMARY KEY,
    carta_id BIGINT NOT NULL REFERENCES cartas(id),
    version INTEGER NOT NULL,
    mode VARCHAR(40) NOT NULL,
    status VARCHAR(30) NOT NULL,
    provider VARCHAR(40) NOT NULL,
    prompt_base VARCHAR(2000) NULL,
    prompt_cliente VARCHAR(2000) NULL,
    prompt_final VARCHAR(4000) NULL,
    revised_prompt VARCHAR(4000) NULL,
    image_url VARCHAR(1000) NULL,
    svg_spec_json TEXT NULL,
    error_message VARCHAR(1200) NULL,
    estimated_cost_usd NUMERIC(10,4) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (carta_id, version)
);

CREATE INDEX IF NOT EXISTS idx_carta_imagenes_carta_id_created_at
ON carta_imagenes (carta_id, created_at DESC);
