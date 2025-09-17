<template>
  
  <router-view/>
  <AiAssistant ref="aiAssistantRef" />
</template>

<script setup>
import { ref, provide, onMounted, onBeforeUnmount } from 'vue'
import AiAssistant from './components/AiAssistant.vue'
import eventBus from './util/eventBus'
const aiAssistantRef = ref(null)
provide('aiAssistantRef', aiAssistantRef)

onMounted(() => {
  eventBus.on('open-ai-assistant', (msg) => {
    if (aiAssistantRef.value && aiAssistantRef.value.openAndSend) {
      aiAssistantRef.value.openAndSend(msg)
    }
  })
})
onBeforeUnmount(() => {
  eventBus.off('open-ai-assistant')
})
</script>
<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  height: 100%;
  width: 100%;
}
body{
	height: 100%;
	margin: 0;
	width: 100%;
}
html{
	height: 100%;
	width: 100%;
}

</style>
