"""Regenerate the editable vector diagrams with Python 3."""
from pathlib import Path
from html import escape
out=Path(__file__).parent/'diagrams'
def start(h):
 global s
 s=[f'<svg xmlns="http://www.w3.org/2000/svg" width="900" height="{h}" viewBox="0 0 900 {h}"><defs><marker id="a" markerWidth="9" markerHeight="8" refX="8" refY="4" orient="auto"><path d="M0 0L8 4L0 8" stroke="#326075" fill="none"/></marker></defs>']
def save(name):
 (out/(name+'.svg')).write_text('\n'.join(s+['</svg>']),encoding='utf8')
def line(x,y,u,v,arrow=True,dash=False):
 s.append(f'<path d="M{x} {y}L{u} {v}" stroke="#326075" stroke-width="1.7" fill="none" '+('marker-end="url(#a)" ' if arrow else '')+('stroke-dasharray="6 4"' if dash else '')+'/>')
def txt(x,y,t,z=18,c='#16324a',b=False):
 s.append(f'<text x="{x}" y="{y}" text-anchor="middle" font-family="Arial, sans-serif" font-size="{z}" fill="{c}" font-weight="{700 if b else 400}">{escape(t)}</text>')
def box(x,y,w,title,*rows):
 h=42+len(rows)*26
 s.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="#eff7f7" stroke="#347781"/>')
 txt(x+w/2,y+26,title,18,'#006863',True)
 for i,r in enumerate(rows):txt(x+w/2,y+55+i*26,r,16)
stories=[
('Guest','Submit name and password','Check trimmed name and length','Save account with salted hash','Blank, short or duplicate → reject registration'),
('Guest','Send credentials','Verify the stored secret','Open a personal session','Wrong credentials → remain a guest'),
('Member','Request sign-out','Clear the session identity','Return to guest commands','Guest requests private data → require sign-in'),
('Member','Propose a board name','Check 1–40 characters and uniqueness','Return new board ID','Invalid or reused name → keep boards unchanged'),
('Member','Request board summary','Count open tasks per owned board','Show ID, name and count','No boards → show empty state'),
('Member','Select a board ID','Check ownership and all tasks','Remove empty board','Any task, even completed → retain board'),
('Member','Send board, title, priority and due date','Validate fields and board access','Create pending task with ID','Invalid title, priority or date → no insertion'),
('Member','Select a board','Find its tasks after access check','Show task details and status','Empty board → show empty state'),
('Member','Supply task ID and revisions','Validate a pending task replacement','Save all changes together','Done or invalid revision → preserve original'),
('Member','Choose task and target status','Compare with current status','Save new status for next count','Same status → reject request'),
('Member','Select task for removal','Check ownership and obtain confirmation','Receive confirmation and remove the task','Cancel → leave the task in its board'),
('Member','Request overdue work','Filter pending tasks due before today','Show by date then ID with board name','No matches → show empty state')]
objects=['Credentials','Credentials','Session','Board name','Board summary','Board ID','Task details','Board ID','Task revision','Target status','Task ID','Overdue query']
alternatives=[
 [('Blank name or short password','Reject input'),('Name already in use','Keep existing account')],
 [('Missing name or incorrect secret','Remain signed out')],
 [('No active session','Require login')],
 [('Length outside 1–40','Reject name'),('Duplicate within account','Keep boards unchanged')],
 [('No owned boards','Show empty message')],
 [('Board contains any task','Explain why removal failed')],
 [('Bad title or priority','Reject task'),('Invalid or past deadline','Do not insert')],
 [('No tasks in board','Show empty message')],
 [('Invalid proposed fields','Discard all edits'),('Task already complete','Preserve old task')],
 [('Status already set','Keep current status'),('Unknown menu value','Reject status')],
 [('Confirmation withheld','Retain task')],
 [('No qualifying deadlines','Show empty message')]]
