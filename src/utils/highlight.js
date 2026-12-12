// Java 代码语法高亮与剪贴板工具

export function escapeHtml(s) {
  return String(s)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
}

const JAVA_KW = new Set([
  'public', 'private', 'protected', 'class', 'interface', 'enum', 'static', 'final',
  'void', 'int', 'long', 'double', 'float', 'char', 'boolean', 'byte', 'short',
  'new', 'return', 'if', 'else', 'for', 'while', 'do', 'switch', 'case', 'break',
  'continue', 'try', 'catch', 'finally', 'throw', 'throws', 'import', 'package',
  'extends', 'implements', 'this', 'super', 'null', 'true', 'false', 'instanceof',
  'abstract', 'synchronized', 'volatile', 'transient', 'native', 'default', 'assert',
  'record', 'var', 'sealed', 'permits', 'yield'
])

export function highlightJava(code) {
  let s = escapeHtml(code)
  const strs = []
  s = s.replace(/"[^"\n]*"/g, m => {
    strs.push(m)
    return '§S' + (strs.length - 1) + '§'
  })
  s = s.replace(/(\/\/[^\n]*)/g, '<span class="tok-com">$1</span>')
  s = s.replace(/(@\w+)/g, '<span class="tok-ann">$1</span>')
  s = s.replace(/\b(\d+(?:\.\d+)?[LfFdD]?)\b/g, '<span class="tok-num">$1</span>')
  s = s.replace(/\b([A-Za-z_][A-Za-z0-9_]*)\b/g, (m, w) => {
    if (JAVA_KW.has(w)) return '<span class="tok-kw">' + w + '</span>'
    if (/^[A-Z]/.test(w)) return '<span class="tok-type">' + w + '</span>'
    return w
  })
  s = s.replace(/§S(\d+)§/g, (m, i) => '<span class="tok-str">' + strs[+i] + '</span>')
  return s
}

export function copyText(text, onDone) {
  const done = () => onDone && onDone()
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(text).then(done).catch(() => fallbackCopy(text, done))
  } else {
    fallbackCopy(text, done)
  }
}

function fallbackCopy(text, done) {
  const ta = document.createElement('textarea')
  ta.value = text
  ta.style.position = 'fixed'
  ta.style.opacity = '0'
  document.body.appendChild(ta)
  ta.select()
  try {
    document.execCommand('copy')
    done()
  } catch (e) {
    /* ignore */
  }
  document.body.removeChild(ta)
}
