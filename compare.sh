#!/bin/sh
set -eu
cd "$(dirname "$0")"
mkdir -p build/initial
git archive initial src test run.sh test.sh | tar -xf - -C build/initial
sh build/initial/test.sh > build/before.txt
sh test.sh > build/after.txt
diff -u build/before.txt build/after.txt
sh build/initial/run.sh < test/menu.in > build/before.menu
sh run.sh < test/menu.in > build/after.menu
diff -u build/before.menu build/after.menu
grep -F 'فهرست خالی نیست' build/after.menu
grep -F 'لغو شد' build/after.menu
grep -F 'ابتدا وارد شوید' build/after.menu
echo 'PASS identical service results and terminal output'
python3 test/audit.py build/initial/build/main build/main > build/audit.txt
cat build/audit.txt
