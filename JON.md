# DOCKER SET UP

Docker should be working properly<br/>
You need Docker descktop first<br/>
At the root of the project you have env.EXAMPLE <br/>
Remove the '.EXAMPLE' and use your log datas in the .env<br/>

In the command line, run:<br/>
docker compose build

If build with no error run:<br/>
docker compose up

if it runs with no error visit:<br/>
http://localhost:4200/tbe

You should see 

1: Toto<br/>
2: Momo<br/>
3: Yolo<br/>
4: Jono<br/>
5: Nono<br/>
6: Arno<br/>
7: Hugolin<br/>
8: Barnabé<br/>

wich come from the db

if you hit http://localhost:8080/api/vi/tbe/insert it will insert a new fake user<br>
go back to http://localhost:4200/tbe to check :

1: Toto<br/>
2: Momo<br/>
3: Yolo<br/>
4: Jono<br/>
5: Nono<br/>
6: Arno<br/>
7: Hugolin<br/>
8: Barnabé<br/>
9: tbe_insert OR tbe_date -> <strong>VOILAAAAA</strong> a new user 

If modifying the backend then run:<br/>
docker compose up -d --build backend

same for the front;<br/>
docker compose up -d --build frontend

Have a nice week end


## HOT RELOAD :

We're bypassing the prod environement (the one we build in the first place) and use a dev environement throug

- docker-compose.dev.yml 

- backend\Dockerfile.dev

- frontend\Dockerfile.dev

<strong>NOW</strong>

To build + run the Prod:<br/>
docker compose up -d --build 

Just run it:<br/>
docker compose up -d
 
To run build + run the dev env:<br/> 
docker compose -f docker-compose.yml -f docker-compose.dev.yml up --build

Just run:<br/>
docker compose -f docker-compose.yml -f docker-compose.dev.yml up

<strong>Note: </strong><br/>
<strong>You might to kill 8080 when you switch from Prod to Dev and vise versa.</strong>

<strong>Note: </strong><br/>
In those command lines we use -d (deamon), so you can use the CLI while Docker is running in the background. It's not mandatory, but it's convenient.
