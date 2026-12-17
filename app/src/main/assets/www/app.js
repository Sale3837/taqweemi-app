
(function(){try{var th=localStorage.getItem('tqw_th');if(th)document.documentElement.classList.add('th-'+th);var fs=localStorage.getItem('tqw_fs');if(fs)document.documentElement.style.setProperty('--qfs',fs+'px')}catch(e){}})();
(function(){try{var t=localStorage.getItem('tqw_theme');if(t==='dark'||(!t&&window.matchMedia&&matchMedia('(prefers-color-scheme: dark)').matches))document.documentElement.classList.add('tqw-dark')}catch(e){}})();
var TQW=(function(){
var ar=function(n){return String(n).replace(/\d/g,function(x){return '٠١٢٣٤٥٦٧٨٩'[x]})};
var C=[['الرياض',24.7136,46.6753],['جدة',21.4858,39.1925],['مكة المكرمة',21.4225,39.8262],['المدينة المنورة',24.4672,39.6024],['الدمام',26.4207,50.0888],['الخبر',26.2172,50.1971],['الظهران',26.2361,50.0393],['الأحساء',25.3833,49.5864],['القطيف',26.5196,50.0115],['الجبيل',27.0046,49.6460],['الطائف',21.2703,40.4158],['بريدة',26.3260,43.9750],['عنيزة',26.0840,43.9940],['حائل',27.5114,41.7208],['تبوك',28.3835,36.5662],['أبها',18.2164,42.5053],['خميس مشيط',18.3060,42.7290],['جازان',16.8892,42.5511],['نجران',17.4924,44.1277],['الباحة',20.0129,41.4677],['ينبع',24.0895,38.0618],['سكاكا',29.9697,40.2064],['عرعر',30.9753,41.0381],['حفر الباطن',28.4328,45.9708],['الخرج',24.1556,47.3346],['المجمعة',25.9036,45.3456]];
var N=['الفجر','الشروق','الظهر','العصر','المغرب','العشاء'];
var rad=x=>x*Math.PI/180,deg=x=>x*180/Math.PI;
var dsin=x=>Math.sin(rad(x)),dcos=x=>Math.cos(rad(x)),dtan=x=>Math.tan(rad(x));
var fix=(a,b)=>{a=a-b*Math.floor(a/b);return a<0?a+b:a};
function julian(y,m,d){if(m<=2){y--;m+=12}var A=Math.floor(y/100),B=2-A+Math.floor(A/4);return Math.floor(365.25*(y+4716))+Math.floor(30.6001*(m+1))+d+B-1524.5}
function times(y,m,d,lat,lng,ram){
 var jd=julian(y,m,d)-lng/(15*24);
 var sp=t=>{var D=jd+t-2451545,g=fix(357.529+0.98560028*D,360),q=fix(280.459+0.98564736*D,360),L=fix(q+1.915*dsin(g)+0.020*dsin(2*g),360),e=23.439-0.00000036*D;
  var RA=fix(deg(Math.atan2(dcos(e)*dsin(L),dcos(L)))/15,24);return{dec:deg(Math.asin(dsin(e)*dsin(L))),eq:q/15-RA}};
 var mid=t=>fix(12-sp(t).eq,24);
 var at=(a,t,dir)=>{var dc=sp(t).dec,n=mid(t);var T=deg(Math.acos((-dsin(a)-dsin(dc)*dsin(lat))/(dcos(dc)*dcos(lat))))/15;return n+dir*T};
 var fj=at(18.5,5/24,-1),sr=at(0.833,6/24,-1),dh=mid(12/24);
 var dcA=sp(13/24).dec,aa=-deg(Math.atan(1/(1+dtan(Math.abs(lat-dcA)))));
 var as=at(aa,13/24,1),mg=at(0.833,18/24,1);
 var adj=3-lng/15;
 var r=[fj,sr,dh,as,mg].map(x=>x+adj);r.push(r[4]+(ram?2:1.5));
 return r.map(h=>Date.UTC(y,m-1,d,0,0,0)-3*3600e3+Math.ceil(h*60)*60e3);
}

var F=new Intl.DateTimeFormat('en-u-ca-islamic-umalqura-nu-latn',{day:'numeric',month:'numeric',year:'numeric',timeZone:'UTC'});
var toH=function(t){var o={};F.formatToParts(new Date(t)).forEach(function(x){if(x.type==='day')o.d=+x.value;if(x.type==='month')o.m=+x.value;if(x.type==='year')o.y=parseInt(x.value,10)});return o};
var TD=function(){var k=new Date(Date.now()+3*3600e3);return Date.UTC(k.getUTCFullYear(),k.getUTCMonth(),k.getUTCDate(),12)};
var city=function(){try{var o=JSON.parse(localStorage.getItem('tqw_city'));if(o&&o.i!=null&&C[o.i])return C[o.i];if(o&&o[1])return [o[0],o[1],o[2]]}catch(e){}return C[0]};
var PT=function(t,L){var g=new Date(t);return times(g.getUTCFullYear(),g.getUTCMonth()+1,g.getUTCDate(),L[1],L[2],toH(t).m===9)};
var get=function(k,d){try{var v=localStorage.getItem('tqw_n_'+k);return v===null?d:v==='1'}catch(e){return d}};
var at=function(t,h,m){return t-12*3600e3+(h-3)*3600e3+m*60e3};
var NAMES=['الفجر','الشروق','الظهر','العصر','المغرب','العشاء'];
function build(){
 var T=TD(),L=city(),G={};
 var pr=[];if(get('adhan',false)){for(var d=0;d<30;d++){var tt=PT(T+d*864e5,L);[0,2,3,4,5].forEach(function(i){if(get('p'+i,true))pr.push({id:1000+d*10+i,t:tt[i],title:'🕌 حان الآن وقت أذان '+NAMES[i],body:(i===0?'الصلاة خير من النوم · ':'حيّ على الصلاة · ')+'حسب توقيت '+L[0],ch:'adhan'})})}}G.adhan=pr;
 var sal=[],cit=[];var k=new Date(T);for(var mo=0;mo<12;mo++){var y=k.getUTCFullYear(),m=k.getUTCMonth()+mo;
  var s=Date.UTC(y,m,27,12),w=new Date(s).getUTCDay();if(w===5)s-=864e5;if(w===6)s+=864e5;if(get('salary',false))sal.push({id:3000+mo,t:at(s,8,0),title:'اليوم موعد الراتب 💰',body:'راتب موظفي الدولة',ch:'rem'});
  var c=Date.UTC(y,m,10,12),w2=new Date(c).getUTCDay();if(w2===5)c-=864e5;if(w2===6)c+=864e5;if(get('citizen',false))cit.push({id:3100+mo,t:at(c,8,0),title:'اليوم موعد حساب المواطن',body:'دعم حساب المواطن',ch:'rem'})}
 G.salary=sal;G.citizen=cit;
 var kh=[];if(get('kahf',false)){var f=T;while(new Date(f).getUTCDay()!==5)f+=864e5;for(var i=0;i<8;i++)kh.push({id:3200+i,t:at(f+i*7*864e5,8,0),title:'سورة الكهف ويوم الجمعة',body:'اقرأ سورة الكهف وأكثر من الصلاة على النبي ﷺ',ch:'rem'})}G.kahf=kh;
 var ad=[];if(get('adhkar',false)){for(var j=0;j<30;j++){var q=PT(T+j*864e5,L);ad.push({id:3300+j*2,t:q[0]+20*60e3,title:'أذكار الصباح',body:'وقت أذكار الصباح',ch:'rem'});ad.push({id:3301+j*2,t:q[3]+20*60e3,title:'أذكار المساء',body:'وقت أذكار المساء',ch:'rem'})}}G.adhkar=ad;
 var bd=[];if(get('beed',false)){var n=0;for(var t=T;t<T+400*864e5&&n<12;t+=864e5){var h=toH(t);if(h.d===12&&h.m!==8&&h.m!==9){bd.push({id:3400+n,t:at(t,20,0),title:'بكرة أول الأيام البيض',body:'صيام ١٣ و١٤ و١٥ من الشهر الهجري',ch:'rem'});n++}}}G.beed=bd;
 var rm=[];if(get('ramadan',true)){var r1=0,e1=0;for(var t2=T;t2<T+400*864e5;t2+=864e5){var h2=toH(t2);if(!r1&&h2.m===9&&h2.d===1)r1=t2;if(!e1&&h2.m===10&&h2.d===1)e1=t2;if(r1&&e1)break}if(r1)rm.push({id:3500,t:at(r1-864e5,20,0),title:'بكرة أول أيام رمضان (حسب أم القرى)',body:'تابع إعلان المحكمة العليا',ch:'rem'});if(e1)rm.push({id:3501,t:at(e1-864e5,20,0),title:'بكرة عيد الفطر (حسب أم القرى)',body:'تابع إعلان المحكمة العليا',ch:'rem'})}G.ramadan=rm;
 var ho=[];if(get('holidays',false)){[['2027-01-07','إجازة منتصف العام'],['2027-02-18','إجازة يوم التأسيس'],['2027-02-25','إجازة عيد الفطر'],['2027-05-06','إجازة عيد الأضحى'],['2027-06-24','الإجازة الصيفية']].forEach(function(x,i){var a=x[0].split('-');ho.push({id:3600+i,t:at(Date.UTC(+a[0],a[1]-1,+a[2],12),18,0),title:'بكرة تبدأ '+x[1],body:'حسب التقويم الدراسي ١٤٤٨',ch:'rem'})})}G.holidays=ho;
 var wr=[];try{var W=JSON.parse(localStorage.getItem('tqw_wird')||'null');if(W&&W.done.length<W.D&&get('wirdrem',true)){var tm=(localStorage.getItem('tqw_wird_time')||'21:00').split(':');for(var x=0;x<30;x++)wr.push({id:3700+x,t:at(T+x*864e5,+tm[0],+tm[1]),title:'وردك اليوم بانتظارك 📖',body:'دقائق مع القرآن تنوّر يومك، اكسب الأجر 🤍',ch:'rem'})}}catch(e){}G.wird=wr;
 var fa=[];if(get('fast',false)){for(var y2=0;y2<60;y2++){var tt2=T+y2*864e5,wd2=new Date(tt2).getUTCDay(),hh=toH(tt2+864e5);if((wd2===0||wd2===3)&&hh.m!==9)fa.push({id:3800+y2,t:at(tt2,20,0),title:'بكرة '+(wd2===0?'الاثنين':'الخميس')+' — صيام سنة 🌙',body:'لا تنسَ نية الصيام والسحور',ch:'rem'})}}G.fast=fa;
 return G}
function sync(){if(!window.Android)return;try{var G=build();for(var k in G)Android.scheduleGroup(k,JSON.stringify(G[k]));var L=city(),T=TD(),p=[];for(var d=0;d<3;d++){var tt=PT(T+d*864e5,L);[0,2,3,4,5].forEach(function(i){p.push([NAMES[i],tt[i]])})}Android.setWidget(JSON.stringify({city:L[0],prayers:p}))}catch(e){}}
function share(text,canvas){try{if(window.Android&&Android.shareImage&&canvas){Android.shareImage(canvas.toDataURL('image/png'),text);return}if(window.Android&&Android.shareText){Android.shareText(text);return}}catch(e){}
 if(canvas&&navigator.canShare){canvas.toBlob(function(b){var f=new File([b],'taqweemi.png',{type:'image/png'});if(navigator.canShare({files:[f]}))navigator.share({files:[f],text:text}).catch(function(){});else navigator.share({text:text}).catch(function(){})});return}
 if(navigator.share){navigator.share({text:text}).catch(function(){});return}location.href='https://wa.me/?text='+encodeURIComponent(text)}
return {sync:sync,get:get,C:C,city:city,ar:ar,PT:PT,TD:TD,toH:toH,N:N,share:share};
})();

