"""Replay independent CLI cases against compiled initial and final trees."""
import subprocess
from pathlib import Path
import sys
import hashlib

login = ['1',' sara ','12345678','2','sara','12345678']
board = login + ['4',' Lab ']
task = board + ['7','1',' draft ','کم','']
row = '#1 | draft | LOW | بدون مهلت | انجام نشده'
cases = [
 (['1','u','','1','u','       ','1','u','1234567'] + login + ['1','z','12345678','3','1','sara','12345678'],
  ['رمز باید دست‌کم ۸ نویسه باشد']*3 + ['ابتدا خارج شوید','نام کاربری تکراری است']),
 (['2','unknown','12345678','5'] + login + ['5'],['نام کاربری یا رمز اشتباه است','ابتدا وارد شوید','فهرستی ندارید']),
 (task + ['3'] + list(map(str,range(4,13))) + ['2','sara','12345678','8','1'],[row]+['ابتدا وارد شوید']*9+[row]),
 (board + ['4','Lab','4','A','5'],['نام فهرست تکراری است','#1 | Lab | 0','#2 | A | 0']),
 (task + ['4','Trip','5'],['#1 | Lab | 1','#2 | Trip | 0']),
 (task + ['6','1','10','1','1','6','1','11','1','بله','6','1','5'],['فهرست خالی نیست']*2+['فهرستی ندارید']),
 (board + ['7','1','a','low','2000-01-01','7','1','a','زیاد','9999-12-31','7','1','a','متوسط',''],
  ['مهلت باید از امروز به بعد باشد','#1 | a | HIGH | 9999-12-31 | انجام نشده','#2 | a | MEDIUM | بدون مهلت | انجام نشده']),
 (board + ['8','1','8','abc','8','95'],['فهرست خالی است','مورد یافت نشد','مورد یافت نشد']),
 (task + ['9','1','new','bad','','8','1','9','1',' ','high','','8','1','9','1','','','2000-01-01','8','1'],
  ['اولویت نامعتبر است',row,'طول نام یا عنوان نامعتبر است',row,'مهلت باید از امروز به بعد باشد',row]),
 (task + ['10','1','2','10','1','0','10','1','1','5','10','1','0','5'],
  ['وضعیت نامعتبر است','وضعیت تکراری است','#1 | Lab | 0','#1 | Lab | 1']),
 (task + ['11','1','','8','1','11','1','y','8','1'],['لغو شد',row,'فهرست خالی است']),
 (task + ['12','3','1','other','abcdefgh','2','other','abcdefgh','8','1','11','1','12'],
  ['کار عقب‌افتاده ندارید','مورد یافت نشد','مورد یافت نشد','کار عقب‌افتاده ندارید'])]
for i,(lines,expected) in enumerate(cases,1):
    outputs=[]
    for cp in sys.argv[1:]:
        data=subprocess.run(['java','-Dfile.encoding=UTF-8','-cp',cp,'app.Main'],
            input=('\n'.join(lines+['0',''])).encode(),stdout=subprocess.PIPE,check=True).stdout
        it=iter(data.decode().splitlines())
        for line in expected:
            if line not in it: raise AssertionError((cp,i,line,data.decode()))
        outputs.append(data)
        Path('build',('initial' if 'initial' in cp else 'final')+f'-{i:02}.log').write_bytes(data)
    if len(outputs)!=2 or outputs[0]!=outputs[1]: raise AssertionError(i)
    print(f'{i:02}  {len(outputs[0].splitlines()):3}  {len(expected):2}  {hashlib.sha256(outputs[0]).hexdigest()[:16]}  PASS')
