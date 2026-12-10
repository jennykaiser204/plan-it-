<script setup>
import EventList from './components/EventList.vue'
import WeekView from './components/WeekView.vue'
</script>

<template>
  <main class="planer">
    <section class="kalenderbereich" aria-label="Wochenansicht">
      <WeekView class="kalender" />
    </section>
    <EventList class="veranstaltungen" />
  </main>
</template>

<!-- <script setup>
import DayView from './components/DayView.vue'
</script>

<template>
  <DayView />
</template> -->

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