def route(y,tag,left,action,work,verb,right,alt=False):
 color='#8b401f' if alt else '#145361'
 txt(450,y+17,tag,17,color,True)
 for x,w,t in [(3,155,left),(309,282,work),(730,167,right)]:
  s.append(f'<rect x="{x}" y="{y+39}" width="{w}" height="55" rx="4" fill="white" stroke="{color}" stroke-width="1.6"/>')
  txt(x+w/2,y+72,t,17,color,True)
 for x,u,t in [(158,309,action),(591,730,verb)]:
  line(x,y+72,u,y+72);txt((x+u)/2,y+60,t,16)
for i,(actor,a,b,c,d) in enumerate(stories,1):
 paths=alternatives[i-1]
 start(243+len(paths)*111)
 route(0,'MAIN   /   '+a,actor,'1. provides',objects[i-1],'2. to','Rooz')
 route(111,b,'Rooz','3. returns',['Account created','Active session','Guest access','Board ID','Boards and counts','Removal result','New pending task','Task records','Updated task','Status result','Confirmed removal','Sorted tasks'][i-1],'4. to',('Guest' if i in (1,3) else 'Member'))
 for j,(reason,result) in enumerate(paths):
  route(230+j*111,'ALTERNATIVE '+str(j+1)+'   /   '+reason,'Rooz','A1. reports',result,'A2. to',('Guest' if i==3 else actor),True)
 save('story%02d'%i)
start(680)
box(10,12,375,'«entity» Account','name : String {key}','secret : Secret','Account(String, Secret)')
box(525,12,365,'«value» Secret','salt, digest : String','create(String) : Secret','matches(String) : boolean')
line(385,70,525,70);txt(401,59,'1');txt(510,59,'1')
box(10,222,375,'«entity» Board','id : long   /   owner : String','name : BoardName','Board(long, String, BoardName)')
box(525,222,365,'«value» BoardName','value : String','BoardName(String)')
line(385,276,525,276);txt(401,265,'1');txt(510,265,'1')
line(190,132,190,222,False);txt(214,157,'1');txt(222,207,'0..*')
box(10,440,460,'«entity» Task','id, board : long   /   title : Title','priority : Priority   /   due : LocalDate [0..1]','done : boolean','status(boolean) : Task','overdue(LocalDate) : boolean','revise(Title, Priority, LocalDate) : Task')
line(190,342,190,440,False);txt(214,367,'1');txt(222,425,'0..*')
box(575,392,315,'«value» Title','value : String','Title(String)')
box(575,555,315,'«enum» Priority','LOW   MEDIUM   HIGH')
for y in [465,586]:line(470,y,575,y);txt(485,y-10,'1');txt(560,y-10,'1')
save('domain')

# Application classes and constructor dependencies
start(815)
box(295,5,310,'Main','+ main(String[]) : void')
line(450,73,450,119,True,True)
box(295,119,310,'Terminal','− input : Scanner','+ Terminal(Access, Planner)','+ run() : void')
line(295,184,190,258);line(605,184,668,258)
box(4,258,375,'Access','− current : String','+ Access(Accounts)','+ register(String, String) : void','+ login(String, String) : void','+ logout() : void','+ owner() : String')
box(4,520,375,'«interface» Identity','+ owner() : String')
line(190,456,190,501,False,True)
s.append('<path d="M180 501 L190 520 L200 501 Z" fill="white" stroke="#326075"/>')
box(443,258,453,'Planner','− clock : Clock   /   − access : Identity','− boards : Boards   /   − tasks : Tasks','+ Planner(Identity, Clock, Boards, Tasks)','+ create(String) : Board','+ summary() : List<Summary>','+ drop(long) : void','+ items(long) : List<Task>','+ task(long) : Task','+ add(long, String, String, String) : Task','+ edit(long, String, String, String) : void','+ status(long, boolean) : void','+ delete(long, boolean) : void','+ overdue() : List<Late>')
line(443,552,379,552)
box(4,691,375,'«record» Summary','board : Board   /   pending : long')
box(443,691,453,'«record» Late','board : Board   /   task : Task')
line(669,638,669,691,True,True);line(490,638,333,691,True,True)
save('classes')

