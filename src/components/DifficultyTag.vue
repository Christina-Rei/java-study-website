<script setup>
import { computed } from 'vue'
import { DIFF } from '../data'

const props = defineProps({
  difficulty: { type: Number, default: 1 }
})

const d = computed(() => DIFF[props.difficulty] || DIFF[1])
</script>

<template>
  <span class="difficulty" :class="d.cls">{{ d.label }}</span>
</template>
