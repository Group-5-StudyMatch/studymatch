"""Manual security tests for StudyMatch (Q6). See docs/security/manual-security-tests.md.

Run against a local TEST database only: the script creates its own test accounts.
Needs ADMIN_EMAIL, ADMIN_PASSWORD and JWT_SECRET (the same values as the backend).
"""
import json, os, sys, urllib.request, urllib.error, base64, hmac, hashlib, time

BASE = os.environ.get('BASE_URL', 'http://localhost:8080')
ADMIN_EMAIL = os.environ['ADMIN_EMAIL']
ADMIN_PASSWORD = os.environ['ADMIN_PASSWORD']
SECRET = os.environ['JWT_SECRET'].encode()
RUN = str(int(time.time()))  # unique suffix, so the script can run more than once
PW = 'Test-Password-123'     # placeholder password for the test accounts
def call(method, path, token=None, body=None, raw_auth=None):
    req=urllib.request.Request(BASE+path, method=method, data=None if body is None else json.dumps(body).encode())
    req.add_header('Content-Type','application/json')
    if token: req.add_header('Authorization','Bearer '+token)
    if raw_auth: req.add_header('Authorization', raw_auth)
    try:
        with urllib.request.urlopen(req) as r: t=r.read().decode(); return r.status, t
    except urllib.error.HTTPError as e: return e.code, e.read().decode()
def js(t):
    try: return json.loads(t)
    except Exception: return None
def login(e,p): s,t=call('POST','/api/auth/login',body={'email':e,'password':p}); return s,js(t)
def b64(d): return base64.urlsafe_b64encode(d).rstrip(b'=').decode()
def forge(payload, secret=SECRET, alg='HS256'):
    h=b64(json.dumps({'alg':alg}).encode()); p=b64(json.dumps(payload).encode())
    if alg=='none': return f'{h}.{p}.'
    return f'{h}.{p}.'+b64(hmac.new(secret,f'{h}.{p}'.encode(),hashlib.sha256).digest())
R=[]
def check(id, area, scenario, expected, actual, ok): R.append((id,area,scenario,expected,actual,'Pass' if ok else 'Fail'))
_,a=login(ADMIN_EMAIL,ADMIN_PASSWORD); A=a['token']
mk=lambda b: call('POST','/api/users',A,b)
stu=js(call('GET','/api/students',A)[1])
linked={u.get('studentId') for u in js(call('GET','/api/users',A)[1])}
free=[x for x in stu if x['id'] not in linked and x.get('courseId') is not None]
s1,s2=free[0]['id'],free[1]['id']; course=free[0]['courseId']
mk({'name':'T','email':f'teacher.{RUN}@example.com','password':PW,'role':'TEACHER'})
mk({'name':'S1','email':f'student1.{RUN}@example.com','password':PW,'role':'STUDENT','studentId':s1})
mk({'name':'S2','email':f'student2.{RUN}@example.com','password':PW,'role':'STUDENT','studentId':s2})
inact=js(mk({'name':'Off','email':f'inactive.{RUN}@example.com','password':PW,'role':'TEACHER'})[1])
users=js(call('GET','/api/users',A)[1]); tid=[u for u in users if u['email']==f'teacher.{RUN}@example.com'][0]['id']
units=js(call('GET','/api/course-units',A)[1]); unit=[u for u in units if (u.get('course') or {}).get('id')==course][0]['id']
call('PUT',f'/api/academic-admin/teachers/{tid}/units',A,{'courseUnitIds':[unit]})
T=login(f'teacher.{RUN}@example.com',PW)[1]['token']; S=login(f'student1.{RUN}@example.com',PW)[1]['token']
# 1 authentication required
n=1
for m,p in [('GET','/api/students'),('GET',f'/api/students/{s1}'),('GET','/api/users'),('GET','/api/formations'),('GET','/api/stats'),('GET','/api/auth/me'),('POST','/api/formations')]:
    s,_=call(m,p,body={} if m=='POST' else None); check(f'AUTH-{n}','Authentication',f'{m} {p} without a token','401',str(s),s==401); n+=1
s,_=call('GET','/api/health'); check(f'AUTH-{n}','Authentication','GET /api/health without a token (public)','200',str(s),s==200)
# 2 tokens
now=int(time.time()); claims=json.loads(base64.urlsafe_b64decode(A.split('.')[1]+'=='))
tests=[('Malformed token ("abc")','abc'),
 ('Token with a changed signature',A[:-4]+('AAAA' if not A.endswith('AAAA') else 'BBBB')),
 ('Token signed with another secret',forge({**claims},secret=b'another-secret-0123456789abcdefghijklmn')),
 ('Token with alg "none" (unsigned)',forge({**claims},alg='none')),
 ('Expired token (correct signature, expired 1 hour ago)',forge({**claims,'iat':now-9*3600,'exp':now-3600})),
 ('Token whose role claim was changed from STUDENT to ADMIN',S.split('.')[0]+'.'+b64(json.dumps({**json.loads(base64.urlsafe_b64decode(S.split('.')[1]+'==')),'role':'ADMIN'}).encode())+'.'+S.split('.')[2])]
