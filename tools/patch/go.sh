python3 stubgen.py >/dev/null && M=100 bash build.sh > /tmp/o.txt
if grep -q stubsrc /tmp/o.txt; then grep stubsrc /tmp/o.txt | head; else grep -c "error:" /tmp/o.txt; grep -A2 "error:" /tmp/o.txt | grep -v "^--\|^    @Over\|^ *^" | cut -c1-190 | head -${H:-70}; fi