var TQWP=(function(){
var K='tqw_prog',day=function(){var k=new Date(Date.now()+3*3600e3);return k.toISOString().slice(0,10)};
var ld=function(){try{return JSON.parse(localStorage.getItem(K))||{}}catch(e){return {}}},sv=function(o){try{localStorage.setItem(K,JSON.stringify(o))}catch(e){}};
var PTS={dkm:5,dke:5,dkp:3,dks:5,tsb:3,hifz:20,chal:50,wird:10,khatma:100};
var LV=[[0,'مبتدئ','🌱'],[50,'مثابر','✨'],[150,'محافظ','🌙'],[350,'مداوم','⭐'],[700,'قدوة','💎'],[1200,'من أهل القرآن','👑']];
function log(t){var o=ld(),d=day();o.l=o.l||{};o.l[d]=o.l[d]||[];if(o.l[d].indexOf(t)>=0)return false;o.l[d].push(t);o.p=(o.p||0)+(PTS[t]||0);o.n=o.n||{};o.n[t]=(o.n[t]||0)+1;sv(o);return true}
function streak(f){var o=ld(),l=o.l||{},n=0,t=Date.now()+3*3600e3;var has=function(d){var a=l[d]||[];return a.some(f)};
 if(!has(new Date(t).toISOString().slice(0,10)))t-=864e5;
 while(has(new Date(t).toISOString().slice(0,10))){n++;t-=864e5}return n}
function level(){var p=ld().p||0,i=0;for(var j=0;j<LV.length;j++)if(p>=LV[j][0])i=j;var nx=LV[i+1];return {p:p,i:i,name:LV[i][1],ic:LV[i][2],next:nx?nx[0]:null,nextName:nx?nx[1]:null,from:LV[i][0],all:LV}}
function count(t){return (ld().n||{})[t]||0}
function today(){return (ld().l||{})[day()]||[]}
function days(){return ld().l||{}}
function add(t,pts){var o=ld();o.p=(o.p||0)+pts;o.n=o.n||{};o.n[t]=(o.n[t]||0)+1;sv(o)}
return {log:log,streak:streak,level:level,count:count,today:today,day:day,days:days,add:add}})();
document.addEventListener('DOMContentLoaded',function(){
 var m=document.querySelector('.ab .mode');if(m){var s=function(){m.textContent=document.documentElement.classList.contains('tqw-dark')?'☀':'☾'};s();m.onclick=function(){var d=document.documentElement.classList.toggle('tqw-dark');try{localStorage.setItem('tqw_theme',d?'dark':'light')}catch(e){}s()}}
 var b=document.querySelector('.ab .back');if(b)b.onclick=function(e){e.preventDefault();if(history.length>1)history.back();else location.href='index.html'};
 setTimeout(TQW.sync,400);
});
