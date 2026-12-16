<script setup>
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { datumAlsText } from '../utils/kalender.js'

const props = defineProps({
  vorlage: { type: Object, default: null },
  startDatum: { type: String, default: null },
  speichert: { type: Boolean, default: false },
  serverFehler: { type: String, default: '' },
})

const emit = defineEmits(['speichern', 'schliessen'])

const istBearbeiten = props.vorlage !== null

const jetzt = new Date()
const startTag = props.startDatum ?? datumAlsText(jetzt)
const startStunde = Math.min(jetzt.getHours() + 1, 22)
const alsUhrzeit = (stunde) => `${String(stunde).padStart(2, '0')}:00`

const teilen = (text) => (text ? text.split('T') : [])

const v = props.vorlage ?? {}
const [vBeginnDatum, vBeginnZeit] = teilen(v.beginn)
const [vEndeDatum, vEndeZeit] = teilen(v.ende)
const [vFaelligDatum, vFaelligZeit] = teilen(v.faelligAm)

const typ = ref(v.typ ?? 'termin')
const name = ref(v.name ?? '')
const beschreibung = ref(v.beschreibung ?? '')
const ganztaegig = ref(v.ganztaegig ?? false)
const modul = ref(v.modul ?? '')
const lehrperson = ref(v.lehrperson ?? '')
const beginnDatum = ref(vBeginnDatum ?? startTag)
const beginnZeit = ref(vBeginnZeit ?? alsUhrzeit(startStunde))
const endeDatum = ref(vEndeDatum ?? startTag)
const endeZeit = ref(vEndeZeit ?? alsUhrzeit(startStunde + 1))
const faelligDatum = ref(vFaelligDatum ?? startTag)
const faelligZeit = ref(vFaelligZeit ?? '23:59')
const wiederholung = ref(v.wiederholung ?? 'nie')
const status = ref(v.status ?? 'offen')
const erinnerung = ref(v.erinnerung ?? 'keine')
const raum = ref(v.raum ?? '')
const fehler = ref('')

const istTermin = computed(() => typ.value === 'termin')
const istDeadline = computed(() => typ.value === 'deadline')
const hatZeitraum = computed(() => typ.value !== 'deadline')                                // Termin, Klausur, Veranstaltung
const hatModul = computed(() => typ.value !== 'termin')                                     // Deadline, Klausur, Veranstaltung
const hatRaum = computed(() => typ.value !== 'deadline')                                    // Termin, Klausur, Veranstaltung
const hatWiederholung = computed(() => typ.value === 'termin' || typ.value === 'veranstaltung')
const zeigeUhrzeit = computed(() => !(istTermin.value && ganztaegig.value))                 // bei "Ganztägig" keine Uhrzeiten

watch(beginnDatum, (neuerBeginn) => {
  if (endeDatum.value < neuerBeginn) endeDatum.value = neuerBeginn
})

watch([typ, name, beginnDatum, beginnZeit, endeDatum, endeZeit, faelligDatum, faelligZeit, ganztaegig], () => {
  fehler.value = ''
})

function pruefen() {
  if (name.value.trim() === '') return 'Bitte gib einen Namen ein.'

  if (istDeadline.value) {
    if (!faelligDatum.value || !faelligZeit.value) return 'Bitte gib an, wann die Deadline fällig ist.'
    return ''
  }

  if (!beginnDatum.value || !endeDatum.value) return 'Bitte gib Beginn und Ende an.'

  if (zeigeUhrzeit.value) {
    if (!beginnZeit.value || !endeZeit.value) return 'Bitte gib die Uhrzeiten an.'
    // Texte wie "2026-12-10T10:00" kann man direkt vergleichen
    if (`${endeDatum.value}T${endeZeit.value}` <= `${beginnDatum.value}T${beginnZeit.value}`) {
      return 'Das Ende muss nach dem Beginn liegen.'
    }
  } else if (endeDatum.value < beginnDatum.value) {
    return 'Das Enddatum darf nicht vor dem Beginn liegen.'
  }

  return ''
}

