import http from 'k6/http';
import { check, sleep } from 'k6';
export const options={vus:10,duration:'30s',thresholds:{http_req_duration:['p(95)<800'],http_req_failed:['rate<0.05'],checks:['rate>0.95']}};
export function setup(){if(__ENV.ALLOW_WRITES!=='yes'||!(__ENV.AUTH_TOKEN||__ENV.BASIC_AUTH)||!__ENV.RUN_ID) throw new Error('Use a disposable database, ALLOW_WRITES=yes, RUN_ID and authentication');}
export default function(){const id=`${__ENV.RUN_ID}-${__VU}-${__ITER}`; const payload=__ENV.WRITE_PAYLOAD?JSON.parse(__ENV.WRITE_PAYLOAD.replace(/__ID__/g,id)):{nameAr:`قرية اختبار ${id}`,nameEn:`Test Village ${id}`,governorate:'نابلس'}; const headers={'Content-Type':'application/json',Authorization:__ENV.AUTH_TOKEN?`Bearer ${__ENV.AUTH_TOKEN}`:`Basic ${__ENV.BASIC_AUTH}`}; const r=http.post((__ENV.BASE_URL||'http://localhost:8080')+(__ENV.WRITE_PATH||'/api/v1/villages'),JSON.stringify(payload),{headers}); check(r,{'write status 200 or 201':r=>[200,201].includes(r.status)}); sleep(1);}
