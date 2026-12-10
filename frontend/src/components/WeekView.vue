<script setup>
import { computed } from 'vue'
import EreignisBlock from './EreignisBlock.vue'
import { WOCHENTAGE, ereignisseAm, gleicherTag, plusTage, startDerWoche } from '../utils/kalender.js'

// Bekommt von App.vue die Liste aller Ereignisse
const props = defineProps({
  ereignisse: { type: Array, default: () => [] },
  ausgewaehltId: { type: Number, default: null },   // welches Ereignis ist gerade angeklickt?
  angezeigterTag: { type: Date, required: true },   // ein Tag aus der Woche, die angezeigt wird
})

// Meldet an App.vue: Ansicht wechseln / neues Ereignis / Ereignis angeklickt / blättern
const emit = defineEmits(['wechseln', 'neu', 'auswaehlen', 'blaettern'])

// Die 7 Tage der angezeigten Woche (Montag bis Sonntag), jeweils mit ihren Ereignissen.
// Gleicher Aufbau wie vorher (name, datum) – nur jetzt automatisch berechnet.
const tage = computed(() => {
  const montag = startDerWoche(props.angezeigterTag)
  return WOCHENTAGE.map((name, index) => {
    const tag = plusTage(montag, index)
    return {
      name,
      datum: tag.toLocaleDateString('de-DE', { day: '2-digit', month: '2-digit', year: 'numeric' }),
      heute: gleicherTag(tag, new Date()),
      ereignisse: ereignisseAm(props.ereignisse, tag),
    }
  })
})

// Gibt es in dieser Woche überhaupt ganztägige Termine?
const hatGanztaegige = computed(() => tage.value.some((tag) => tag.ereignisse.ganztaegig.length > 0))
</script>

<template>
  <div class="wochenansicht">

    <div class="oberleiste">
    <nav class="ansicht"> <!-- Tages-, Wochen-, Monatsansicht-->
      <button @click="emit('wechseln', 'tag')">Tag</button>
      <button class="aktiv">Woche</button>
      <!-- <button>Monat</button> -->
    </nav>
    <div class="aktionen">
      <button class="pfeil-button" aria-label="Vorherige Woche" @click="emit('blaettern', -7)">‹</button>
      <button class="pfeil-button" aria-label="Nächste Woche" @click="emit('blaettern', 7)">›</button>
      <button class="plus-button" aria-label="Neues Ereignis" @click="emit('neu')">+</button>
    </div>
    </div>

    <div class="tageszeile">
      <div class="ecke"></div>
      <div v-for="tag in tage" :key="tag.name" class="tag-kopf" :class="{ heute: tag.heute }">
        <span class="tag-name">{{ tag.name }}</span>
        <span class="tag-datum">{{ tag.datum }}</span>
      </div>
    </div>

    <!-- Ganztägige Termine (nur sichtbar, wenn es diese Woche welche gibt) -->
    <div v-if="hatGanztaegige" class="ganztaegig-zeile">
      <span class="ganztaegig-label">ganztägig</span>
      <div v-for="tag in tage" :key="tag.name" class="ganztaegig-zelle">
        <EreignisBlock
          v-for="ereignis in tag.ereignisse.ganztaegig"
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

        <div v-for="tag in tage" :key="tag.name" class="tagesspalte">
          <div v-for="h in 24" :key="h" class="stundenzeile"></div>

          <!-- Ereignisse mit Uhrzeit, an ihrer Uhrzeit platziert -->
          <EreignisBlock
            v-for="eintrag in tag.ereignisse.zeitlich"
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

<style scoped src="./WeekView.css"></style>