function speichern() {
  fehler.value = pruefen()
  if (fehler.value) return

  const mitUhrzeit = (datum, zeit) => (zeigeUhrzeit.value ? `${datum}T${zeit}` : `${datum}T00:00`)

  const ereignis = {
    typ: typ.value,
    name: name.value.trim(),
    beschreibung: beschreibung.value.trim(),
    ganztaegig: istTermin.value && ganztaegig.value,
    beginn: hatZeitraum.value ? mitUhrzeit(beginnDatum.value, beginnZeit.value) : null,
    ende: hatZeitraum.value ? mitUhrzeit(endeDatum.value, endeZeit.value) : null,
    faelligAm: istDeadline.value ? `${faelligDatum.value}T${faelligZeit.value}` : null,
    status: istDeadline.value ? status.value : null,
    wiederholung: hatWiederholung.value ? wiederholung.value : 'nie',
    erinnerung: erinnerung.value,               // wird vorerst nur gespeichert
    raum: hatRaum.value ? raum.value.trim() : null,
    modul: hatModul.value ? modul.value.trim() : null,
    lehrperson: hatModul.value ? lehrperson.value.trim() : null,
  }

  emit('speichern', ereignis)
}

const nameFeld = ref(null)
function tasteGedrueckt(event) {
  if (event.key === 'Escape') emit('schliessen')
}
onMounted(() => {
  nameFeld.value?.focus()
  window.addEventListener('keydown', tasteGedrueckt)
})
onUnmounted(() => window.removeEventListener('keydown', tasteGedrueckt))
</script>

