<script setup>
import { computed, onMounted, ref } from 'vue'
import EventList from './components/EventList.vue'
import DayView from './components/DayView.vue'
import WeekView from './components/WeekView.vue'
import EreignisFormular from './components/EreignisFormular.vue'
import EreignisDetails from './components/EreignisDetails.vue'
import { datumAlsText, plusTage } from './utils/kalender.js'
import { ereignisAktualisieren, ereignisAnlegen, ereignisseLaden } from './api/ereignisse.js'

const ansicht = ref('woche')

// Welcher Tag wird angezeigt? Die Tagesansicht zeigt genau diesen Tag,
// die Wochenansicht die Woche, in der er liegt. Start: heute
const angezeigterTag = ref(new Date())

// ‹ oder › geklickt: um so viele Tage weiterspringen (Tag: ±1, Woche: ±7)
function blaettern(anzahlTage) {
  angezeigterTag.value = plusTage(angezeigterTag.value, anzahlTage)
}

// Kalender und Liste verwenden dieselben Ereignisse aus der Datenbank (über das Backend).
const ereignisse = ref([])
const loading = ref(true)
const loadFailed = ref(false)

async function allesLaden() {
  loading.value = true
  loadFailed.value = false
  try {
    ereignisse.value = await ereignisseLaden()
  } catch {
    loadFailed.value = true
  } finally {
    loading.value = false
  }
}

onMounted(allesLaden)

// Ist das Formular gerade offen?
const formularOffen = ref(false)

// Welches Ereignis wird im Formular gerade bearbeitet? (null = neues Ereignis)
const inBearbeitung = ref(null)

// Welches Ereignis ist im Kalender angeklickt? (nur die Nummer, null = keins)
const ausgewaehltId = ref(null)

// Das angeklickte Ereignis selbst – computed, damit nach dem Bearbeiten
// automatisch die neue Version angezeigt wird
const ausgewaehltesEreignis = computed(() =>
  ereignisse.value.find((ereignis) => ereignis.id === ausgewaehltId.value) ?? null,
)

// Wird gerade gespeichert? Und falls das Speichern schiefging: die Fehlermeldung
const speichert = ref(false)
const speicherFehler = ref('')

// + geklickt: leeres Formular öffnen
function neuesEreignis() {
  if (loading.value || loadFailed.value) return
  inBearbeitung.value = null
  speicherFehler.value = ''
  formularOffen.value = true
}

// In den Details auf "Bearbeiten" geklickt: Formular mit diesem Ereignis öffnen
function ereignisBearbeiten() {
  inBearbeitung.value = ausgewaehltesEreignis.value
  speicherFehler.value = ''
  formularOffen.value = true
}

// Im Formular auf "Hinzufügen" bzw. "Speichern" geklickt: in der Datenbank speichern
async function ereignisSpeichern(daten) {
  speichert.value = true
  speicherFehler.value = ''
  try {
    if (inBearbeitung.value) {
      // Bearbeiten (PUT): die Antwort des Backends ersetzt das alte Ereignis an derselben Stelle
      const id = inBearbeitung.value.id
      const gespeichert = await ereignisAktualisieren(id, daten)
      const stelle = ereignisse.value.findIndex((ereignis) => ereignis.id === id)
      ereignisse.value[stelle] = gespeichert
    } else {
      // Neu (POST): das Backend vergibt die id, das gespeicherte Ereignis kommt in die Liste
      const gespeichert = await ereignisAnlegen(daten)
      ereignisse.value.push(gespeichert)
    }
    formularOffen.value = false
    inBearbeitung.value = null
  } catch {
    // Formular bleibt offen, damit nichts verloren geht
    speicherFehler.value = 'Speichern hat nicht geklappt. Ist das Backend erreichbar? Bitte nochmal versuchen.'
  } finally {
    speichert.value = false
  }
}
</script>

<template>
  <main class="planer">
    <section class="kalenderbereich" :aria-label="ansicht === 'tag' ? 'Tagesansicht' : 'Wochenansicht'">
      <DayView
        v-if="ansicht === 'tag'"
        class="kalender"
        :ereignisse="ereignisse"
        :ausgewaehlt-id="ausgewaehltId"
        :angezeigter-tag="angezeigterTag"
        @blaettern="blaettern"
        @wechseln="ansicht = $event"
        @neu="neuesEreignis"
        @auswaehlen="ausgewaehltId = $event.id"
      />
      <WeekView
        v-else
        class="kalender"
        :ereignisse="ereignisse"
        :ausgewaehlt-id="ausgewaehltId"
        :angezeigter-tag="angezeigterTag"
        @blaettern="blaettern"
        @wechseln="ansicht = $event"
        @neu="neuesEreignis"
        @auswaehlen="ausgewaehltId = $event.id"
      />
    </section>

    <!-- Rechte Spalte: Details des angeklickten Ereignisses – sonst Sarahs Veranstaltungsliste -->
    <EreignisDetails
      v-if="ausgewaehltesEreignis"
      class="veranstaltungen"
      :ereignis="ausgewaehltesEreignis"
      @schliessen="ausgewaehltId = null"
      @bearbeiten="ereignisBearbeiten"
    />
    <EventList
      v-else
      class="veranstaltungen"
      :events="ereignisse"
      :loading="loading"
      :load-failed="loadFailed"
      @erneut-laden="allesLaden"
      @auswaehlen="ausgewaehltId = $event.id"
    />

    <!-- Formular: neues Ereignis oder bearbeiten (je nachdem, ob es eine Vorlage gibt) -->
    <EreignisFormular
      v-if="formularOffen"
      :vorlage="inBearbeitung"
      :start-datum="datumAlsText(angezeigterTag)"
      :speichert="speichert"
      :server-fehler="speicherFehler"
      @schliessen="formularOffen = false"
      @speichern="ereignisSpeichern"
    />
  </main>
</template>

<style scoped>
.planer {
  display: grid;
  grid-template-columns: minmax(0, 1fr) clamp(15rem, 26vw, 21rem);
}

.kalenderbereich {
  overflow-x: auto;
}

.kalender {
  min-width: 34rem;
}

.veranstaltungen {
  box-sizing: border-box;
  max-height: 100vh;
  overflow-y: auto;
  overflow-wrap: anywhere;
  padding: 1rem;
  border-inline-start: 1px solid var(--linie);
  background: rgb(255 255 255 / 28%);
}

@media (max-width: 52rem) {
  .planer {
    grid-template-columns: minmax(0, 1fr);
  }

  .kalender {
    height: min(68vh, 34rem);
  }

  .veranstaltungen {
    max-height: none;
    border-inline-start: 0;
    border-block-start: 1px solid var(--linie);
  }
}
</style>
