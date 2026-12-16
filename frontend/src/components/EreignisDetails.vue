<script setup>
import { zeitAlsText } from '../utils/kalender.js'
defineProps({ ereignis: { type: Object, required: true } })
const emit = defineEmits(['schliessen', 'bearbeiten'])
const statusTexte = { open: 'Offen', 'in-progress': 'In Bearbeitung', 'in-progess': 'In Bearbeitung', done: 'Erledigt' }
</script>

<template>
  <section>
    <button @click="emit('schliessen')">Zur Veranstaltungsliste</button>
    <h2>{{ ereignis.title }}</h2>
    <dl>
      <dt>Modul</dt><dd>{{ ereignis.module || '–' }}</dd>
      <dt>Lehrperson</dt><dd>{{ ereignis.professor || '–' }}</dd>
      <template v-if="ereignis.deadline">
        <dt>Abgabe bis</dt><dd>{{ zeitAlsText(ereignis.deadline) }}</dd>
      </template>
      <template v-else>
        <dt>Beginn</dt><dd>{{ zeitAlsText(ereignis.start) }}</dd>
        <dt>Ende</dt><dd>{{ zeitAlsText(ereignis.end) }}</dd>
      </template>
      <template v-if="ereignis.room"><dt>Raum</dt><dd>{{ ereignis.room }}</dd></template>
      <template v-if="ereignis.status"><dt>Status</dt><dd>{{ statusTexte[ereignis.status] || ereignis.status }}</dd></template>
    </dl>
    <button @click="emit('bearbeiten')">Bearbeiten</button>
  </section>
</template>

<style scoped>
dt { margin-top: 1rem; font-weight: 600; }
dd { margin: 0.3rem 0 0; }
button { padding: 0.6rem; border: 1px solid #dcb4c2; border-radius: 6px; background: white; cursor: pointer; }
</style>
