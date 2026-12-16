<script setup>
import { computed } from 'vue'
import { STUNDEN_HOEHE, textAlsDatum, uhrzeitAlsText } from '../utils/kalender.js'

const props = defineProps({
  ereignis: { type: Object, required: true },
  start: { type: Number, default: 0 },
  ende: { type: Number, default: 60 },
  spalte: { type: Number, default: 0 },
  spalten: { type: Number, default: 1 },
  ganztaegig: { type: Boolean, default: false },
  ausgewaehlt: { type: Boolean, default: false },
})

const emit = defineEmits(['auswaehlen'])

const position = computed(() => {
  if (props.ganztaegig) return {}
  const breite = 100 / props.spalten
  return {
    top: `${(props.start / 60) * STUNDEN_HOEHE}px`,
    height: `${Math.max(((props.ende - props.start) / 60) * STUNDEN_HOEHE - 2, 20)}px`,
    left: `calc(${props.spalte * breite}% + 2px)`,
    width: `calc(${breite}% - 4px)`,
  }
})

const info = computed(() => {
  const e = props.ereignis
  if (e.typ === 'deadline') {
    const teile = [`fällig ${uhrzeitAlsText(textAlsDatum(e.faelligAm))}`, e.modul]
    return teile.filter(Boolean).join(' · ')
  }
  const teile = [uhrzeitAlsText(textAlsDatum(e.beginn)), e.raum]
  return teile.filter(Boolean).join(' · ')
})

const symbol = computed(() => ({ deadline: '⚑ ', klausur: '✎ ' }[props.ereignis.typ] ?? ''))

const istKurz = computed(() => !props.ganztaegig && props.ende - props.start < 45)
const kurzeZeit = computed(() => {
  const e = props.ereignis
  return uhrzeitAlsText(textAlsDatum(e.typ === 'deadline' ? e.faelligAm : e.beginn)) + ' '
})
</script>

<template>
  <div
    class="ereignis"
    :class="[
      'typ-' + ereignis.typ,
      ganztaegig ? 'in-ganztaegig-zeile' : 'im-raster',
      { erledigt: ereignis.status === 'erledigt', ausgewaehlt },
    ]"
    :style="position"
    @click="emit('auswaehlen', ereignis)"
    :title="ereignis.beschreibung ? ereignis.name + ' – ' + ereignis.beschreibung : ereignis.name + ' (' + info + ')'"
  >
    <p class="ereignis-titel">{{ symbol }}<template v-if="istKurz">{{ kurzeZeit }}</template>{{ ereignis.name }}</p>
    <p v-if="!ganztaegig && !istKurz" class="ereignis-info">{{ info }}</p>
  </div>
</template>

<style scoped src="./EreignisBlock.css"></style>
