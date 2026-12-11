<script setup>
import { computed } from 'vue'
import { ereignisTyp } from '../utils/kalender.js'

const props = defineProps({
  ereignis: { type: Object, required: true },
  start: { type: Number, default: 0 },
  ende: { type: Number, default: 60 },
  spalte: { type: Number, default: 0 },
  spalten: { type: Number, default: 1 },
  ausgewaehlt: Boolean,
  ganztaegig: Boolean,
})
const emit = defineEmits(['auswaehlen'])
const position = computed(() => props.ganztaegig ? {} : {
  top: `${props.start}px`,
  height: `${Math.max(20, props.ende - props.start)}px`,
  left: `calc(${100 * props.spalte / props.spalten}% + 2px)`,
  width: `calc(${100 / props.spalten}% - 4px)`,
})
</script>

<template>
  <button
    class="ereignis"
    :class="[`typ-${ereignisTyp(ereignis)}`, { ganztaegig, ausgewaehlt }]"
    :style="position"
    :aria-pressed="ausgewaehlt"
    :title="ereignis.title"
    @click="emit('auswaehlen', ereignis)"
  >
    <strong>{{ ereignis.title }}</strong>
    <span v-if="ereignis.deadline">bis {{ ereignis.deadline.slice(11, 16) }}</span>
    <span v-else>{{ ereignis.start?.slice(11, 16) }}–{{ ereignis.end?.slice(11, 16) }}</span>
    <span v-if="ereignis.room">{{ ereignis.room }}</span>
  </button>
</template>

<style scoped>
.ereignis {
  position: absolute;
  z-index: 1;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  gap: 3px;
  padding: 5px;
  overflow: hidden;
  border: 0;
  border-left: 4px solid var(--streifen);
  border-radius: 5px;
  background: var(--flaeche);
  color: var(--schrift);
  font: inherit;
  font-size: 12px;
  text-align: left;
  cursor: pointer;
  overflow-wrap: anywhere;
}
.ganztaegig { position: relative; width: 100%; }
.ausgewaehlt { outline: 2px solid var(--schrift); outline-offset: -2px; }
</style>