<template>
  <!-- Abgedunkelter Hintergrund über der ganzen Seite (Klick daneben = schließen) -->
  <div class="formular-hintergrund" @click.self="emit('schliessen')">

    <!-- Das weiße Fenster -->
    <div class="formular" role="dialog" aria-labelledby="formular-titel">

      <!-- ===== Kopf: Titel + Schließen ===== -->
      <div class="formular-kopf">
        <h2 id="formular-titel" class="formular-titel">{{ istBearbeiten ? 'Ereignis bearbeiten' : 'Neues Ereignis' }}</h2>
        <button class="schliessen-button" aria-label="Schließen" @click="emit('schliessen')">×</button>
      </div>


      <!-- ===== Für ALLE Typen ===== -->

      <label class="feld">
        <span class="feld-label">Typ</span>
        <select v-model="typ" class="eingabe typ-dropdown">
          <option value="termin">Termin</option>
          <option value="deadline">Deadline</option>
          <option value="klausur">Klausur</option>
          <option value="veranstaltung">Veranstaltung</option>
        </select>
      </label>

      <label class="feld">
        <span class="feld-label">Name</span>
        <input ref="nameFeld" v-model="name" class="eingabe" type="text" placeholder="z. B. Lerngruppe Statistik">
      </label>

      <label class="feld">
        <span class="feld-label">Beschreibung</span>
        <textarea v-model="beschreibung" class="eingabe" placeholder="Optional"></textarea>
      </label>

      <hr class="trennlinie">


      <!-- ===== Nur TERMIN: Ganztägig ===== -->
      <div v-if="istTermin" class="schalter-zeile">
        <span>Ganztägig</span>
        <label class="schalter">
          <input v-model="ganztaegig" type="checkbox">
          <span class="schalter-regler"></span>
        </label>
      </div>


      <!-- ===== DEADLINE, KLAUSUR, VERANSTALTUNG: Modul ===== -->
      <div v-if="hatModul" class="feld-reihe">
        <label class="feld">
          <span class="feld-label">Modul</span>
          <input v-model="modul" class="eingabe" type="text" placeholder="z. B. Webtechnologien">
        </label>
        <label class="feld">
          <span class="feld-label">Lehrperson</span>
          <input v-model="lehrperson" class="eingabe" type="text" placeholder="z. B. Arif Widder">
        </label>
      </div>


      <!-- ===== TERMIN, KLAUSUR, VERANSTALTUNG: Beginn + Ende ===== -->
      <template v-if="hatZeitraum">
        <div class="feld-reihe">
          <label class="feld">
            <span class="feld-label">Beginn</span>
            <input v-model="beginnDatum" class="eingabe" type="date">
          </label>
          <label v-if="zeigeUhrzeit" class="feld">
            <span class="feld-label">&nbsp;</span>
            <input v-model="beginnZeit" class="eingabe" type="time">
          </label>
        </div>

        <div class="feld-reihe">
          <label class="feld">
            <span class="feld-label">Ende</span>
            <input v-model="endeDatum" class="eingabe" type="date" :min="beginnDatum">
          </label>
          <label v-if="zeigeUhrzeit" class="feld">
            <span class="feld-label">&nbsp;</span>
            <input v-model="endeZeit" class="eingabe" type="time">
          </label>
        </div>
      </template>


      <!-- ===== Nur DEADLINE: Fällig am ===== -->
      <div v-if="istDeadline" class="feld-reihe">
        <label class="feld">
          <span class="feld-label">Fällig am</span>
          <input v-model="faelligDatum" class="eingabe" type="date">
        </label>
        <label class="feld">
          <span class="feld-label">&nbsp;</span>
          <input v-model="faelligZeit" class="eingabe" type="time">
        </label>
      </div>


      <!-- ===== Wiederholung (TERMIN, VERANSTALTUNG) / Status (DEADLINE) + Erinnerung (ALLE) ===== -->
      <div class="feld-reihe">
        <label v-if="hatWiederholung" class="feld">
          <span class="feld-label">Wiederholung</span>
          <select v-model="wiederholung" class="eingabe">
            <option value="nie">Nie</option>
            <option value="taeglich">Täglich</option>
            <option value="woechentlich">Wöchentlich</option>
            <option value="zweiwoechentlich">Alle 2 Wochen</option>
            <option value="monatlich">Monatlich</option>
          </select>
        </label>

        <label v-if="istDeadline" class="feld">
          <span class="feld-label">Status</span>
          <select v-model="status" class="eingabe">
            <option value="offen">Offen</option>
            <option value="in-arbeit">In Arbeit</option>
            <option value="erledigt">Erledigt</option>
          </select>
        </label>

        <label class="feld">
          <span class="feld-label">Erinnerung</span>
          <select v-model="erinnerung" class="eingabe">
            <option value="keine">Keine</option>
            <option value="5min">5 Min. vorher</option>
            <option value="15min">15 Min. vorher</option>
            <option value="30min">30 Min. vorher</option>
            <option value="1std">1 Std. vorher</option>
            <option value="1tag">1 Tag vorher</option>
            <option value="1woche">1 Woche vorher</option>
          </select>
        </label>
      </div>


      <!-- ===== TERMIN, KLAUSUR, VERANSTALTUNG: Raum/Ort ===== -->
      <label v-if="hatRaum" class="feld">
        <span class="feld-label">Raum/Ort</span>
        <input v-model="raum" class="eingabe" type="text" placeholder="z. B. A 029">
      </label>


      <!-- ===== Fehlermeldung: nur sichtbar, wenn "fehler" einen Text enthält ===== -->
      <p v-if="fehler || serverFehler" class="fehler" role="alert">{{ fehler || serverFehler }}</p>


      <!-- ===== Fuß: Buttons ===== -->
      <div class="formular-fuss">
        <button class="button-abbrechen" @click="emit('schliessen')">Abbrechen</button>
        <button class="button-hinzufuegen" :disabled="speichert" @click="speichern">
          {{ speichert ? 'Speichert …' : istBearbeiten ? 'Speichern' : 'Hinzufügen' }}
        </button>
      </div>

    </div>
  </div>
</template>

<style scoped src="./EreignisFormular.css"></style>
