<script setup>
import { defineAsyncComponent, watch } from 'vue'
import { store } from '../store'
import { chat,select } from '../api/tutor'
const Assistant=defineAsyncComponent(()=>import('../views/AssistantView.vue'))
const props=defineProps({modelValue:Boolean})
const emit=defineEmits(['update:modelValue'])
watch(()=>props.modelValue,open=>{
  if(!open||chat.busy)return
  const ctx=store.aiContext
  if((ctx.questionId||ctx.leafId||ctx.page==='records') &&
      (ctx.questionId!==chat.context?.questionId||ctx.leafId!==chat.context?.leafId||ctx.page!==chat.context?.page))
    select(null,{...ctx})
})
</script>
<template>
  <el-drawer :model-value="modelValue" @update:model-value="emit('update:modelValue',$event)" size="min(460px, 100vw)" :with-header="false" class="tutor-drawer" destroy-on-close>
    <Assistant compact @close="emit('update:modelValue',false)" />
  </el-drawer>
</template>
<style>.tutor-drawer .el-drawer__body{padding:0}</style>