start(620)
for y,service,port,ops,store in [
 (10,'Access','Accounts',['find(String) : Optional<Account>','insert(Account) : void'],'Map<String, Account>'),
 (190,'Planner','Boards',['find(long) : Optional<Board>','owned(String) : List<Board>','create(String, BoardName) : Board','remove(long) : void'],'Map<Long, Board>'),
 (400,'Planner','Tasks',['find(long) : Optional<Task>','in(long) : List<Task>','create(long, Title, Priority, LocalDate) : Task','replace(Task) : void','remove(long) : void'],'Map<Long, Task>')]:
 box(5,y+22,125,service)
 box(205,y,405,'«interface» '+port,*ops)
 box(665,y+10,230,'Memory'+port,store)
 line(130,y+44,205,y+44)
 line(665,y+44,627,y+44,False,True)
 s.append(f'<path d="M627 {y+35}L610 {y+44}L627 {y+53}Z" fill="white" stroke="#326075"/>')
save('ports')

start(475)
box(280,5,340,'n : Account','name = n','secret = «redacted»')
for x,name,key in [(20,'Lab',1),(480,'Trip',3)]:
 box(x,172,400,name.lower()+' : Board',f'id = {key}   /   owner = n','name = '+name)
 line(450,99,x+200,172,False)
 box(x,334,400,'t'+str(1 if key==1 else 2)+' : Task','id = '+('1' if key==1 else '2')+f'   /   board = {key}   /   title = x','priority = '+('HIGH' if key==1 else 'LOW'),'due = 2032-02-'+('29' if key==1 else '28')+'   /   done = false')
 line(x+200,266,x+200,334,False)
s=[v.replace('<text ', '<text text-decoration="underline" ') if ' : ' in v else v for v in s]
save('objects')

def dot(x,y,end=False):
 if end:s.append(f'<circle cx="{x}" cy="{y}" r="14" fill="white" stroke="#16324a" stroke-width="2"/>')
 s.append(f'<circle cx="{x}" cy="{y}" r="9" fill="#16324a"/>')
start(835)
dot(250,14);line(250,23,250,51)
box(50,51,400,'Read task ID after sign-in')
line(250,93,250,129)
for i,(label,fail) in enumerate([('Owned task?','Show missing item'),('Valid changes?','Keep original values'),('Pending?','Reject completed task')]):
 y=180+204*i
 s.append(f'<path d="M250 {y-51}l150 51 -150 51 -150 -51Z" fill="#fff3dc" stroke="#976c30"/>')
 txt(250,y+6,label)
 line(400,y,553,y);txt(475,y-10,'[no]')
 box(553,y-21,265,fail)
 line(818,y,855,y);dot(870,y,True)
 line(250,y+51,250,y+90);txt(297,y+75,'[yes]')
 box(50,y+90,400,['Show task and read edits','Call Task.revise with validated fields','Save replacement once'][i])
 if i<2:line(250,y+132,250,y+153)
line(250,720,250,764);dot(250,779,True)
save('activity')

start(465)
for x,y,t in [(5,10,'app'),(341,10,'cli'),(341,170,'service'),(680,170,'model'),(5,350,'memory'),(341,350,'port')]:
 box(x,y,210,'«component» '+t)
for edge in [(215,31,341,31),(110,52,110,350),(446,52,446,170),(215,52,341,170),(551,191,680,191),(446,212,446,350),(215,371,341,371),(551,371,785,212),(551,52,785,170)]:
 line(*edge,True,True)
line(106,392,106,431,False,True)
line(106,431,866,431,False,True)
line(866,431,866,212,True,True)
save('components')
start(393)
s.append('<rect x="10" y="5" width="880" height="380" fill="#f3f6fa" stroke="#16324a"/><rect x="340" y="78" width="510" height="266" fill="white" stroke="#326075"/>')
txt(450,43,'«device» Personal computer',22)
txt(595,112,'«execution environment» Java 17 JVM',19)
box(37,161,245,'Terminal','UTF-8 stdin / stdout')
box(388,149,410,'«artifact» build/main/*.class','app.Main')
line(282,193,388,193)
box(388,260,410,'JVM heap','Accounts, boards, tasks and session')
line(593,217,593,260)
save('deployment')

