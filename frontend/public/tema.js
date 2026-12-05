// Aplica o tema antes de pintar a tela, para não piscar.
(function () {
  var pref = localStorage.getItem('florfin:tema') || 'auto'
  var dark = pref === 'escuro' || (pref === 'auto' && matchMedia('(prefers-color-scheme: dark)').matches)
  if (dark) document.documentElement.classList.add('dark')
})()
