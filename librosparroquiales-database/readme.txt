Historia para borrar archivo en github.com (push accidental)

git rm --cached librosparroquiales-database/00-dump-librosparroquiales-202612010758.sql

echo "/librosparroquiales-database/00-dump-librosparroquiales-202612010758.sql" >> .gitignore
git add .gitignore

git commit --amend -m "[FMMP] Adaptado a H2 con cripto"
git push --force-with-lease
