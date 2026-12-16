<script setup>
import { computed } from 'vue'
import EreignisBlock from './EreignisBlock.vue'
import { WOCHENTAGE, ereignisseAm, gleicherTag, plusTage, startDerWoche } from '../utils/kalender.js'

// Bekommt von App.vue die Liste aller Ereignisse
const props = defineProps({
  ereignisse: { type: Array, default: () => [] },
  ausgewaehltId: { type: Number, default: null },
  angezeigterTag: { type: Date, required: true },
})

const emit = defineEmits(['wechseln', 'neu', 'auswaehlen', 'blaettern'])

// Die 7 Tage der angezeigten Woche (Montag bis Sonntag), jeweils mit ihren Ereignissen.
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

//zeigt ob Abgaben fuer Tage in der Woche anstehen
const hatGanztaegige = computed(() => tage.value.some((tag) => tag.ereignisse.ganztaegig.length > 0))
</script>

<template>
  <div class="wochenansicht">

    <div class="oberleiste">
    <nav class="ansicht">
      <button @click="emit('wechseln', 'tag')">Tag</button>
      <button class="aktiv">Woche</button>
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

    <!-- prueft ob Abgaben am Tag anstehen--> -->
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

<style scoped>
.oberleiste {
  position: relative;
}

/* Gruppe oben rechts: ‹  ›  + */
.aktionen {
  /* Position: oben rechts in der Oberleiste */
  position: absolute;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);

  display: flex;            /* die drei Buttons nebeneinander */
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

.wochenansicht {
  display: flex;
  flex-direction: column;   /* Umschalter, Tageszeile, Raster untereinander */
  height: 100vh;            /* genau so hoch wie das Browserfenster */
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
  background: transparent;  /* nicht aktive Buttons: durchsichtig */
  font-size: 14px;
  cursor: pointer;          /* Hand-Zeiger beim Drüberfahren */
}

.ansicht button.aktiv {
  background: rgb(252 220 230);
  font-weight: 600;
  box-shadow: 0 1px 3px rgb(255 255 255);  /* leichter Schatten */
}

.tag-kopf {
  flex: 1;
  display: flex;
  flex-direction: column;   /* Name und Datum untereinander */
  align-items: center;      /* beides mittig */
  padding: 8px 0;
}

.tag-name {
  font-weight: 600;
}

.tag-datum {
  font-size: 12px;
  color: var(--text-grau);
}

.tageszeile {
  display: flex;
  border-bottom: 1px solid var(--linie);
}

.ecke {
  width: 60px;
  flex-shrink: 0;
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
  height: 60px;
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

/* ------------------------------------------------------------
   Heutiger Tag in der Tageszeile hervorheben
   ------------------------------------------------------------ */
.tag-kopf.heute .tag-name,
.tag-kopf.heute .tag-datum {
  color: #e8799f;
}

.ganztaegig-zeile {
  display: flex;
  border-bottom: 1px solid var(--linie);
}

.ganztaegig-label {
  width: 60px;              /* so breit wie .ecke und .zeitspalte */
  flex-shrink: 0;
  align-self: center;
  padding-right: 8px;
  box-sizing: border-box;
  text-align: right;
  font-size: 11px;
  color: var(--text-grau);
}

.ganztaegig-zelle {
  flex: 1;                  /* so breit wie eine .tagesspalte */
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 4px 2px;
  border-left: 1px solid var(--linie);
}
</style>