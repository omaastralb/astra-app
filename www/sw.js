const C='astra-app-v4';self.addEventListener('install',e=>{e.waitUntil(caches.open(C).then(c=>c.addAll(['./','index.html','manifest.webmanifest','icon-192.png','apple-touch-icon.png'])).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!=C).map(x=>caches.delete(x)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{if(e.request.method!='GET')return;e.respondWith(fetch(e.request).then(r=>{const c=r.clone();caches.open(C).then(x=>x.put(e.request,c));return r}).catch(()=>caches.match(e.request)))});
/* push notifications (iPhone Home Screen app, Android browser) */
self.addEventListener('push',e=>{let m={};try{m=e.data?e.data.json():{}}catch(x){}
 const o={body:m.bo||'',tag:m.tg||m.ti||'astra',renotify:true,icon:'icon-192.png',badge:'icon-192.png',data:{tp:m.tp||null},dir:m.rtl?'rtl':'ltr',lang:m.rtl?'ar':'en'};
 if(m.ac&&m.ac.length)o.actions=m.ac.slice(0,2).map(a=>({action:a.id,title:a.l}));
 e.waitUntil(self.registration.showNotification((m.ss?m.ss+' · ':'')+(m.ti||'Astra'),o))});
self.addEventListener('notificationclick',e=>{e.notification.close();const tp=(e.notification.data||{}).tp,ac=e.action&&e.action!='open'?e.action:'';
 e.waitUntil(self.clients.matchAll({type:'window',includeUncontrolled:true}).then(L=>{if(L.length){const c=L[0];c.postMessage({astraTap:tp,ac});return c.focus()}
  return self.clients.openWindow('./#tap='+encodeURIComponent(JSON.stringify({tp,ac})))}))});
