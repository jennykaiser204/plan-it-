<script setup>
import { computed } from 'vue'
import { gleicherTag, textAlsDatum, uhrzeitAlsText } from '../utils/kalender.js'

const props = defineProps({
  ereignis: { type: Object, required: true },
})

const emit = defineEmits(['schliessen', 'bearbeiten'])

const TYPEN = { termin: 'Termin', deadline: 'Deadline', klausur: 'Klausur', veranstaltung: 'Veranstaltung' }
const WIEDERHOLUNGEN = { nie: 'Nie', taeglich: 'Täglich', woechentlich: 'Wöchentlich', zweiwoechentlich: 'Alle 2 Wochen', monatlich: 'Monatlich' }
const ERINNERUNGEN = { keine: 'Keine', '5min': '5 Min. vorher', '15min': '15 Min. vorher', '30min': '30 Min. vorher', '1std': '1 Std. vorher', '1tag': '1 Tag vorher', '1woche': '1 Woche vorher' }
const STATUS = { offen: 'Offen', 'in-arbeit': 'In Arbeit', erledigt: 'Erledigt' }

const langesDatum = (datum) =>
  datum.toLocaleDateString('de-DE', { weekday: 'long', day: 'numeric', month: 'long', year: 'numeric' })

const zeitangabe = computed(() => {
  const e = props.ereignis

  if (e.typ === 'deadline') {
    const faellig = textAlsDatum(e.faelligAm)
    return { zeile1: langesDatum(faellig), zeile2: `fällig um ${uhrzeitAlsText(faellig)} Uhr` }
  }

  const beginn = textAlsDatum(e.beginn)
  const ende = textAlsDatum(e.ende)

  if (e.ganztaegig) {
    if (gleicherTag(beginn, ende)) return { zeile1: langesDatum(beginn), zeile2: 'ganztägig' }
    return { zeile1: `${langesDatum(beginn)} bis`, zeile2: `${langesDatum(ende)} (ganztägig)` }
  }

  if (gleicherTag(beginn, ende)) {
    return { zeile1: langesDatum(beginn), zeile2: `${uhrzeitAlsText(beginn)} – ${uhrzeitAlsText(ende)} Uhr` }
  }
  return {
    zeile1: `${langesDatum(beginn)}, ${uhrzeitAlsText(beginn)} Uhr bis`,
    zeile2: `${langesDatum(ende)}, ${uhrzeitAlsText(ende)} Uhr`,
  }
})

const infos = computed(() => {
  const e = props.ereignis
  const liste = []
  if (e.modul) liste.push({ name: 'Modul', wert: e.modul })
  if (e.lehrperson) liste.push({ name: 'Lehrperson', wert: e.lehrperson })
  if (e.raum) liste.push({ name: 'Raum/Ort', wert: e.raum })
  if (e.wiederholung && e.typ !== 'deadline' && e.typ !== 'klausur') {
    liste.push({ name: 'Wiederholung', wert: WIEDERHOLUNGEN[e.wiederholung] })
  }
  liste.push({ name: 'Erinnerung', wert: ERINNERUNGEN[e.erinnerung] })
  return liste
})
</script>

<template>
  <aside class="details" :class="'typ-' + ereignis.typ" aria-label="Details zum Ereignis">

    <!-- Kopf: Typ + Schließen -->
    <div class="details-kopf">
      <span class="typ-abzeichen">{{ TYPEN[ereignis.typ] }}</span>
      <button class="schliessen-button" aria-label="Details schließen" @click="emit('schliessen')">×</button>
    </div>

    <!-- Name + Zeit -->
    <div class="details-titelbereich">
      <h2 class="details-name">{{ ereignis.name }}</h2>
      <p class="details-zeit">{{ zeitangabe.zeile1 }}</p>
      <p class="details-zeit-zweitzeile">{{ zeitangabe.zeile2 }}</p>
    </div>

    <!-- Infoliste -->
    <dl class="details-liste">
      <template v-for="info in infos" :key="info.name">
        <dt>{{ info.name }}</dt>
        <dd>{{ info.wert }}</dd>
      </template>

      <!-- Status nur bei Deadlines, als farbiges Schild -->
      <template v-if="ereignis.typ === 'deadline'">
        <dt>Status</dt>
        <dd><span class="status" :class="'status-' + ereignis.status">{{ STATUS[ereignis.status] }}</span></dd>
      </template>
    </dl>

    <!-- Beschreibung (nur wenn vorhanden) -->
    <template v-if="ereignis.beschreibung">
      <h3 class="details-ueberschrift">Beschreibung</h3>
      <p class="details-beschreibung">{{ ereignis.beschreibung }}</p>
    </template>

    <button class="bearbeiten-button" @click="emit('bearbeiten')">Bearbeiten</button>

  </aside>
</template>

<style scoped src="./EreignisDetails.css"></style>
