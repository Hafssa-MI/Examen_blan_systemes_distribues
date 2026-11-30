// @ts-nocheck
import { useEffect, useState } from "react";

const API = "http://localhost:9999/api";
const NEXT = { CREATED: "ACTIVATED", ACTIVATED: "PREPARING", PREPARING: "SHIPPED", SHIPPED: "DELIVERED" };
const ACTION = { CREATED: "Activer", ACTIVATED: "Préparer", PREPARING: "Expédier", SHIPPED: "Livrer" };
const STATUS = { CREATED: "Créée", ACTIVATED: "Activée", PREPARING: "En préparation", SHIPPED: "Expédiée", DELIVERED: "Livrée", CANCELLED: "Abandonnée" };
const TABS = ["Clients", "Produits", "Commandes", "Analytics"];

async function call(path, options) {
  const res = await fetch(API + path, options);
  if (!res.ok) throw new Error(`Erreur ${res.status} sur ${path}`);
  const text = await res.text();
  try { return JSON.parse(text); } catch { return text; }
}

const post = (path, body) =>
    call(path, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });

const money = (v) => `${Number(v || 0).toLocaleString("fr-FR", { maximumFractionDigits: 2 })} DH`;

const orderTotal = (o) =>
    (o.lines || []).reduce((s, l) => s + l.unitPrice * l.quantity * (1 - (l.discount || 0)), 0);

function Table({ headers, empty, children }) {
  return (
      <div className="table-wrap">
        <table>
          <thead><tr>{headers.map((h) => <th key={h}>{h}</th>)}</tr></thead>
          <tbody>
          {empty ? <tr><td className="empty" colSpan={headers.length}>Aucune donnée</td></tr> : children}
          </tbody>
        </table>
      </div>
  );
}

