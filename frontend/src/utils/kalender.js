// ============================================================
// kalender.js
// Hilfsfunktionen rund um Datum, Uhrzeit und Ereignisse.
// Werden von DayView, WeekView, EreignisBlock und dem Formular benutzt.
// ============================================================

export const WOCHENTAGE = ['Montag', 'Dienstag', 'Mittwoch', 'Donnerstag', 'Freitag', 'Samstag', 'Sonntag']

// Höhe einer Stunde im Kalender – muss zu .stunde / .stundenzeile im CSS passen
export const STUNDEN_HOEHE = 60


// ------------------------------------------------------------
// Umwandeln zwischen Text und Datum
// ------------------------------------------------------------

// Macht aus einem Date den Text "2026-12-10" (so wollen ihn <input type="date"> und das Backend)
export function datumAlsText(datum) {
  const zweistellig = (zahl) => String(zahl).padStart(2, '0')
  return `${datum.getFullYear()}-${zweistellig(datum.getMonth() + 1)}-${zweistellig(datum.getDate())}`
}

// Macht aus "2026-12-10" oder "2026-12-10T09:45" ein Date (in deutscher Ortszeit)
export function textAlsDatum(text) {
  const [datumTeil, zeitTeil = '00:00'] = text.split('T')
  const [jahr, monat, tag] = datumTeil.split('-').map(Number)
  const [stunde, minute] = zeitTeil.split(':').map(Number)
  return new Date(jahr, monat - 1, tag, stunde, minute)
}

// Schreibt die Uhrzeit eines Date als "09:45"
export function uhrzeitAlsText(datum) {
  return datum.toLocaleTimeString('de-DE', { hour: '2-digit', minute: '2-digit' })
}

// "2026-12-14T09:45" → "14.12.2026, 09:45" (für die Liste rechts)
export function zeitAlsText(text) {
  if (!text) return ''
  return textAlsDatum(text).toLocaleString('de-DE', { dateStyle: 'medium', timeStyle: 'short' })
}


// ------------------------------------------------------------
// Rechnen mit Tagen
// ------------------------------------------------------------

// Gleiches Datum, aber 0:00 Uhr
export function tagesBeginn(datum) {
  return new Date(datum.getFullYear(), datum.getMonth(), datum.getDate())
}

export function plusTage(datum, anzahl) {
  const neu = new Date(datum)
  neu.setDate(neu.getDate() + anzahl)
  return neu
}

// Montag der Woche, in der "datum" liegt
export function startDerWoche(datum) {
  const wochentag = (datum.getDay() + 6) % 7   // JavaScript: So = 0 … Sa = 6  →  hier: Mo = 0 … So = 6
  return plusTage(tagesBeginn(datum), -wochentag)
}

export function gleicherTag(a, b) {
  return a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate()
}

// Wie viele ganze Tage liegen zwischen a und b?
function tageZwischen(a, b) {
  return Math.round((tagesBeginn(b) - tagesBeginn(a)) / (24 * 60 * 60 * 1000))
}

// Minuten seit Mitternacht, z. B. 09:45 → 585
function minutenAmTag(datum) {
  return datum.getHours() * 60 + datum.getMinutes()
}


// ------------------------------------------------------------
// Ereignisse
// ------------------------------------------------------------

// Wann beginnt ein Ereignis? Bei einer Deadline ist das der Fälligkeitszeitpunkt.
function beginnVon(ereignis) {
  return textAlsDatum(ereignis.typ === 'deadline' ? ereignis.faelligAm : ereignis.beginn)
}

// Findet ein Ereignis an diesem Tag statt? Beachtet auch die Wiederholung.
function beginntAm(ereignis, tag) {
  const ersterTag = tagesBeginn(beginnVon(ereignis))
  const abstand = tageZwischen(ersterTag, tag)

  if (abstand < 0) return false            // Tag liegt vor dem ersten Termin
  if (abstand === 0) return true           // genau der erste Tag

  switch (ereignis.wiederholung) {
    case 'taeglich':         return true
    case 'woechentlich':     return abstand % 7 === 0
    case 'zweiwoechentlich': return abstand % 14 === 0
    case 'monatlich':        return tag.getDate() === ersterTag.getDate()
    default:                 return false  // 'nie' oder keine Wiederholung
  }
}

// Liefert alle Ereignisse eines Tages, aufgeteilt in
//   ganztaegig: Liste von Ereignissen (oben in der "Ganztägig"-Zeile)
//   zeitlich:   Liste von { ereignis, start, ende, spalte, spalten } (im Stundenraster)
export function ereignisseAm(alleEreignisse, tag) {
  const ganztaegig = []
  const zeitlich = []

  for (const ereignis of alleEreignisse) {

    // --- Ganztägige Termine: können über mehrere Tage gehen ---
    if (ereignis.ganztaegig) {
      const dauerInTagen = tageZwischen(textAlsDatum(ereignis.beginn), textAlsDatum(ereignis.ende))
      for (let rueckwaerts = 0; rueckwaerts <= dauerInTagen; rueckwaerts++) {
        if (beginntAm(ereignis, plusTage(tag, -rueckwaerts))) {
          ganztaegig.push(ereignis)
          break
        }
      }
      continue
    }

    // --- Alles mit Uhrzeit ---
    if (!beginntAm(ereignis, tag)) continue

    const beginn = beginnVon(ereignis)
    const start = minutenAmTag(beginn)
    let ende
    if (ereignis.typ === 'deadline') {
      ende = start + 30                              // eine Deadline ist ein Zeitpunkt → kleiner Block
    } else {
      const dauer = (textAlsDatum(ereignis.ende) - beginn) / 60000
      ende = Math.min(start + dauer, 24 * 60)        // nicht über Mitternacht hinaus zeichnen
    }
    zeitlich.push({ ereignis, start, ende, spalte: 0, spalten: 1 })
  }

  verteileUeberschneidungen(zeitlich)
  return { ganztaegig, zeitlich }
}

// Ereignisse, die sich zeitlich überschneiden, werden nebeneinander gestellt
// (wie im Apple Kalender), statt übereinander zu liegen.
function verteileUeberschneidungen(eintraege) {
  eintraege.sort((a, b) => a.start - b.start)

  let gruppe = []
  let gruppenEnde = -1

  const gruppeAbschliessen = () => {
    const spaltenEnden = []                          // wann ist jede Spalte wieder frei?
    for (const eintrag of gruppe) {
      let spalte = spaltenEnden.findIndex((ende) => ende <= eintrag.start)
      if (spalte === -1) spalte = spaltenEnden.length // keine frei → neue Spalte
      spaltenEnden[spalte] = eintrag.ende
      eintrag.spalte = spalte
    }
    for (const eintrag of gruppe) eintrag.spalten = spaltenEnden.length
    gruppe = []
  }

  for (const eintrag of eintraege) {
    if (gruppe.length && eintrag.start >= gruppenEnde) gruppeAbschliessen()
    gruppe.push(eintrag)
    gruppenEnde = Math.max(gruppenEnde, eintrag.ende)
  }
  if (gruppe.length) gruppeAbschliessen()
}
