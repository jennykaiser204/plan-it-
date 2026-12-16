const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/+$/, '')
const ereignisseUrl = `${apiBaseUrl}/api/v1/events`

export async function ereignisseLaden() {
  const response = await fetch(ereignisseUrl)
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  const daten = await response.json()
  if (!Array.isArray(daten)) throw new Error('Ungültige Veranstaltungsliste')
  return daten
}

// Neue Ereignisse bekommen ihre ID vom Backend, beim Bearbeiten bleibt sie gleich.
export async function ereignisSpeichern(daten, id) {
  const neu = id == null
  const response = await fetch(neu ? ereignisseUrl : `${ereignisseUrl}/${id}`, {
    method: neu ? 'POST' : 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(daten),
  })
  if (!response.ok) throw new Error(`HTTP ${response.status}`)
  const ereignis = await response.json()
  if (ereignis?.id == null || (!neu && ereignis.id !== id)) throw new Error('Ungültige Ereignis-ID')
  return ereignis
}
