// ============================================================
// ereignisse.js
// Die Verbindung zum Backend (und damit zur Datenbank auf Render).
// Alle Ereignisse haben dieselben Felder wie im Frontend:
//   typ, name, beschreibung, ganztaegig, beginn, ende, faelligAm,
//   status, wiederholung, erinnerung, raum, modul, lehrperson
// ============================================================

// Adresse des Backends:
//   auf Render      → wird beim Bauen automatisch gesetzt (VITE_API_BASE_URL in render.yaml)
//   npm run dev     → Standard: das Backend auf Render (und damit die Render-Datenbank).
//                     Wer ein lokales Backend will: Datei frontend/.env.development.local anlegen
//                     mit der Zeile  VITE_API_BASE_URL=http://localhost:8080
const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || 'https://plan-it-htw-backend.onrender.com').replace(/\/+$/, '')
const adresse = `${apiBaseUrl}/api/v1/events`

// Prüft die Antwort und liefert das JSON – oder wirft einen Fehler
async function antwortLesen(response) {
  if (!response.ok) throw new Error(`Backend antwortet mit HTTP ${response.status}`)
  return response.json()
}

// Alle Ereignisse laden (GET)
export async function ereignisseLaden() {
  const daten = await antwortLesen(await fetch(adresse))
  if (!Array.isArray(daten)) throw new Error('Das Backend hat keine Liste geschickt')
  return daten
}

// Neues Ereignis speichern (POST) – Antwort: das gespeicherte Ereignis mit seiner neuen id
export async function ereignisAnlegen(ereignis) {
  return antwortLesen(await fetch(adresse, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(ereignis),
  }))
}

// Bestehendes Ereignis ändern (PUT)
export async function ereignisAktualisieren(id, ereignis) {
  return antwortLesen(await fetch(`${adresse}/${id}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(ereignis),
  }))
}
