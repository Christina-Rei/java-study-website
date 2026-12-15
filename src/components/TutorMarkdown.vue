<script setup>
import MarkdownIt from 'markdown-it'
import DOMPurify from 'dompurify'
import hljs from 'highlight.js/lib/core'
import java from 'highlight.js/lib/languages/java'
import {ElMessage} from 'element-plus'
import {computed} from 'vue'
const props=defineProps({content:String})
hljs.registerLanguage('java',java)
const md=new MarkdownIt({html:false,breaks:true})
md.renderer.rules.fence=(tokens,i)=>{
 const {info,content}=tokens[i],lang=info.trim().split(/\s/)[0]
 const code=lang==='java'?hljs.highlight(content,{language:'java'}).value:md.utils.escapeHtml(content)
 return '<section><header>'+md.utils.escapeHtml(lang||'代码')+'<button>复制代码</button></header><pre><code>'+code+'</code></pre></section>'
}
const html=computed(()=>DOMPurify.sanitize(md.render(props.content||''),{FORBID_TAGS:['img','a']}))
async function copy(e){
 if(e.target.tagName!=='BUTTON')return
 await navigator.clipboard.writeText(e.target.closest('section').querySelector('code').textContent)
 ElMessage.success('已复制代码')
}
</script>
<template><div class="tutor-md" @click="copy" v-html="html"></div></template>