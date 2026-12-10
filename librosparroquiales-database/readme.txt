Historia para borrar archivo en github.com (push accidental)

git rm --cached librosparroquiales-database/00-dump-librosparroquiales-202612010758.sql

echo "/librosparroquiales-database/00-dump-librosparroquiales-202612010758.sql" >> .gitignore
git add .gitignore

git commit --amend -m "[FMMP] Adaptado a H2 con cripto"
git push --force-with-lease

----------------------------
1. Sal del merge actual

git merge --abort
git status

2. Quita el archivo de la versión actual de main

git switch main
git fetch origin
git pull --ff-only origin main

echo '/librosparroquiales-web/src/main/resources/db/passwords.txt' >> .gitignore

Y deja de versionar el archivo, pero conserva tu copia local:
git rm --cached -- librosparroquiales-web/src/main/resources/db/passwords.txt

git status
git diff --cached

3. Actualiza la rama de tests

git switch tests/unit-services
git fetch origin
git merge origin/main

git push origin tests/unit-services

---------------

git rm -- librosparroquiales-web/src/main/java/module-info.java.txt
git rm --ignore-unmatch -- librosparroquiales-web/src/main/java/module-info.java

git add -- librosparroquiales-web/src/main/modules/module-info.java
git status


mvn -pl librosparroquiales-model \
  -Dtest=BaptismRequestServiceImplTest,PersonServiceImplTest,RelativeServiceImplTest \
  test