import { useState, useEffect } from 'react';
import './App.css';

const GATEWAY_URL = 'http://localhost:8888';

export default function App() {
  const [tab, setTab] = useState('beneficiaries');
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [transfers, setTransfers] = useState([]);
  const [message, setMessage] = useState('');

  // Formulaires
  const [bForm, setBForm] = useState({ prenom: '', nom: '', rib: '', type: 'PHYSIQUE' });
  const [tForm, setTForm] = useState({ beneficiaryId: '', sourceAccountRib: '', amount: '', description: '' });

  // ChatBot
  const [question, setQuestion] = useState('');
  const [messages, setMessages] = useState([
    { sender: 'bot', text: 'Bonjour ! Posez-moi une question sur les bénéficiaires ou les virements.' }
  ]);
  const [loadingChat, setLoadingChat] = useState(false);

  const loadData = async () => {
    try {
      const [bRes, tRes] = await Promise.all([
        fetch(`${GATEWAY_URL}/BENEFICIARY-SERVICE/queries/beneficiaries`),
        fetch(`${GATEWAY_URL}/TRANSFER-SERVICE/queries/transfers`)
      ]);
      if (bRes.ok) setBeneficiaries(await bRes.json());
      if (tRes.ok) setTransfers(await tRes.json());
    } catch (err) {
      console.error('Erreur chargement Gateway:', err);
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleAddBeneficiary = async (e) => {
    e.preventDefault();
    setMessage('');
    const res = await fetch(`${GATEWAY_URL}/BENEFICIARY-SERVICE/commands/beneficiaries/create`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(bForm)
    });
    if (res.ok) {
      setMessage('Bénéficiaire ajouté avec succès !');
      setBForm({ prenom: '', nom: '', rib: '', type: 'PHYSIQUE' });
      setTimeout(loadData, 500);
    } else {
      setMessage(`Erreur (${res.status}) : vérifiez que le RIB contient exactement 24 chiffres.`);
    }
  };

  const handleAddTransfer = async (e) => {
    e.preventDefault();
    setMessage('');
    const payload = { ...tForm, amount: parseFloat(tForm.amount) };
    const res = await fetch(`${GATEWAY_URL}/TRANSFER-SERVICE/commands/transfers/create`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    });
    if (res.ok) {
      setMessage('Commande de virement envoyée !');
      setTForm({ beneficiaryId: '', sourceAccountRib: '', amount: '', description: '' });
      setTimeout(loadData, 500);
    } else {
      setMessage(`Erreur lors du virement (${res.status}).`);
    }
  };

  const handleAskBot = async (e) => {
    e.preventDefault();
    if (!question.trim()) return;
    const userQ = question;
    setMessages((prev) => [...prev, { sender: 'user', text: userQ }]);
    setQuestion('');
    setLoadingChat(true);

    try {
      const res = await fetch(`${GATEWAY_URL}/CHAT-BOT-SERVICE/chat?question=${encodeURIComponent(userQ)}`);
      const answer = await res.text();
      setMessages((prev) => [...prev, { sender: 'bot', text: answer }]);
    } catch {
      setMessages((prev) => [...prev, { sender: 'bot', text: 'Erreur de communication avec chat-bot-service.' }]);
    } finally {
      setLoadingChat(false);
    }
  };

  return (
      <div>
        <nav className="navbar">
          <h1>ENSET Banking — CQRS & AI MCP</h1>
          <div className="tabs">
            <button className={tab === 'beneficiaries' ? 'active' : ''} onClick={() => setTab('beneficiaries')}>Bénéficiaires</button>
            <button className={tab === 'transfers' ? 'active' : ''} onClick={() => setTab('transfers')}>Virements</button>
            <button className={tab === 'chatbot' ? 'active' : ''} onClick={() => setTab('chatbot')}>Assistant IA (MCP)</button>
          </div>
        </nav>

        <div className="container">
          {message && <div className="alert">{message}</div>}

          {tab === 'beneficiaries' && (
              <div className="grid">
                <div className="card">
                  <h2>Nouveau Bénéficiaire</h2>
                  <form onSubmit={handleAddBeneficiary}>
                    <input placeholder="Prénom" value={bForm.prenom} onChange={(e) => setBForm({ ...bForm, prenom: e.target.value })} required />
                    <input placeholder="Nom" value={bForm.nom} onChange={(e) => setBForm({ ...bForm, nom: e.target.value })} required />
                    <input placeholder="RIB (24 chiffres)" maxLength={24} value={bForm.rib} onChange={(e) => setBForm({ ...bForm, rib: e.target.value })} required />
                    <select value={bForm.type} onChange={(e) => setBForm({ ...bForm, type: e.target.value })}>
                      <option value="PHYSIQUE">PHYSIQUE</option>
                      <option value="MORALE">MORALE</option>
                    </select>
                    <button type="submit" className="primary">Enregistrer</button>
                  </form>
                </div>

                <div className="card">
                  <h2>Liste des Bénéficiaires ({beneficiaries.length})</h2>
                  <table>
                    <thead>
                    <tr><th>ID</th><th>Nom complet</th><th>RIB</th><th>Type</th></tr>
                    </thead>
                    <tbody>
                    {beneficiaries.map((b) => (
                        <tr key={b.id}>
                          <td>{b.id?.slice(0, 8)}...</td>
                          <td>{b.prenom} {b.nom}</td>
                          <td>{b.rib}</td>
                          <td>{b.type}</td>
                        </tr>
                    ))}
                    </tbody>
                  </table>
                </div>
              </div>
          )}

          {tab === 'transfers' && (
              <div className="grid">
                <div className="card">
                  <h2>Initier un Virement</h2>
                  <form onSubmit={handleAddTransfer}>
                    <select value={tForm.beneficiaryId} onChange={(e) => setTForm({ ...tForm, beneficiaryId: e.target.value })} required>
                      <option value="">-- Choisir un bénéficiaire --</option>
                      {beneficiaries.map((b) => (
                          <option key={b.id} value={b.id}>{b.prenom} {b.nom} ({b.rib?.slice(0, 6)}...)</option>
                      ))}
                    </select>
                    <input placeholder="RIB Source (24 chiffres)" maxLength={24} value={tForm.sourceAccountRib} onChange={(e) => setTForm({ ...tForm, sourceAccountRib: e.target.value })} required />
                    <input type="number" step="0.01" placeholder="Montant (DH)" value={tForm.amount} onChange={(e) => setTForm({ ...tForm, amount: e.target.value })} required />
                    <input placeholder="Motif du virement" value={tForm.description} onChange={(e) => setTForm({ ...tForm, description: e.target.value })} required />
                    <button type="submit" className="primary">Exécuter le virement</button>
                  </form>
                </div>

                <div className="card">
                  <h2>Historique des Virements ({transfers.length})</h2>
                  <table>
                    <thead>
                    <tr><th>ID</th><th>Bénéficiaire</th><th>Montant</th><th>Motif</th><th>Statut</th></tr>
                    </thead>
                    <tbody>
                    {transfers.map((t) => (
                        <tr key={t.id}>
                          <td>{t.id?.slice(0, 8)}...</td>
                          <td>{t.beneficiaryId?.slice(0, 8)}...</td>
                          <td><strong>{t.amount} DH</strong></td>
                          <td>{t.description}</td>
                          <td><span className={`badge ${t.status}`}>{t.status}</span></td>
                        </tr>
                    ))}
                    </tbody>
                  </table>
                </div>
              </div>
          )}

          {tab === 'chatbot' && (
              <div className="card">
                <h2>Assistant Bancaire IA (Spring AI + MCP)</h2>
                <div className="chat-box">
                  {messages.map((m, idx) => (
                      <div key={idx} className={`msg ${m.sender}`}>{m.text}</div>
                  ))}
                  {loadingChat && <div className="msg bot">Analyse des données bancaires en cours...</div>}
                </div>
                <form className="chat-input" onSubmit={handleAskBot}>
                  <input placeholder="Ex: Quels sont les virements exécutés et leur montant total ?" value={question} onChange={(e) => setQuestion(e.target.value)} />
                  <button type="submit" className="primary" disabled={loadingChat}>Envoyer</button>
                </form>
              </div>
          )}
        </div>
      </div>
  );
}