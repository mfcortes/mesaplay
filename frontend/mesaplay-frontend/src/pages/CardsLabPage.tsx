import { useMemo, useState } from "react";
import { CartaPreview } from "../features/cards/CartaPreview";
import type { CardViewModel } from "../features/cards/types";

export function CardsLabPage() {
  const [form, setForm] = useState<CardViewModel>({
    nombre: "Carta de Prueba",
    tipo: "ATAQUE",
    rareza: "COMUN",
    costo: 1,
    descripcionCorta: "Ataque base del mazo inicial.",
    lore: "Forjada en la primera noche del torneo.",
    imagenUrl: "",
    ataque: 10,
    defensa: 3,
    energia: 2
  });

  const card = useMemo(() => form, [form]);

  return (
    <section className="cards-lab">
      <div className="panel">
        <h2>Cartas Lab</h2>
        <p>Vista para modelar componentes de carta antes de implementar dinamica de juego.</p>
        <div className="form-grid">
          <label>
            Nombre
            <input value={form.nombre} onChange={(e) => setForm({ ...form, nombre: e.target.value })} />
          </label>
          <label>
            Tipo
            <input value={form.tipo} onChange={(e) => setForm({ ...form, tipo: e.target.value })} />
          </label>
          <label>
            Rareza
            <input value={form.rareza} onChange={(e) => setForm({ ...form, rareza: e.target.value })} />
          </label>
          <label>
            Costo
            <input
              type="number"
              value={form.costo}
              onChange={(e) => setForm({ ...form, costo: Number(e.target.value) })}
            />
          </label>
          <label>
            Imagen URL
            <input value={form.imagenUrl} onChange={(e) => setForm({ ...form, imagenUrl: e.target.value })} />
          </label>
          <label>
            Ataque
            <input
              type="number"
              value={form.ataque}
              onChange={(e) => setForm({ ...form, ataque: Number(e.target.value) })}
            />
          </label>
          <label>
            Defensa
            <input
              type="number"
              value={form.defensa}
              onChange={(e) => setForm({ ...form, defensa: Number(e.target.value) })}
            />
          </label>
          <label>
            Energia
            <input
              type="number"
              value={form.energia}
              onChange={(e) => setForm({ ...form, energia: Number(e.target.value) })}
            />
          </label>
          <label>
            Descripcion
            <textarea
              value={form.descripcionCorta}
              onChange={(e) => setForm({ ...form, descripcionCorta: e.target.value })}
            />
          </label>
          <label>
            Lore
            <textarea value={form.lore} onChange={(e) => setForm({ ...form, lore: e.target.value })} />
          </label>
        </div>
      </div>

      <CartaPreview card={card} />
    </section>
  );
}
