Docker should be working properly
You need Docker descktop first
At the root of the project you have env.EXAMPLE 
Remove the '.EXAMPLE' and use your log datas in the .env

In the command line, run 
docker compose build

If build with no error run
docker compose up

if it runs with no error visit
http://localhost:4200/tbe

You should see 

1: Toto
2: Momo
3: Yolo
4: Jono
5: Nono
6: Arno
7: Hugolin
8: Barnabé 

wich come from the db

if you hit http://localhost:8080/api/vi/tbe/insert it will insert a new fake user
go back to http://localhost:4200/tbe to check :

1: Toto
2: Momo
3: Yolo
4: Jono
5: Nono
6: Arno
7: Hugolin
8: Barnabé
9: tbe_insert VOILAAAAA a new user 

If modifying the backend then run
docker compose up -d --build backend

same for the front
docker compose up -d --build frontend

Have a nice week end
