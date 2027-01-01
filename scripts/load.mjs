// Run only against an isolated ERASM instance on loopback using erasm_qa_load.
import http from 'node:http'
import {randomBytes} from 'node:crypto'
import {execFileSync} from 'node:child_process'
import assert from 'node:assert/strict'

const n = 1000
const socket = process.env.QA_MYSQL_SOCKET
assert(socket && socket.startsWith('/'), 'Set QA_MYSQL_SOCKET to the isolated server socket')
const clients = Array.from({length:n}, () => new http.Agent({keepAlive:true,maxSockets:1}))
const password = randomBytes(20).toString('hex')
const prefix = 'qa'+randomBytes(4).toString('hex')
const phone = String(700000+Math.floor(Math.random()*200000))
function request(i,path,data,token,agent=clients[i]) {
  return new Promise((resolve,reject)=>{
    const body = data ? JSON.stringify(data) : ''
    const headers = token ? {Authorization:'Bearer '+token} : {}
    if(data) Object.assign(headers,{'Content-Type':'application/json','Content-Length':Buffer.byteLength(body)})
    const req=http.request({host:'127.0.0.1',port:18124,agent,path,method:data?'POST':'GET',headers},res=>{
      let text=''
      res.on('data',chunk=>text+=chunk)
      res.on('error',reject)
      res.on('end',()=>{
        if(res.statusCode>=300) return reject(Error(path+' '+res.statusCode))
        try {resolve(JSON.parse(text))} catch(e){reject(e)}
      })
    })
    req.on('error',reject)
    req.setTimeout(90000,()=>req.destroy(Error('timeout')))
    req.end(body)
  })
}
async function burst(label,fn){
  const start=performance.now()
  const pending=clients.map((_,i)=>fn(i).then(()=>performance.now()-start))
  const sent=Math.ceil(performance.now()-start)
  const results=await Promise.allSettled(pending)
  const times=results.filter(r=>r.status==='fulfilled').map(r=>r.value).sort((a,b)=>a-b)
  const ms=p=>Math.ceil(times[Math.ceil(times.length*p)-1])
  console.log({label,sent,p50:ms(.5),p95:ms(.95),max:ms(1),errors:n-times.length})
  if(times.length!==n) throw results.find(r=>r.status==='rejected').reason
}
try{
  await request(0,'/auth/register',{username:prefix,password,email:prefix+'@example.org',firstName:'Load',lastName:'Fixture',phone:phone+'9999'})
  const sql=`INSERT INTO employees(created_at,department,designation,email,employee_code,experience,first_name,joining_date,last_name,phone,role_id)
SELECT now(),'QA','Analyst',concat('${prefix}', n,'@example.org'),concat('${prefix}',n),2,'Load',curdate(),concat('User',n),concat('${phone}',lpad(n,4,'0')),role_id
FROM (WITH RECURSIVE nums(n) AS (SELECT 0 UNION ALL SELECT n+1 FROM nums WHERE n<999) SELECT n FROM nums) seq
join roles on role_name='EMPLOYEE';
insert into users(created_at,email,enabled,password,username,employee_id)
select now(),e.email,1,u.password,e.employee_code,e.employee_id from employees e join users u on u.username='${prefix}' where e.employee_code like '${prefix}%';`
  execFileSync('mysql',['--no-defaults','-uroot','-S',socket,'erasm_qa_load'],{input:sql})
  for(let i=0;i<n;i+=50)await Promise.all(clients.slice(i,i+50).map((_,j)=>request(i+j,'/auth/setup')))
  // A separate, already authenticated client measures responsiveness during the login burst.
  const probeAgent = new http.Agent({keepAlive:true,maxSockets:1})
  const observer=await request(n,'/auth/login',{username:prefix,password},null,probeAgent)
  const probes=[]
  let running=true
  const monitor=async()=>{
    while(running){
      await new Promise(resolve=>setTimeout(resolve,300))
      if(!running)break
      const start=performance.now()
      await request(n,'/me',null,observer.token,probeAgent)
      probes.push(Math.ceil(performance.now()-start))
    }
  }
  const sessions=[]
  const monitoring=monitor().catch(error=>error)
  try {
    await burst('login',async i=>{sessions[i]=await request(i,'/auth/login',{username:prefix+i,password})})
  } finally {
    running=false
    const error=await monitoring
    probeAgent.destroy()
    if(error) throw error
  }
  console.log({profileProbes:probes.length,slowestMs:Math.max(...probes)})
  assert.equal(new Set(sessions.map(s=>s.employeeId)).size,n)
  const paths=['/me','/me/employee-skills','/me/allocations','/me/timesheets']
  for(let round=0;round<4;round++)await burst('mixed '+round,i=>request(i,paths[(i+round)%4],null,sessions[i].token))
  await burst('timesheet write',i=>request(i,'/me/timesheets',{workDate:'2025-01-01',totalHours:8,billableHours:6,benchHours:2},sessions[i].token))
  await burst('verify',async i=>assert.equal((await request(i,'/me/timesheets',null,sessions[i].token)).length,1))
}finally{clients.forEach(c=>c.destroy())}
