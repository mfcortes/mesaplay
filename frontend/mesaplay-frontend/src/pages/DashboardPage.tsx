import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { apiFetch } from "../api/client";
import { clearSession, getSession } from "../features/auth/session";

type CartaResponse = {
  id: number;
  codigo: string;
  nombre: string;
  tipo: string;
  rareza: string;
  costo: number;
};

type TipoCartaResponse = {
  id: number;
  restauranteCodigo: string;
  codigo: string;
  nombre: string;
  descripcion?: string;
};

type LiderResponse = {
  id: number;
  nombre: string;
  tipoNombre: string;
  puntosTotales: number;
  totalCartasSet: number;
};

type DuplaResponse = {
  fechaOperacion: string;
  liderAId: number;
  liderANombre: string;
  liderBId: number;
  liderBNombre: string;
};

type RestauranteEsteticaResponse = {
  restauranteCodigo: string;
  palette: string | null;
  mood: string | null;
  referencias: string | null;
  negativePrompt: string | null;
  logoRules: string | null;
  estiloPrincipal: string | null;
};

type CartaImagenResponse = {
  id: number;
  cartaId: number;
  version: number;
  mode: string;
  status: string;
  provider: string;
  imageUrl?: string;
  revisedPrompt?: string;
  svgSpecJson?: string;
  errorMessage?: string;
  createdAt: string;
};

