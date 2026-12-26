/* Home: a real instant-photo (polaroid) with washi tape, a glossy film shine and little hearts around it. */
window.decorHome = function () {
  'use strict';
  var box = document.querySelector('.hero-print');
  var print = box && box.querySelector('.print');
  if (!print) return;

  var css = document.getElementById('pfcss') || document.createElement('style'); css.id = 'pfcss';
  css.textContent =
    '.pf-wrap{position:relative;width:min(76%,300px);margin:32px 0 14px;isolation:isolate}' +
    '@media (min-width:820px){.pf-wrap{width:min(100%,370px)}}' +

    /* the card */
    '.hero-print .pf-wrap .print{position:relative;width:100%;z-index:2;padding:14px 14px 0;border-radius:6px;' +
      'background:linear-gradient(165deg,#fffefd 0%,var(--print) 55%,color-mix(in srgb,var(--print) 88%,#e9d9cf) 100%);' +
      'box-shadow:0 1px 0 #fff inset,0 2px 3px rgba(0,0,0,.18),0 12px 22px -8px rgba(120,30,70,.35),0 38px 60px -22px rgba(120,30,70,.55)}' +
    '.pf-wrap .print-photo{position:relative;border-radius:3px;box-shadow:0 0 0 1px rgba(0,0,0,.08),inset 0 0 22px rgba(60,20,40,.25),inset 0 2px 5px rgba(0,0,0,.2)}' +
    /* glossy shine + soft vignette on the photo, like instant film */
    '.pf-wrap .print-photo::after{content:"";position:absolute;inset:0;z-index:3;pointer-events:none;border-radius:inherit;' +
      'background:linear-gradient(125deg,rgba(255,255,255,.38) 0%,rgba(255,255,255,.08) 28%,transparent 42%),radial-gradient(120% 120% at 50% 45%,transparent 60%,rgba(60,20,40,.22) 100%)}' +
    '.pf-wrap .print-cap{position:relative;padding:16px 8px 20px;font-size:26px;line-height:1.05;color:var(--print-ink);text-shadow:0 1px 0 rgba(255,255,255,.7)}' +
    '.pf-wrap .print-cap::before,.pf-wrap .print-cap::after{content:"\\2665";font:700 .55em/1 sans-serif;color:hsl(340 82% 62%);margin:0 .5em;vertical-align:.2em;display:inline-block}' +

    /* washi tape on top */
    '.pf-tape{position:absolute;left:50%;top:-16px;width:42%;height:30px;z-index:4;pointer-events:none;transform:translateX(-50%) rotate(-3deg);' +
      'background:repeating-linear-gradient(135deg,rgba(255,255,255,.45) 0 6px,rgba(255,255,255,0) 6px 12px),linear-gradient(180deg,rgba(255,150,190,.88),rgba(255,120,170,.8));' +
      'box-shadow:0 3px 8px rgba(120,30,70,.25);' +
      '-webkit-mask:linear-gradient(90deg,transparent 0,#000 3%,#000 97%,transparent 100%);mask:linear-gradient(90deg,transparent 0,#000 3%,#000 97%,transparent 100%);' +
      'clip-path:polygon(0 8%,3% 0,6% 10%,9% 0,12% 8%,100% 0,97% 20%,100% 40%,97% 60%,100% 80%,97% 100%,0 92%,3% 75%,0 55%,3% 35%)}' +

    /* glow under the card + hearts that peek around it */
    '.pf-aura{position:absolute;inset:-8% -12%;z-index:0;pointer-events:none;border-radius:50%;background:radial-gradient(closest-side,rgba(255,120,170,.5),rgba(255,160,200,.22) 55%,transparent 75%)}' +
    '.pf-heart{position:absolute;z-index:3;display:block;line-height:1;pointer-events:none;transform:translate(-50%,-50%)}' +
    '.pf-heart>i{display:block;font-style:normal;transform:rotate(var(--rot))}' +
    '.pf-heart svg,.pf-rise svg{display:block;width:1em;height:1em;filter:drop-shadow(0 2px 4px rgba(214,60,120,.38))}' +
    '.pf-spark{position:absolute;z-index:5;pointer-events:none;color:#fff;transform:translate(-50%,-50%);text-shadow:0 0 6px #ff7eb0,0 0 12px #ff5c93}' +
    '.pf-pin{position:absolute;right:-5%;bottom:17%;width:17%;aspect-ratio:1/1;z-index:6;pointer-events:none;color:hsl(340 85% 60%);transform-origin:50% 60%}' +
    '.pf-pin svg{display:block;width:100%;height:100%;filter:drop-shadow(0 3px 7px rgba(214,60,120,.55))}' +
    '.pf-rise{position:absolute;z-index:7;pointer-events:none;line-height:1;transform:translate(-50%,-50%)}' +

    '@media (prefers-reduced-motion:no-preference){' +
      '.pf-aura{animation:pfGlow 1.5s ease-in-out infinite}' +
      '.pf-heart{animation:pfBob 4.2s ease-in-out infinite}' +
      '.pf-heart>i{animation:pfBeat 1.5s ease-in-out infinite}' +
      '.pf-spark{animation:pfTwinkle 2.6s ease-in-out infinite}' +
      '.pf-pin{animation:pfPin 1.5s ease-in-out infinite}' +
      '.pf-rise{animation:pfRise var(--dur) ease-out forwards}' +
    '}' +
    '@keyframes pfBob{0%,100%{margin-top:0}50%{margin-top:-7px}}' +
    '@keyframes pfBeat{0%,100%{transform:rotate(var(--rot)) scale(1)}15%{transform:rotate(var(--rot)) scale(1.4)}30%{transform:rotate(var(--rot)) scale(1)}45%{transform:rotate(var(--rot)) scale(1.22)}60%{transform:rotate(var(--rot)) scale(1)}}' +
    '@keyframes pfPin{0%,100%{transform:scale(1) rotate(12deg)}15%{transform:scale(1.28) rotate(12deg)}30%{transform:scale(1) rotate(12deg)}45%{transform:scale(1.14) rotate(12deg)}60%{transform:scale(1) rotate(12deg)}}' +
    '@keyframes pfGlow{0%,100%{opacity:.7;transform:scale(.97)}15%{opacity:1;transform:scale(1.05)}30%{opacity:.75;transform:scale(.99)}45%{opacity:.95;transform:scale(1.03)}60%{opacity:.7;transform:scale(.97)}}' +
    '@keyframes pfTwinkle{0%,100%{opacity:.1;transform:translate(-50%,-50%) scale(.4) rotate(0)}50%{opacity:1;transform:translate(-50%,-50%) scale(1.2) rotate(90deg)}}' +
    '@keyframes pfRise{0%{opacity:0;transform:translate(-50%,-50%) scale(.4)}15%{opacity:.95}100%{opacity:0;transform:translate(calc(-50% + var(--dx)),calc(-50% - var(--dy))) scale(1.1) rotate(var(--r))}}';
  document.head.appendChild(css);

  var HEART = '<svg viewBox="0 0 24 24" aria-hidden="true"><use href="#pf-h"/></svg>';

  var wrap = document.createElement('div');
  wrap.className = 'pf-wrap';
  print.parentNode.insertBefore(wrap, print);

  var defs = document.createElement('div');
  defs.setAttribute('aria-hidden', 'true');
  defs.style.cssText = 'position:absolute;width:0;height:0;overflow:hidden';
  var HP = 'M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z';
  defs.innerHTML =
    '<svg width="0" height="0"><defs>' +
    '<linearGradient id="pf-g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#fff" stop-opacity=".55"/><stop offset=".5" stop-color="#fff" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".18"/></linearGradient>' +
    '<symbol id="pf-h" viewBox="0 0 24 24"><path fill="currentColor" d="' + HP + '"/><path fill="url(#pf-g)" d="' + HP + '"/>' +
    '<ellipse cx="7.3" cy="7.4" rx="2.3" ry="1.3" transform="rotate(-38 7.3 7.4)" fill="#fff" opacity=".55"/></symbol></defs></svg>';
  wrap.appendChild(defs);

  function el(cls) { var d = document.createElement('div'); d.className = cls; d.setAttribute('aria-hidden', 'true'); wrap.appendChild(d); return d; }
  el('pf-aura');
  wrap.appendChild(print);
  el('pf-tape');

  var pinks = ['hsl(338 80% 58%)', 'hsl(345 88% 66%)', 'hsl(330 74% 70%)', 'hsl(350 82% 60%)', 'hsl(336 92% 76%)', 'hsl(0 80% 68%)'];
  /* [left %, top %, size px] around the card, a few poking over the corners */
  var spots = [
    [-6, 6, 26], [8, -7, 17], [30, -9, 14], [70, -8, 19], [93, -6, 15], [106, 8, 24],
    [-9, 30, 15], [108, 32, 17], [-8, 56, 22], [-4, 80, 16], [105, 68, 14],
    [-5, 100, 25], [20, 106, 15], [44, 108, 19], [66, 107, 14], [88, 106, 20]
  ];
  spots.forEach(function (sp, k) {
    var h = document.createElement('span');
    h.className = 'pf-heart';
    h.setAttribute('aria-hidden', 'true');
    h.style.left = sp[0] + '%'; h.style.top = sp[1] + '%';
    h.style.fontSize = sp[2] + 'px';
    h.style.color = pinks[k % pinks.length];
    h.style.animationDelay = (k * 0.27) + 's';
    var i = document.createElement('i');
    i.style.setProperty('--rot', (((k * 37) % 41) - 20) + 'deg');
    i.style.animationDelay = (k * 0.11) + 's';
    i.innerHTML = HEART;
    h.appendChild(i); wrap.appendChild(h);
  });
  [[-10, 18], [112, 14], [4, 92], [98, 90], [50, -12], [112, 52], [-12, 66]].forEach(function (sp, k) {
    var s = document.createElement('span');
    s.className = 'pf-spark'; s.setAttribute('aria-hidden', 'true');
    s.textContent = '\u2726';
    s.style.left = sp[0] + '%'; s.style.top = sp[1] + '%';
    s.style.fontSize = (12 + (k % 3) * 4) + 'px';
    s.style.animationDelay = (k * 0.37) + 's';
    wrap.appendChild(s);
  });
  var pin = el('pf-pin'); pin.innerHTML = HEART;

  /* now and then a heart floats up from the card */
  var calm = window.matchMedia && matchMedia('(prefers-reduced-motion: reduce)').matches;
  if (!calm) {
    clearInterval(window.pfT); var timer = window.pfT = setInterval(function () {
      if (document.hidden) return;
      var h = document.createElement('span');
      h.className = 'pf-rise';
      h.innerHTML = HEART;
      h.style.left = (15 + Math.random() * 70) + '%';
      h.style.top = (80 + Math.random() * 16) + '%';
      h.style.fontSize = (11 + Math.random() * 10) + 'px';
      h.style.color = pinks[Math.floor(Math.random() * pinks.length)];
      h.style.setProperty('--dx', (Math.random() * 70 - 35) + 'px');
      h.style.setProperty('--dy', (120 + Math.random() * 90) + 'px');
      h.style.setProperty('--r', (Math.random() * 50 - 25) + 'deg');
      var d = 3 + Math.random() * 1.6;
      h.style.setProperty('--dur', d + 's');
      wrap.appendChild(h);
      setTimeout(function () { if (h.parentNode) h.parentNode.removeChild(h); }, d * 1000 + 100);
    }, 1200);
    window.addEventListener('pagehide', function () { clearInterval(timer); });
  }
};