start(615)
for x,title in zip([85,320,565,810],[':Terminal',':Planner',':MemoryTasks',':MemoryBoards']):
 box(x-83,5,166,title);line(x,47,x,610,False,True)
for i,(a,b,t) in enumerate([(85,320,'drop(3)'),(320,810,'find(3) after owner()'),(810,320,'Optional<Board>'),(320,565,'in(3)'),(565,320,'empty list'),(320,810,'remove(3)'),(810,320,'return'),(320,85,'success')]):
 y=104+i*65
 line(a,y,b,y,True,b<a)
 txt((a+b)/2,y-9,str(i+1)+'. '+t,17,'#006863',True)
save('sequence')

start(420)
route(0,'SIGNED OUT   /   commands 4–12','Guest','1. requests','Private operation','2. to','Rooz')
route(102,'','Rooz','3. requires','New login','4. from','Guest')
route(209,'MISSING OR FOREIGN ITEM   /   commands 6–11','Member','1. submits','Board or task ID','2. to','Rooz',True)
route(310,'','Rooz','3. reports','Item not found','4. to','Member',True)
save('guard')

start(580)
box(274,6,352,'RuntimeException')
def inherit(x,y,u,v):
 line(x,y,u,v+16,False)
 s.append(f'<path d="M{u-9} {v+16}L{u} {v}L{u+9} {v+16}Z" fill="white" stroke="#326075"/>')
box(15,159,394,'IllegalArgumentException','Rejected values and missing items')
box(491,159,394,'IllegalStateException','Guest or unavailable service')
inherit(212,159,344,48);inherit(688,159,556,48)
box(15,332,394,'NumberFormatException','Malformed menu option or ID')
box(491,332,394,'StorageFailure','+ StorageFailure(Throwable)')
inherit(212,332,212,227);inherit(688,332,688,227)
box(284,488,332,'Terminal','+ run() : void')
line(325,488,215,400,True,True);line(575,488,680,400,True,True)
save('errors')

start(510)
box(277,9,346,'app.Main','+ main(String[]) : void')
box(4,193,371,'cli.Terminal','− input : Scanner','− access : Access','− plan : Planner','− ask(String) : String','− id() : long','− password() : String','− show(Task) : void','− execute(int) : void','+ run() : void')
box(570,173,300,'service.Access','+ Access(Accounts)')
box(525,347,370,'service.Planner','+ Planner(Identity, Clock,','Boards, Tasks)')
line(336,77,187,193,True,True);line(543,77,699,173,True,True)
line(623,36,893,36,False,True);line(893,36,893,347,True,True)
line(375,220,570,220);line(375,394,525,394)
save('launcher')

start(750)
dot(260,20);line(260,29,260,59)
box(45,59,430,'Read task ID after authentication')
for i,(guard,action,fail) in enumerate([('Visible task?','Display task and request confirmation','Reject missing or foreign ID'),('Still owned?','Evaluate confirmation in delete()','Reject unavailable task'),('Confirmed?','Remove task by ID','Report cancellation')]):
 y=171+i*191
 line(260,y-70,260,y-41)
 s.append(f'<path d="M260 {y-41}l143 41 -143 41 -143 -41Z" fill="#fff3dc" stroke="#976c30"/>')
 txt(260,y+6,guard)
 line(403,y,528,y);txt(463,y-9,'[no]')
 box(528,y-21,290,fail)
 line(818,y,854,y);dot(868,y,True)
 line(260,y+41,260,y+79);txt(300,y+66,'[yes]')
 box(45,y+79,430,action)
line(260,674,260,709);dot(260,723,True)
save('delete')