export function DashboardPage() {
  const navigate = useNavigate();
  const session = getSession();
  const [cartas, setCartas] = useState<CartaResponse[]>([]);
  const [tipos, setTipos] = useState<TipoCartaResponse[]>([]);
  const [lideres, setLideres] = useState<LiderResponse[]>([]);
  const [dupla, setDupla] = useState<DuplaResponse | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [newTipoCodigo, setNewTipoCodigo] = useState("");
  const [newTipoNombre, setNewTipoNombre] = useState("");
  const [newTipoDescripcion, setNewTipoDescripcion] = useState("");
  const [liderNombre, setLiderNombre] = useState("");
  const [liderHistoria, setLiderHistoria] = useState("");
  const [liderTipoCodigo, setLiderTipoCodigo] = useState("GUERRERO");
  const [pAtk, setPAtk] = useState(3);
  const [pDef, setPDef] = useState(2);
  const [pEng, setPEng] = useState(3);
  const [pCtl, setPCtl] = useState(2);
  const [setLiderId, setSetLiderId] = useState<number | "">("");
  const [setCartaId, setSetCartaId] = useState<number | "">("");
  const [setOrden, setSetOrden] = useState(1);
  const [duoA, setDuoA] = useState<number | "">("");
  const [duoB, setDuoB] = useState<number | "">("");
  const [estetica, setEstetica] = useState<RestauranteEsteticaResponse | null>(null);
  const [palette, setPalette] = useState("");
  const [mood, setMood] = useState("");
  const [referencias, setReferencias] = useState("");
  const [negativePrompt, setNegativePrompt] = useState("");
  const [logoRules, setLogoRules] = useState("");
  const [estiloPrincipal, setEstiloPrincipal] = useState("");
  const [imgCartaId, setImgCartaId] = useState<number | "">("");
  const [imgMode, setImgMode] = useState("RASTER_MVP");
  const [imgPromptCliente, setImgPromptCliente] = useState("");
  const [imgHistory, setImgHistory] = useState<CartaImagenResponse[]>([]);
  const [imgLoading, setImgLoading] = useState(false);

  useEffect(() => {
    if (!session?.sessionToken) {
      navigate("/login");
      return;
    }

    const load = async () => {
      setLoading(true);
      setError(null);
      try {
        const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
        const [cartasData, tiposData, lideresData, esteticaData] = await Promise.all([
          apiFetch<CartaResponse[]>("/cartas", { headers: authHeader }),
          apiFetch<TipoCartaResponse[]>(`/restaurantes/${session.restauranteCodigo}/tipos-carta`, { headers: authHeader }),
          apiFetch<LiderResponse[]>("/leaders/mine", { headers: authHeader }),
          apiFetch<RestauranteEsteticaResponse>(`/restaurantes/${session.restauranteCodigo}/estetica`, { headers: authHeader })
        ]);
        setCartas(cartasData);
        setTipos(tiposData);
        setLideres(lideresData);
        setEstetica(esteticaData);
        setPalette(esteticaData.palette ?? "");
        setMood(esteticaData.mood ?? "");
        setReferencias(esteticaData.referencias ?? "");
        setNegativePrompt(esteticaData.negativePrompt ?? "");
        setLogoRules(esteticaData.logoRules ?? "");
        setEstiloPrincipal(esteticaData.estiloPrincipal ?? "");

        if (lideresData.length > 0) {
          setSetLiderId(lideresData[0].id);
          setDuoA(lideresData[0].id);
          setDuoB(lideresData.length > 1 ? lideresData[1].id : lideresData[0].id);
        }
        if (cartasData.length > 0) {
          setSetCartaId(cartasData[0].id);
          setImgCartaId(cartasData[0].id);
          const history = await apiFetch<CartaImagenResponse[]>(`/cartas/${cartasData[0].id}/imagenes`, { headers: authHeader });
          setImgHistory(history);
        }
        const duoData = await apiFetch<DuplaResponse>("/leaders/active-duo", { headers: authHeader });
        setDupla(duoData);
      } catch (err) {
        const message = err instanceof Error ? err.message : "Error desconocido";
        if (!message.toLowerCase().includes("no hay dupla activa")) {
          setError(message);
        }
        if (message.includes("401")) {
          clearSession();
          navigate("/login");
        }
      } finally {
        setLoading(false);
      }
    };

    void load();
  }, [navigate, session?.restauranteCodigo, session?.sessionToken]);

  if (!session) {
    return null;
  }

  const totalPuntos = pAtk + pDef + pEng + pCtl;

  async function refreshLideres() {
    const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
    const data = await apiFetch<LiderResponse[]>("/leaders/mine", { headers: authHeader });
    setLideres(data);
  }

  async function createTipo() {
    setError(null);
    try {
      const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
      const created = await apiFetch<TipoCartaResponse>(`/restaurantes/${session.restauranteCodigo}/tipos-carta`, {
        method: "POST",
        headers: authHeader,
        body: JSON.stringify({
          codigo: newTipoCodigo,
          nombre: newTipoNombre,
          descripcion: newTipoDescripcion
        })
      });
      setTipos((prev) => [...prev, created]);
      setNewTipoCodigo("");
      setNewTipoNombre("");
      setNewTipoDescripcion("");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
    }
  }

  async function createLider() {
    setError(null);
    try {
      const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
      await apiFetch<LiderResponse>("/leaders", {
        method: "POST",
        headers: authHeader,
        body: JSON.stringify({
          restauranteCodigo: session.restauranteCodigo,
          tipoCodigo: liderTipoCodigo,
          nombre: liderNombre,
          historia: liderHistoria,
          puntosAtaque: pAtk,
          puntosDefensa: pDef,
          puntosEnergia: pEng,
          puntosControl: pCtl
        })
      });
      setLiderNombre("");
      setLiderHistoria("");
      await refreshLideres();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
    }
  }

  async function addCardToSet() {
    if (!setLiderId || !setCartaId) {
      setError("Debes seleccionar lider y carta");
      return;
    }
    setError(null);
    try {
      const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
      await apiFetch(`/leaders/${setLiderId}/set`, {
        method: "POST",
        headers: authHeader,
        body: JSON.stringify({
          cartaId: setCartaId,
          orden: setOrden
        })
      });
      await refreshLideres();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
    }
  }

  async function selectDuo() {
    if (!duoA || !duoB) {
      setError("Selecciona dos lideres");
      return;
    }
    setError(null);
    try {
      const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
      const data = await apiFetch<DuplaResponse>("/leaders/active-duo", {
        method: "POST",
        headers: authHeader,
        body: JSON.stringify({
          liderAId: duoA,
          liderBId: duoB
        })
      });
      setDupla(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
    }
  }

  async function saveEstetica() {
    setError(null);
    try {
      const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
      const saved = await apiFetch<RestauranteEsteticaResponse>(`/restaurantes/${session.restauranteCodigo}/estetica`, {
        method: "PUT",
        headers: authHeader,
        body: JSON.stringify({
          palette,
          mood,
          referencias,
          negativePrompt,
          logoRules,
          estiloPrincipal
        })
      });
      setEstetica(saved);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
    }
  }

  async function refreshImageHistory(cartaId: number) {
    const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
    const history = await apiFetch<CartaImagenResponse[]>(`/cartas/${cartaId}/imagenes`, { headers: authHeader });
    setImgHistory(history);
  }

  async function generateImage() {
    if (!imgCartaId) {
      setError("Selecciona una carta para generar imagen");
      return;
    }
    setError(null);
    setImgLoading(true);
    try {
      const authHeader = { Authorization: `Bearer ${session.sessionToken}` };
      await apiFetch<CartaImagenResponse>(`/cartas/${imgCartaId}/imagenes/generar`, {
        method: "POST",
        headers: authHeader,
        body: JSON.stringify({
          restauranteCodigo: session.restauranteCodigo,
          promptCliente: imgPromptCliente,
          mode: imgMode
        })
      });
      await refreshImageHistory(imgCartaId);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Error desconocido");
    } finally {
      setImgLoading(false);
    }
  }

  return (
    <section className="panel">
      <h2>Dashboard</h2>
      <p>
        Jugador: <strong>{session.nombre}</strong> ({session.email})
      </p>
      <p>
        Restaurante: <strong>{session.restauranteNombre}</strong> [{session.restauranteCodigo}]
      </p>
      <p>
        Mazo activo: <strong>{session.mazoNombre}</strong> (id {session.mazoId})
      </p>

      <div className="auth-links">
        <Link to="/cards-lab">Ir a Cards Lab</Link>
        <button
          type="button"
          onClick={() => {
            clearSession();
            navigate("/login");
          }}
        >
          Cerrar sesion
        </button>
      </div>

      <h3>Cartas disponibles</h3>
      {loading && <p>Cargando cartas...</p>}
      {error && <p className="error">{error}</p>}
      {!loading && (
        <ul>
          {cartas.map((carta) => (
            <li key={carta.id}>
              {carta.codigo} - {carta.nombre} | {carta.tipo} | {carta.rareza} | costo {carta.costo}
            </li>
          ))}
        </ul>
      )}

      <h3>Tipos de carta del restaurante (personalizables)</h3>
      <ul>
        {tipos.map((t) => (
          <li key={t.id}>
            {t.codigo} - {t.nombre}
          </li>
        ))}
      </ul>
      <div className="form-grid">
        <label>
          Codigo tipo
          <input value={newTipoCodigo} onChange={(e) => setNewTipoCodigo(e.target.value)} />
        </label>
        <label>
          Nombre tipo
          <input value={newTipoNombre} onChange={(e) => setNewTipoNombre(e.target.value)} />
        </label>
        <label>
          Descripcion
          <input value={newTipoDescripcion} onChange={(e) => setNewTipoDescripcion(e.target.value)} />
        </label>
      </div>
      <button type="button" onClick={() => void createTipo()}>
        Crear tipo personalizado
      </button>

      <h3>Crear carta lider (10 puntos exactos)</h3>
      <div className="form-grid">
        <label>
          Nombre lider
          <input value={liderNombre} onChange={(e) => setLiderNombre(e.target.value)} />
        </label>
        <label>
          Historia
          <input value={liderHistoria} onChange={(e) => setLiderHistoria(e.target.value)} />
        </label>
        <label>
          Tipo
          <select value={liderTipoCodigo} onChange={(e) => setLiderTipoCodigo(e.target.value)}>
            {tipos.map((t) => (
              <option key={t.id} value={t.codigo}>
                {t.codigo} - {t.nombre}
              </option>
            ))}
          </select>
        </label>
        <label>
          Ataque
          <input type="number" value={pAtk} onChange={(e) => setPAtk(Number(e.target.value))} />
        </label>
        <label>
          Defensa
          <input type="number" value={pDef} onChange={(e) => setPDef(Number(e.target.value))} />
        </label>
        <label>
          Energia
          <input type="number" value={pEng} onChange={(e) => setPEng(Number(e.target.value))} />
        </label>
        <label>
          Control
          <input type="number" value={pCtl} onChange={(e) => setPCtl(Number(e.target.value))} />
        </label>
      </div>
      <p>Total puntos actuales: {totalPuntos} / 10</p>
      <button type="button" onClick={() => void createLider()} disabled={totalPuntos !== 10}>
        Crear lider
      </button>

      <h3>Mis lideres</h3>
      <ul>
        {lideres.map((l) => (
          <li key={l.id}>
            #{l.id} {l.nombre} ({l.tipoNombre}) - puntos {l.puntosTotales}/10 - set {l.totalCartasSet}/10
          </li>
        ))}
      </ul>

      <h3>Agregar carta al set de un lider</h3>
      <div className="form-grid">
        <label>
          Lider
          <select value={setLiderId} onChange={(e) => setSetLiderId(Number(e.target.value))}>
            {lideres.map((l) => (
              <option key={l.id} value={l.id}>
                #{l.id} {l.nombre}
              </option>
            ))}
          </select>
        </label>
        <label>
          Carta
          <select value={setCartaId} onChange={(e) => setSetCartaId(Number(e.target.value))}>
            {cartas.map((c) => (
              <option key={c.id} value={c.id}>
                {c.codigo} - {c.nombre}
              </option>
            ))}
          </select>
        </label>
        <label>
          Orden (1-10)
          <input
            type="number"
            min={1}
            max={10}
            value={setOrden}
            onChange={(e) => setSetOrden(Number(e.target.value))}
          />
        </label>
      </div>
      <button type="button" onClick={() => void addCardToSet()}>
        Agregar carta al set
      </button>

      <h3>Seleccion de dupla lider activa (hoy)</h3>
      <div className="form-grid">
        <label>
          Lider A
          <select value={duoA} onChange={(e) => setDuoA(Number(e.target.value))}>
            {lideres.map((l) => (
              <option key={l.id} value={l.id}>
                #{l.id} {l.nombre}
              </option>
            ))}
          </select>
        </label>
        <label>
          Lider B
          <select value={duoB} onChange={(e) => setDuoB(Number(e.target.value))}>
            {lideres.map((l) => (
              <option key={l.id} value={l.id}>
                #{l.id} {l.nombre}
              </option>
            ))}
          </select>
        </label>
      </div>
      <button type="button" onClick={() => void selectDuo()}>
        Activar dupla
      </button>
      {dupla && (
        <p>
          Dupla activa {dupla.fechaOperacion}: {dupla.liderANombre} + {dupla.liderBNombre}
        </p>
      )}

      <h3>Arte IA - Perfil visual del restaurante</h3>
      {estetica && (
        <p>
          Perfil cargado para: <strong>{estetica.restauranteCodigo}</strong>
        </p>
      )}
      <div className="form-grid">
        <label>
          Palette
          <input value={palette} onChange={(e) => setPalette(e.target.value)} />
        </label>
        <label>
          Mood
          <input value={mood} onChange={(e) => setMood(e.target.value)} />
        </label>
        <label>
          Referencias
          <input value={referencias} onChange={(e) => setReferencias(e.target.value)} />
        </label>
        <label>
          Negative prompt
          <input value={negativePrompt} onChange={(e) => setNegativePrompt(e.target.value)} />
        </label>
        <label>
          Reglas logo
          <input value={logoRules} onChange={(e) => setLogoRules(e.target.value)} />
        </label>
        <label>
          Estilo principal
          <input value={estiloPrincipal} onChange={(e) => setEstiloPrincipal(e.target.value)} />
        </label>
      </div>
      <button type="button" onClick={() => void saveEstetica()}>
        Guardar perfil estético
      </button>

      <h3>Arte IA - Generar imagen de carta</h3>
      <div className="form-grid">
        <label>
          Carta
          <select
            value={imgCartaId}
            onChange={(e) => {
              const id = Number(e.target.value);
              setImgCartaId(id);
              void refreshImageHistory(id);
            }}
          >
            {cartas.map((c) => (
              <option key={c.id} value={c.id}>
                {c.codigo} - {c.nombre}
              </option>
            ))}
          </select>
        </label>
        <label>
          Modo
          <select value={imgMode} onChange={(e) => setImgMode(e.target.value)}>
            <option value="RASTER_MVP">RASTER_MVP</option>
            <option value="SVG_SPEC_V1">SVG_SPEC_V1</option>
          </select>
        </label>
        <label>
          Prompt cliente
          <input value={imgPromptCliente} onChange={(e) => setImgPromptCliente(e.target.value)} />
        </label>
      </div>
      <button type="button" onClick={() => void generateImage()} disabled={imgLoading}>
        {imgLoading ? "Generando..." : "Generar imagen"}
      </button>

      <h4>Historial de imagenes</h4>
      <ul>
        {imgHistory.map((img) => (
          <li key={img.id}>
            v{img.version} | {img.mode} | {img.status} | {img.provider} |{" "}
            {new Date(img.createdAt).toLocaleString()}
            {img.imageUrl && (
              <>
                {" "}
                - <a href={img.imageUrl} target="_blank" rel="noreferrer">ver imagen</a>
              </>
            )}
            {img.errorMessage && <> - error: {img.errorMessage}</>}
          </li>
        ))}
      </ul>
    </section>
  );
}
