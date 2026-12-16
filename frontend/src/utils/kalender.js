export const WOCHENTAGE = ['Montag', 'Dienstag', 'Mittwoch', 'Donnerstag', 'Freitag', 'Samstag', 'Sonntag']

export function datumAlsText(datum) {
  return `${datum.getFullYear()}-${String(datum.getMonth() + 1).padStart(2, '0')}-${String(datum.getDate()).padStart(2, '0')}`
}

export function plusTage(datum, anzahl) {
  const ergebnis = new Date(datum) //macht Kopie, sonst aenderung des Originals
  ergebnis.setDate(ergebnis.getDate() + anzahl)
  return ergebnis
}

export function startDerWoche(datum) {
  const montag = plusTage(datum, -((datum.getDay() + 6) % 7))
  montag.setHours(0, 0, 0, 0)
  return montag
}

export function gleicherTag(a, b) {
  return datumAlsText(a) === datumAlsText(b)
}

export function zeitAlsText(wert) {
  if (!wert) return ''
  return new Date(wert).toLocaleString('de-DE', { dateStyle: 'medium', timeStyle: 'short' })
}

export function ereignisTyp(ereignis) {
  if (ereignis.deadline) return 'deadline'
  if (/klausur|prüfung/i.test(ereignis.title || '')) return 'klausur'
  return 'veranstaltung'
}

export function ereignisseAm(ereignisse, datum) {
  const tagStart = new Date(datum)
  tagStart.setHours(0, 0, 0, 0)
  const tagEnde = plusTage(tagStart, 1)
  const ganztaegig = []
  const zeitlich = []

  for (const ereignis of ereignisse) {
    if (ereignis.deadline) {
      const frist = new Date(ereignis.deadline) // Änderung
      const ende = frist.getHours() * 60 + frist.getMinutes() // Änderung: Frist in Minuten seit Mitternacht
      if (gleicherTag(frist, datum)) zeitlich.push({ ereignis, start: Math.max(0, ende - 30), ende, spalte: 0, spalten: 1 }) // Änderung
      continue
    }
    if (!ereignis.start || !ereignis.end) continue
    const start = new Date(ereignis.start)
    const ende = new Date(ereignis.end)
    if (!(start < tagEnde && ende > tagStart && ende > start)) continue
    zeitlich.push({
      ereignis,
      start: start < tagStart ? 0 : start.getHours() * 60 + start.getMinutes(),
      ende: ende >= tagEnde ? 1440 : ende.getHours() * 60 + ende.getMinutes(),
      spalte: 0,
      spalten: 1,
    })
  }

  zeitlich.sort((a, b) => a.start - b.start || a.ende - b.ende)
  let gruppe = []
  let spaltenEnden = []
  let gruppenEnde = 0
  for (const eintrag of zeitlich) {
    if (eintrag.start >= gruppenEnde) {
      for (const vorheriger of gruppe) vorheriger.spalten = spaltenEnden.length
      gruppe = []
      spaltenEnden = []
    }
    let spalte = spaltenEnden.findIndex((ende) => ende <= eintrag.start)
    if (spalte === -1) spalte = spaltenEnden.length
    spaltenEnden[spalte] = eintrag.ende
    eintrag.spalte = spalte
    gruppe.push(eintrag)
    gruppenEnde = Math.max(...spaltenEnden)
  }
  for (const eintrag of gruppe) eintrag.spalten = spaltenEnden.length
  return { ganztaegig, zeitlich }
}
