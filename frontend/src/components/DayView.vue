<script setup>
import { computed } from 'vue'
import EreignisBlock from './EreignisBlock.vue'
import { ereignisseAm } from '../utils/kalender.js'

// Bekommt von App.vue die Liste aller Ereignisse
const props = defineProps({
  ereignisse: { type: Array, default: () => [] },
  ausgewaehltId: { type: Number, default: null },   // welches Ereignis ist gerade angeklickt?
  angezeigterTag: { type: Date, required: true },   // welcher Tag wird angezeigt? (kommt von App.vue)
})

// Meldet an App.vue: Ansicht wechseln / neues Ereignis / Ereignis angeklickt / blättern
const emit = defineEmits(['wechseln', 'neu', 'auswaehlen', 'blaettern'])

// Überschrift: "Donnerstag" + "10. Dezember 2026" – computed, weil sich der Tag beim Blättern ändert
const wochentag = computed(() => props.angezeigterTag.toLocaleDateString('de-DE', { weekday: 'long' }))
const datum = computed(() =>
  props.angezeigterTag.toLocaleDateString('de-DE', { day: 'numeric', month: 'long', year: 'numeric' }),
)

// Alle Ereignisse des angezeigten Tages – wird neu berechnet, wenn ein Ereignis dazukommt oder man blättert
const tagesEreignisse = computed(() => ereignisseAm(props.ereignisse, props.angezeigterTag))
</script>
<template>
  <div class="tagesansicht">

    <div class="oberleiste">
    <nav class="ansicht"> <!-- Tages-, Wochen-, Monatsansicht-->
      <button class="aktiv">Tag</button>
      <button @click="emit('wechseln', 'woche')">Woche</button>
     <!-- <button>Monat</button> -->
    </nav>
      <div class="aktionen">
        <button class="pfeil-button" aria-label="Vorheriger Tag" @click="emit('blaettern', -1)">‹</button>
        <button class="pfeil-button" aria-label="Nächster Tag" @click="emit('blaettern', 1)">›</button>
        <button class="plus-button" aria-label="Neues Ereignis" @click="emit('neu')">+</button>
      </div>
    </div>

    <header class="kopfzeile">
      <h1 class="wochentag">{{ wochentag }}</h1>
      <p class="datum">{{ datum }}</p>
    </header>

    <!-- Ganztägige Termine (nur sichtbar, wenn es heute welche gibt) -->
    <div v-if="tagesEreignisse.ganztaegig.length" class="ganztaegig-zeile">
      <span class="ganztaegig-label">ganztägig</span>
      <div class="ganztaegig-zelle">
        <EreignisBlock
          v-for="ereignis in tagesEreignisse.ganztaegig"
          :key="ereignis.id"
          :ereignis="ereignis"
          :ausgewaehlt="ereignis.id === ausgewaehltId"
          ganztaegig
          @auswaehlen="emit('auswaehlen', $event)"
        />
      </div>
    </div>

    <div class="scrollbereich">
      <div class="raster">
        <div class="zeitspalte">
          <div class="stunde">00:00</div>
          <div class="stunde">01:00</div>
          <div class="stunde">02:00</div>
          <div class="stunde">03:00</div>
          <div class="stunde">04:00</div>
          <div class="stunde">05:00</div>
          <div class="stunde">06:00</div>
          <div class="stunde">07:00</div>
          <div class="stunde">08:00</div>
          <div class="stunde">09:00</div>
          <div class="stunde">10:00</div>
          <div class="stunde">11:00</div>
          <div class="stunde">12:00</div>
          <div class="stunde">13:00</div>
          <div class="stunde">14:00</div>
          <div class="stunde">15:00</div>
          <div class="stunde">16:00</div>
          <div class="stunde">17:00</div>
          <div class="stunde">18:00</div>
          <div class="stunde">19:00</div>
          <div class="stunde">20:00</div>
          <div class="stunde">21:00</div>
          <div class="stunde">22:00</div>
          <div class="stunde">23:00</div>
        </div>

        <div class="tagesspalte">
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>
          <div class="stundenzeile"></div>


          <!-- Ereignisse mit Uhrzeit, an ihrer Uhrzeit platziert -->
          <EreignisBlock
            v-for="eintrag in tagesEreignisse.zeitlich"
            :key="eintrag.ereignis.id"
            :ereignis="eintrag.ereignis"
            :start="eintrag.start"
            :ende="eintrag.ende"
            :spalte="eintrag.spalte"
            :spalten="eintrag.spalten"
            :ausgewaehlt="eintrag.ereignis.id === ausgewaehltId"
            @auswaehlen="emit('auswaehlen', $event)"
          />
        </div>
      </div>
    </div>

  </div>
</template>

<style scoped src="./DayView.css"></style>