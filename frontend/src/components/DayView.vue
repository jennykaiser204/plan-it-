<script setup>
import { computed } from 'vue'
import EreignisBlock from './EreignisBlock.vue'
import { ereignisseAm } from '../utils/kalender.js'

// Bekommt von App.vue die Liste aller Ereignisse
const props = defineProps({
  ereignisse: { type: Array, default: () => [] },
  ausgewaehltId: { type: Number, default: null },
  angezeigterTag: { type: Date, required: true },
})

const emit = defineEmits(['wechseln', 'neu', 'auswaehlen', 'blaettern'])

const wochentag = computed(() => props.angezeigterTag.toLocaleDateString('de-DE', { weekday: 'long' }))
const datum = computed(() => props.angezeigterTag.toLocaleDateString('de-DE', { day: 'numeric', month: 'long', year: 'numeric' }),)

//liste mit Ereignissen fuer ausgewaehlten Tag
const tagesEreignisse = computed(() => ereignisseAm(props.ereignisse, props.angezeigterTag))
</script>



<template>
  <div class="tagesansicht">

    <div class="oberleiste">
    <nav class="ansicht"> <!-- Tages-, Wochen-, Monatsansicht-->
      <button class="aktiv">Tag</button>
      <button @click="emit('wechseln', 'woche')">Woche</button>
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
          <div v-for="h in 24" :key="h" class="stunde">
            {{ String(h - 1).padStart(2, '0') }}:00
          </div>
        </div>

        <div class="tagesspalte">
          <div v-for="h in 24" :key="h" class="stundenzeile"></div>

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

<style scoped>
.oberleiste {
position: relative;
}

.aktionen {
position: absolute;
right: 20px;
top: 50%;
transform: translateY(-50%);
display: flex;
gap: 6px;
}

/* Pfeile und Plus sehen gleich aus */
.pfeil-button,
.plus-button {
width: 34px;
height: 34px;
border: none;
border-radius: 8px;
background: #ffffff;

/* Das Plus-Zeichen */
color: #ffb3ca;
font-size: 20px;
font-weight: 600;
line-height: 1;

cursor: pointer;
box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.pfeil-button:hover,
.plus-button:hover {
background: #fff0f5;
}

.tagesansicht {
display: flex;
flex-direction: column;
height: 100vh;
}

.ansicht {
display: flex;
width: fit-content;
margin: 12px auto;
padding: 2px;
background: #ffffff;
border-radius: 8px;
}

.ansicht button {
padding: 6px 24px;
border: none;
border-radius: 6px;
background: transparent;
font-size: 14px;
cursor: pointer;
}

.ansicht button.aktiv {
background: rgb(252 220 230);
font-weight: 600;
box-shadow: 0 1px 3px rgb(255 255 255);
}

.kopfzeile {
padding: 8px 20px 12px;
border-bottom: 1px solid var(--linie);
}

.wochentag {
margin: 0;
font-size: 28px;
font-weight: 700;
}

.datum {
margin: 4px 0 0;
color: var(--text-grau);
}

.scrollbereich {
flex: 1;
overflow-y: auto;
}

.raster {
display: flex;
}

.zeitspalte {
width: 60px;
flex-shrink: 0;
}

.stunde {
height: 60px;             /* 1 Stunde = 60px */
padding-right: 8px;
text-align: right;
font-size: 12px;
color: var(--text-grau);
}

.tagesspalte {
flex: 1;
position: relative;
border-left: 1px solid var(--linie);
}

.stundenzeile {
height: 60px;
border-top: 1px solid var(--linie);
box-sizing: border-box;
}

.ganztaegig-zeile {
display: flex;
border-bottom: 1px solid var(--linie);
}

.ganztaegig-label {
width: 60px;
flex-shrink: 0;
align-self: center;
padding-right: 8px;
box-sizing: border-box;
text-align: right;
font-size: 11px;
color: var(--text-grau);
}

.ganztaegig-zelle {
flex: 1;
min-width: 0;
display: flex;
flex-direction: column;   /* mehrere ganztägige Termine untereinander */
gap: 2px;
padding: 4px;
border-left: 1px solid var(--linie);
}
</style>