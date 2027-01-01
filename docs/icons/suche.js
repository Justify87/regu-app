// Suche über Motive. Läuft unverändert im Entwurf und im Test.
const fold=s=>s.toLowerCase().replace(/ß/g,'ss').replace(/[äàâ]/g,'a').replace(/[öô]/g,'o').replace(/ü/g,'u').replace(/[éèê]/g,'e').replace(/ae/g,'a').replace(/oe/g,'o').replace(/ue/g,'u');
const STOP=new Set('und oder der die das den dem des ein eine einen mit fur von vom zum zur im in am an auf bei mal neu neue neues neuen alle alles jeden jede mein meine meinen the a my to for of and'.split(' ').map(fold));
/** Sagen wenig über das Motiv und zählen darum nur schwach. */
const WEAK=new Set('putzen reinigen sauber saubern machen wechseln tauschen prufen kontrollieren leeren kaufen holen abholen bringen wegbringen nehmen erneuern nachfullen schneiden waschen aufraumen sortieren bezahlen schreiben messen uben clean change check buy replace empty'.split(' '));
const words=s=>fold(s).split(/[^a-z0-9]+/).filter(Boolean);
/** Abstand in Tippfehlern (fehlend, zu viel, falsch, vertauscht), höchstens [max]. */
function typos(a,b,max){if(Math.abs(a.length-b.length)>max)return 99;let p2,p=[...Array(b.length+1).keys()];for(let i=1;i<=a.length;i++){const c=[i];for(let j=1;j<=b.length;j++){c[j]=Math.min(p[j]+1,c[j-1]+1,p[j-1]+(a[i-1]===b[j-1]?0:1));if(i>1&&j>1&&a[i-1]===b[j-2]&&a[i-2]===b[j-1])c[j]=Math.min(c[j],p2[j-2]+1)}p2=p;p=c}return p[b.length]}
const common=(a,b)=>{let i=0;while(i<a.length&&a[i]===b[i])i++;return i};
/** Wie gut passt ein getipptes Wort [q] zu einem Stichwort [w]? 0 bis 100. */
function fit(q,w){
 if(q===w)return 100;
 if(w.startsWith(q))return q.length>1?85-Math.min(10,w.length-q.length):q.length===1?50:0;
 const c=common(q,w);
 if(c>=4&&c>=Math.min(q.length,w.length)-2&&Math.abs(q.length-w.length)<=3)return 75;      // Beugung: pflanze, pflanzen
 if(w.length>=4&&q.startsWith(w))return 60;                                                  // Zusammengesetzt: fensterputzen
 if(w.length>=4&&q.endsWith(w))return 62;
 if(q.length>=4&&w.includes(q))return 50;
 if(q.length>=4){const max=q.length>=8?2:1;if(typos(q,w,max)<=max)return 45;if(w.length>q.length&&q.length>=5&&typos(q,w.slice(0,q.length),1)<=1)return 40}
 return 0}
function prepare(list){for(const m of list){m.name=words(m.n);m.keys=words(m.k)}return list}
function search(list,text){const all=words(text),qs=all.filter(q=>!STOP.has(q)&&(q.length>1||all.length===1));const use=qs.length?qs:all;if(!use.length)return[];const strong=use.filter(q=>!WEAK.has(q));
 const hits=list.map((m,i)=>{let s=0,n=0;for(const q of use){const weak=strong.length&&WEAK.has(q);const a=Math.max(0,...m.name.map(w=>fit(q,w)))*1.25,b=Math.max(0,...m.keys.map((w,k)=>fit(q,w)*(1-Math.min(k,8)*.012)));const v=Math.max(a,b);if(v>0&&!weak)n++;s+=v*(weak?.3:1)}return{m,i,s:strong.length?s*(n/strong.length):s}}).filter(h=>h.s>0).sort((a,b)=>b.s-a.s||a.i-b.i);
 const top=hits[0]?.s||0;return hits.filter(h=>h.s>=top*.45).map(h=>h.m)}
