<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ereignisSpeichern } from '../utils/ereignisApi.js'

const props = defineProps({
  vorlage: { type: Object, default: null },
  startDatum: { type: String, required: true },
})
const emit = defineEmits(['schliessen', 'gespeichert'])
const dialog = ref(null)
const fehler = ref('')
const speichert = ref(false)
const istAbgabe = ref(Boolean(props.vorlage?.deadline))
const daten = reactive({
  title: props.vorlage?.title || '',
  module: props.vorlage?.module || '',
  professor: props.vorlage?.professor || '',
  room: props.vorlage?.room || '',
  start: props.vorlage?.start?.slice(0, 16) || `${props.startDatum}T09:00`,
  end: props.vorlage?.end?.slice(0, 16) || `${props.startDatum}T10:30`,
  deadline: props.vorlage?.deadline?.slice(0, 16) || `${props.startDatum}T23:59`,
  status: props.vorlage?.status || 'open',
})
onMounted(() => dialog.value.showModal())

async function speichern() {
  if (speichert.value) return
  fehler.value = ''
  if (!daten.title.trim()) {
    fehler.value = 'Bitte gib einen Titel ein.'
    return
  }
  if (!istAbgabe.value && daten.end <= daten.start) {
    fehler.value = 'Das Ende muss nach dem Beginn liegen.'
    return
  }
  const ereignis = {
    ...daten,
    title: daten.title.trim(),
    start: istAbgabe.value ? null : daten.start,
    end: istAbgabe.value ? null : daten.end,
    deadline: istAbgabe.value ? daten.deadline : null,
    status: istAbgabe.value ? daten.status : null,
    room: istAbgabe.value ? null : daten.room,
  }

  speichert.value = true
  try {
    const gespeichert = await ereignisSpeichern(ereignis, props.vorlage?.id)
    emit('gespeichert', gespeichert)
  } catch {
    fehler.value = 'Das Ereignis konnte nicht gespeichert werden. Bitte versuche es erneut.'
  } finally {
    speichert.value = false
  }
}
</script>

<template>
  <dialog ref="dialog" @cancel.prevent="!speichert && emit('schliessen')">
    <form @submit.prevent="speichern" :inert="speichert">
      <h2>{{ vorlage ? 'Ereignis bearbeiten' : 'Neues Ereignis' }}</h2>
      <label>Titel<input v-model="daten.title" required maxlength="255" autofocus></label>
      <label>Modul<input v-model="daten.module" maxlength="255"></label>
      <label>Lehrperson<input v-model="daten.professor" maxlength="255"></label>
      <label class="auswahl"><input v-model="istAbgabe" type="checkbox"> Abgabe mit Frist</label>
      <template v-if="istAbgabe">
        <label>Abgabe bis<input v-model="daten.deadline" type="datetime-local" required></label>
        <label>Status<select v-model="daten.status">
          <option value="open">Offen</option>
          <option value="in-progress">In Bearbeitung</option>
          <option value="done">Erledigt</option>
        </select></label>
      </template>
      <template v-else>
        <label>Beginn<input v-model="daten.start" type="datetime-local" required></label>
        <label>Ende<input v-model="daten.end" type="datetime-local" required></label>
        <label>Raum<input v-model="daten.room" maxlength="255"></label>
      </template>
      <p v-if="fehler" role="alert">{{ fehler }}</p>
      <div class="buttons">
        <button type="button" @click="emit('schliessen')">Abbrechen</button>
        <button type="submit" :disabled="speichert">
          {{ speichert ? 'Wird gespeichert …' : vorlage ? 'Speichern' : 'Hinzufügen' }}
        </button>
      </div>
    </form>
  </dialog>
</template>

<style scoped>
dialog {
  box-sizing: border-box;
  width: min(30rem, 94vw);
  max-height: 90vh;
  overflow-y: auto;
  border: 0;
  border-radius: 12px;
  padding: 1.5rem;
  background: #fff5f8;
}
dialog::backdrop { background: rgb(30 20 25 / 40%); }
form, label { display: grid; gap: 0.5rem; }
form { gap: 1rem; }
h2, p { margin: 0; }
input, select, button {
  font: inherit;
  padding: 0.5rem;
  border: 1px solid #dcb4c2;
  border-radius: 5px;
}
.auswahl, .buttons { display: flex; align-items: center; gap: 0.5rem; }
.buttons { justify-content: flex-end; }
button { cursor: pointer; background: white; }
</style>
