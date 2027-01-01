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
('Member','Select task for removal','Display owned task for confirmation','Confirm removal','Cancel → leave the task in its board'),
('Member','Request overdue work','Filter pending tasks due before today','Show by date then ID with board name','No matches → show empty state')]
for i,(actor,a,b,c,d) in enumerate(stories,1):
 start(294)
 box(10,6,176,actor);box(714,6,176,'Rooz')
 for x in [98,802]:line(x,48,x,285,False,True)
 for j,t in enumerate([a,b,c,d]):
  y=90+61*j
  if j==1:
   line(802,y-24,854,y-24,False);line(854,y-24,854,y,False);line(854,y,802,y)
  elif j==0 or (i==11 and j==2):line(98,y,802,y)
  else:line(802,y,98,y)
  txt(450,y-10,('ALT   ' if j==3 else str(j+1)+'   ')+t,20,'#a34424' if j==3 else '#16324a',True)
 save('story%02d'%i)
start(680)
box(10,12,375,'«entity» Account','name : String {key}','secret : Secret','Account(String, Secret)')
box(525,12,365,'«value» Secret','salt, digest : String','create(String) : Secret','matches(String) : boolean')
line(385,70,525,70);txt(455,59,'1        1')
box(10,222,375,'«entity» Board','id : long   /   owner : String','name : BoardName','Board(long, String, BoardName)')
box(525,222,365,'«value» BoardName','value : String','BoardName(String)')
line(385,276,525,276);txt(455,265,'1        1')
line(190,132,190,222);txt(214,157,'1');txt(222,207,'0..*')
box(10,440,460,'«entity» Task','id, board : long   /   title : Title','priority : Priority   /   due : LocalDate [0..1]','done : boolean','status(boolean) : Task','overdue(LocalDate) : boolean','revise(Title, Priority, LocalDate) : Task')
line(190,342,190,440);txt(214,367,'1');txt(222,425,'0..*')
box(575,392,315,'«value» Title','value : String','Title(String)')
box(575,555,315,'«enum» Priority','LOW   MEDIUM   HIGH')
for y in [465,586]:line(470,y,575,y);txt(523,y-10,'1     1')
save('domain')
