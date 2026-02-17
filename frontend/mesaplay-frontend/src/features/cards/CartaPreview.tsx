import type { CardViewModel } from "./types";

type Props = {
  card: CardViewModel;
};

export function CartaPreview({ card }: Props) {
  return (
    <article className="card-preview">
      <header className="card-header">
        <h3>{card.nombre}</h3>
        <div className="badge-row">
          <span>{card.tipo}</span>
          <span>{card.rareza}</span>
          <span>Costo {card.costo}</span>
        </div>
      </header>

      <section className="card-artwork">
        {card.imagenUrl ? <img src={card.imagenUrl} alt={card.nombre} /> : <p>Zona dibujo</p>}
      </section>

      <section className="card-stats">
        <span>ATQ {card.ataque}</span>
        <span>DEF {card.defensa}</span>
        <span>ENG {card.energia}</span>
      </section>

      <section className="card-description">
        <p>{card.descripcionCorta}</p>
        {card.lore && <small>{card.lore}</small>}
      </section>
    </article>
  );
}