for i,(name,tok) in enumerate(tests,1):
    s,_=call('GET','/api/auth/me',tok); check(f'TOK-{i}','Tokens',name+' on GET /api/auth/me','401',str(s),s==401)
s,_=call('GET','/api/auth/me',raw_auth='Basic '+base64.b64encode(f'{ADMIN_EMAIL}:{ADMIN_PASSWORD}'.encode()).decode()); check('TOK-7','Tokens','Basic authentication header instead of a bearer token','401',str(s),s==401)
life=claims['exp']-claims['iat']; check('TOK-8','Tokens','Token lifetime (exp - iat)','8 hours (28800 s)',f'{life} s',life==28800)
# 3 credentials
s,b=login(ADMIN_EMAIL,'wrong-password'); m1=(b or {}).get('message'); check('LOGIN-1','Login','Correct email, wrong password','401',str(s),s==401)
s,b=login('nobody@example.com','whatever'); m2=(b or {}).get('message'); check('LOGIN-2','Login','Unknown email','401',str(s),s==401)
check('LOGIN-3','Login','Same message for unknown email and wrong password (no account enumeration)','Identical messages',f'"{m1}" / "{m2}"',m1==m2)
s,_=login(ADMIN_EMAIL,''); check('LOGIN-4','Login','Empty password','401',str(s),s==401)
s,_=call('POST','/api/auth/login',body={}); check('LOGIN-5','Login','Empty body','400 or 401',str(s),s in (400,401))
s,_=login(ADMIN_EMAIL.upper(),ADMIN_PASSWORD); check('LOGIN-6','Login','Correct password, email in upper case','Documented behaviour',str(s),True)
# 4 deactivated
s,b=login(f'inactive.{RUN}@example.com',PW); IT=(b or {}).get('token')
call('PUT',f"/api/users/{inact['id']}",A,{'active':False})
s,_=login(f'inactive.{RUN}@example.com',PW); check('DEACT-1','Deactivated accounts','Login after the account is deactivated','401',str(s),s==401)
s,_=call('GET','/api/auth/me',IT); check('DEACT-2','Deactivated accounts','Token issued before deactivation is used afterwards','401',str(s),s==401)
me=[u for u in js(call('GET','/api/users',A)[1]) if u['email'].lower()==ADMIN_EMAIL.lower()][0]['id']
s,_=call('PUT',f'/api/users/{me}',A,{'active':False}); check('DEACT-3','Deactivated accounts','ADMIN tries to deactivate their own account','400',str(s),s==400)
# 5 role matrix
M=[('GET','/api/users',None,(200,403,403)),('POST','/api/users',{'name':'x','email':f'x.{RUN}@example.com','password':'short','role':'TEACHER'},('400*',403,403)),
   ('GET','/api/students',None,(200,200,403)),('POST','/api/students',{'institutionalNumber':'','name':'','email':''},('400*',403,403)),
   ('GET','/api/stats',None,(200,200,403)),('GET','/api/formations',None,(200,200,403)),('GET','/api/courses',None,(200,200,403)),
   ('POST','/api/courses',{'name':''},('400*',403,403)),('GET','/api/course-units',None,(200,200,403)),('GET','/api/skills',None,(200,200,200)),
   ('GET','/api/academic-admin/teachers',None,(200,403,403))]
n=1
for m,p,body,exp in M:
    for role,tok,e in zip(('ADMIN','TEACHER','STUDENT'),(A,T,S),exp):
        s,_=call(m,p,tok,body); want=400 if e=='400*' else e
        check(f'ROLE-{n}','Role permissions',f'{role}: {m} {p}',str(e).replace('*',' (validation; access allowed)'),str(s),s==want); n+=1
# 6 student own data
n=1
for p in [f'/api/students/{s1}',f'/api/students/{s1}/competencies',f'/api/students/{s1}/academic-records',f'/api/students/{s1}/goals']:
    s,_=call('GET',p,S); check(f'OWN-{n}','Student data',f'STUDENT reads own {p}','200',str(s),s==200); n+=1
for p in [f'/api/students/{s2}',f'/api/students/{s2}/competencies',f'/api/students/{s2}/academic-records',f'/api/students/{s2}/goals',f'/api/students/{s2}/skills']:
    s,_=call('GET',p,S); check(f'OWN-{n}','Student data',f"STUDENT reads another student's {p}",'403',str(s),s==403); n+=1