export default function App() {
  const [tab, setTab] = useState("Clients");
  const [data, setData] = useState({ customers: [], categories: [], products: [], orders: [], stats: [] });
  const [message, setMessage] = useState(null);
  const { customers, categories, products, orders, stats } = data;

  const load = async () => {
    const sources = {
      customers: "/customers/queries/all",
      categories: "/inventory/queries/categories/all",
      products: "/inventory/queries/products/all",
      orders: "/order/queries/all",
      stats: "/analytics/orders",
    };
    await Promise.all(Object.entries(sources).map(async ([key, path]) => {
      try {
        const result = await call(path);
        if (Array.isArray(result)) setData((d) => ({ ...d, [key]: result }));
      } catch (e) {
        setMessage({ type: "error", text: e.message });
      }
    }));
  };

  useEffect(() => { load(); }, []);

  const run = async (action) => {
    try {
      await action();
      setMessage({ type: "success", text: "Opération réussie" });
      setTimeout(load, 1000);
      return true;
    } catch (e) {
      setMessage({ type: "error", text: e.message });
      return false;
    }
  };

  const submit = (handler) => async (e) => {
    e.preventDefault();
    const form = e.target;
    const values = Object.fromEntries(new FormData(form));
    if (await run(() => handler(values))) form.reset();
  };

  const changeStatus = (id, status) =>
      run(() => call(`/order/commands/${id}/status?status=${status}`, { method: "PUT" }));

  return (
      <>
        <header>
          <div className="container header-content">
            <div>
              <h1>Gestion des commandes</h1>
              <p>Microservices · CQRS · Event Sourcing</p>
            </div>
            <button className="secondary" onClick={() => { setMessage(null); load(); }}>Actualiser</button>
          </div>
        </header>

        <main className="container">
          <div className="summary">
            <div className="stat blue"><span>Clients</span><strong>{customers.length}</strong></div>
            <div className="stat green"><span>Produits</span><strong>{products.length}</strong></div>
            <div className="stat purple"><span>Commandes</span><strong>{orders.length}</strong></div>
            <div className="stat orange">
              <span>Montant total</span>
              <strong>{money(orders.filter((o) => o.status !== "CANCELLED").reduce((s, o) => s + orderTotal(o), 0))}</strong>
            </div>
          </div>

          {message && <div className={`alert ${message.type}`}>{message.text}</div>}

          <nav>
            {TABS.map((t) => (
                <button key={t} className={tab === t ? "tab active" : "tab"} onClick={() => setTab(t)}>{t}</button>
            ))}
          </nav>

          {tab === "Clients" && (
              <section className="card">
                <h2>Nouveau client</h2>
                <form onSubmit={submit((d) => post("/customers/commands/create", d))}>
                  <input name="name" placeholder="Nom" required />
                  <input name="address" placeholder="Adresse" required />
                  <input name="email" type="email" placeholder="Email" required />
                  <input name="phone" placeholder="Téléphone" required />
                  <button>Ajouter</button>
                </form>
                <Table headers={["Nom", "Adresse", "Email", "Téléphone"]} empty={!customers.length}>
                  {customers.map((c) => (
                      <tr key={c.id}><td><b>{c.name}</b></td><td>{c.address}</td><td>{c.email}</td><td>{c.phone}</td></tr>
                  ))}
                </Table>
              </section>
          )}

          {tab === "Produits" && (
              <>
                <section className="card">
                  <h2>Catégories</h2>
                  <form onSubmit={submit((d) => post("/inventory/commands/categories/create", d))}>
                    <input name="name" placeholder="Nom" required />
                    <input name="description" placeholder="Description" required />
                    <button>Ajouter</button>
                  </form>
                  <div className="chips">
                    {categories.map((c) => <span className="chip" key={c.id}>{c.name}</span>)}
                  </div>
                </section>

                <section className="card">
                  <h2>Produits</h2>
                  <form onSubmit={submit((d) => post("/inventory/commands/products/create",
                      { ...d, price: Number(d.price), quantity: Number(d.quantity) }))}>
                    <input name="name" placeholder="Nom" required />
                    <input name="price" type="number" step="0.01" min="0" placeholder="Prix" required />
                    <input name="quantity" type="number" min="0" placeholder="Quantité" required />
                    <select name="categoryId" required>
                      <option value="">Catégorie</option>
                      {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                    </select>
                    <button>Ajouter</button>
                  </form>
                  <Table headers={["Nom", "Prix", "Stock", "État"]} empty={!products.length}>
                    {products.map((p) => (
                        <tr key={p.id}>
                          <td><b>{p.name}</b></td><td>{money(p.price)}</td><td>{p.quantity}</td>
                          <td><span className="badge">{p.state}</span></td>
                        </tr>
                    ))}
                  </Table>
                </section>
              </>
          )}

          {tab === "Commandes" && (
              <section className="card">
                <h2>Nouvelle commande</h2>
                <form onSubmit={submit((d) => {
                  const product = products.find((p) => p.id === d.productId);
                  return post("/order/commands/create", {
                    customerId: d.customerId,
                    deliveryAddress: d.deliveryAddress,
                    deliveryDate: d.deliveryDate,
                    lines: [{ productId: product.id, quantity: Number(d.quantity), unitPrice: product.price, discount: 0 }],
                  });
                })}>
                  <select name="customerId" required>
                    <option value="">Client</option>
                    {customers.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                  </select>
                  <select name="productId" required>
                    <option value="">Produit</option>
                    {products.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
                  </select>
                  <input name="quantity" type="number" min="1" placeholder="Quantité" required />
                  <input name="deliveryAddress" placeholder="Adresse de livraison" required />
                  <input name="deliveryDate" type="date" required />
                  <button>Commander</button>
                </form>
                <Table headers={["N°", "Client", "Date", "Adresse", "Total", "Statut", "Actions"]} empty={!orders.length}>
                  {orders.map((o) => (
                      <tr key={o.id}>
                        <td>#{o.id.slice(0, 8)}</td>
                        <td>{customers.find((c) => c.id === o.customerId)?.name || "—"}</td>
                        <td>{o.orderDate}</td>
                        <td>{o.deliveryAddress}</td>
                        <td><b>{money(orderTotal(o))}</b></td>
                        <td><span className={`badge ${o.status}`}>{STATUS[o.status] || o.status}</span></td>
                        <td className="actions">
                          {NEXT[o.status] && (
                              <button className="small" onClick={() => changeStatus(o.id, NEXT[o.status])}>{ACTION[o.status]}</button>
                          )}
                          {["CREATED", "ACTIVATED", "PREPARING"].includes(o.status) && (
                              <button className="small danger" onClick={() => changeStatus(o.id, "CANCELLED")}>Abandonner</button>
                          )}
                        </td>
                      </tr>
                  ))}
                </Table>
              </section>
          )}

          {tab === "Analytics" && (
              <section className="card">
                <h2>Commandes par fenêtre de 5 secondes</h2>
                <Table headers={["Début de la fenêtre", "Nombre", "Total"]} empty={!stats.length}>
                  {stats.map((s) => (
                      <tr key={s.windowStart}>
                        <td>{new Date(s.windowStart).toLocaleTimeString("fr-FR")}</td>
                        <td>{s.count}</td>
                        <td><b>{money(s.total)}</b></td>
                      </tr>
                  ))}
                </Table>
              </section>
          )}
        </main>
      </>
  );
}