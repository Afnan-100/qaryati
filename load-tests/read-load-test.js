import http from 'k6/http';
import { check, sleep } from 'k6';
export const options = { stages: [{duration:'15s',target:20},{duration:'30s',target:50},{duration:'15s',target:0}], thresholds:{http_req_duration:['p(95)<500'],http_req_failed:['rate<0.01'],checks:['rate>0.99']} };
export default function(){ const r=http.get((__ENV.BASE_URL || 'http://localhost:8080')+(__ENV.READ_PATH || '/api/v1/villages?page=0&size=20')); check(r,{'read status 200':r=>r.status===200}); sleep(1); }