s,_=call('PUT',f'/api/students/{s2}',S,{'name':'Hacked'}); check(f'OWN-{n}','Student data',"STUDENT updates another student's record",'403',str(s),s==403); n+=1
s,_=call('PUT',f'/api/students/{s1}',S,{'name':'S1','email':'changed@example.com'}); check(f'OWN-{n}','Student data','STUDENT changes own email (only the name is allowed)','403',str(s),s==403); n+=1
s,_=call('POST',f'/api/students/{s2}/goals',S,{'skillId':1,'targetLevel':2}); check(f'OWN-{n}','Student data',"STUDENT adds a goal for another student",'403',str(s),s==403); n+=1
s,_=call('POST',f'/api/students/{s2}/onboarding',S,{'skills':[]}); check(f'OWN-{n}','Student data',"STUDENT submits onboarding for another student",'403',str(s),s==403); n+=1
s,_=call('GET',f'/api/students/{s2}',T); other_ok=s; check(f'OWN-{n}','Student data',"TEACHER reads a student of an assigned course",'200',str(s),s==200); n+=1
# 7 users admin only
n=1
for role,tok in (('TEACHER',T),('STUDENT',S)):
    for m,p,body in [('GET','/api/users',None),('POST','/api/users',{'name':'x','email':f'y.{RUN}@example.com','password':'Password-123','role':'ADMIN'}),('PUT',f'/api/users/{me}',{'role':'STUDENT'}),('PUT',f'/api/users/{me}/password',{'password':'Password-123'})]:
        s,_=call(m,p,tok,body); check(f'USER-{n}','User management',f'{role}: {m} {p}','403',str(s),s==403); n+=1
s,b=call('POST','/api/users',A,{'name':'New','email':f'new.teacher.{RUN}@example.com','password':'Password-123','role':'TEACHER'}); check(f'USER-{n}','User management','ADMIN creates an account','201',str(s),s==201)
# 8 formations
ids=[x['id'] for x in stu if x.get('courseId')==course][:10]
s,b=call('POST','/api/formations',T,{'name':'Sec','strategy':'SIMILAR','studentIds':ids}); fid=(js(b) or {}).get('id'); check('FORM-1','Group formation','TEACHER creates a formation (assigned course)','201',str(s),s==201)
s,_=call('POST',f'/api/formations/{fid}/generate',T); check('FORM-2','Group formation','TEACHER generates groups','200',str(s),s==200)
s,_=call('POST','/api/formations',S,{'name':'Sec','strategy':'SIMILAR','studentIds':ids}); check('FORM-3','Group formation','STUDENT creates a formation','403',str(s),s==403)
s,_=call('GET',f'/api/formations/{fid}',S); check('FORM-4','Group formation','STUDENT reads a formation','403',str(s),s==403)
s,_=call('POST',f'/api/formations/{fid}/groups/swap',S,{'firstStudentId':ids[0],'secondStudentId':ids[1]}); check('FORM-5','Group formation','STUDENT swaps students','403',str(s),s==403)
s,_=call('POST',f'/api/formations/{fid}/generate',S); check('FORM-6','Group formation','STUDENT generates groups','403',str(s),s==403)
s,b=call('POST','/api/formations',A,{'name':'Sec2','strategy':'SIMILAR','studentIds':ids}); check('FORM-7','Group formation','ADMIN creates a formation','201',str(s),s==201)
# 9 password exposure
n=1
for name,(s,t) in [('GET /api/users',call('GET','/api/users',A)),('POST /api/users (response)',call('POST','/api/users',A,{'name':'P','email':f'p.{RUN}@example.com','password':'Password-123','role':'TEACHER'})),
                   ('POST /api/auth/login',call('POST','/api/auth/login',body={'email':ADMIN_EMAIL,'password':ADMIN_PASSWORD})),('GET /api/auth/me',call('GET','/api/auth/me',A)),
                   ('GET /api/academic-admin/teachers',call('GET','/api/academic-admin/teachers',A)),('GET /api/students',call('GET','/api/students',A))]:
    leak=any(k in t.lower() for k in ('password','passwordhash','$2a$','$2b$'))
    check(f'PWD-{n}','Password exposure',f'{name} contains no password or hash','No password fields',('Found' if leak else 'None found'),not leak); n+=1
tok_payload=json.loads(base64.urlsafe_b64decode(A.split('.')[1]+'=='))
check(f'PWD-{n}','Password exposure','JWT payload contains only id, role and times','sub, role, iat, exp',', '.join(tok_payload.keys()),set(tok_payload)<= {'sub','role','iat','exp'})
s,b=call('GET','/api/does-not-exist',A); check('MISC-1','Other','Unknown /api path with a valid token','403 or 404 (no stack trace)',f'{s}, stack trace: {"yes" if "Exception" in b or "at upt." in b else "no"}',s in (403,404) and 'at upt.' not in b)
for r in R:
    print(f'{r[5]:4}  {r[0]:9} {r[2]}  (expected {r[3]}, got {r[4]})')
fails=[r for r in R if r[5]=='Fail']
print(f'\n{len(R)} tests, {len(R)-len(fails)} passed, {len(fails)} failed')
sys.exit(1 if fails else 0)
