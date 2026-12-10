<script setup>
import { computed, ref } from 'vue'
import EventList from './components/EventList.vue'
import DayView from './components/DayView.vue'
import WeekView from './components/WeekView.vue'
import EreignisFormular from './components/EreignisFormular.vue'
import EreignisDetails from './components/EreignisDetails.vue'
import { datumAlsText, plusTage } from './utils/kalender.js'

const ansicht = ref('woche')

// Welcher Tag wird angezeigt? Die Tagesansicht zeigt genau diesen Tag,
// die Wochenansicht die Woche, in der er liegt. Start: heute
const angezeigterTag = ref(new Date())

// ‹ oder › geklickt: um so viele Tage weiterspringen (Tag: ±1, Woche: ±7)
function blaettern(anzahlTage) {
  angezeigterTag.value = plusTage(angezeigterTag.value, anzahlTage)
}

// Alle Ereignisse, die angelegt wurden (vorerst nur im Browser – nach Neuladen leer)
const ereignisse = ref([])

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

// Jedes Ereignis bekommt eine eindeutige Nummer (braucht Vue für :key)
let naechsteId = 1

// + geklickt: leeres Formular öffnen
function neuesEreignis() {
  inBearbeitung.value = null
  formularOffen.value = true
}

// In den Details auf "Bearbeiten" geklickt: Formular mit diesem Ereignis öffnen
function ereignisBearbeiten() {
  inBearbeitung.value = ausgewaehltesEreignis.value
  formularOffen.value = true
}

// Im Formular auf "Hinzufügen" bzw. "Speichern" geklickt
function ereignisSpeichern(daten) {
  if (inBearbeitung.value) {
    // Bearbeiten: altes Ereignis an derselben Stelle ersetzen, Nummer bleibt gleich
    const id = inBearbeitung.value.id
    const stelle = ereignisse.value.findIndex((ereignis) => ereignis.id === id)
    ereignisse.value[stelle] = { id, ...daten }
  } else {
    // Neu: hinten an die Liste anhängen
    ereignisse.value.push({ id: naechsteId++, ...daten })
  }
  formularOffen.value = false
  inBearbeitung.value = null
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
    <EventList v-else class="veranstaltungen" />

    <!-- Formular: neues Ereignis oder bearbeiten (je nachdem, ob es eine Vorlage gibt) -->
    <EreignisFormular
      v-if="formularOffen"
      :vorlage="inBearbeitung"
      :start-datum="datumAlsText(angezeigterTag)"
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
