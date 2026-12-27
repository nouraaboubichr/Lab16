# TP — Déploiement d'une application Spring Boot sur Kubernetes

Application Spring Boot 3.2 / Java 17. Deux versions de la même API, Dockerfile multi-stage, Actuator (startup/liveness/readiness probes), Deployment à deux replicas, Services LoadBalancer et NodePort.

## 1. Prérequis
Docker Desktop démarré, Minikube et kubectl (ou un cluster Kubernetes). Extraire le ZIP et ouvrir un terminal à sa racine. Vérifier le contexte avant toute action :
```bash
minikube start
kubectl config use-context minikube
kubectl get nodes
```

## 2. Construire et vérifier l'image
Le projet contient une API REST originale à la place de Spring PetClinic, afin d'avoir deux images compatibles pour le rolling update.
```bash
docker build --build-arg APP_VERSION=v1 -t spring-app:v1 .
docker build --build-arg APP_VERSION=v2 -t spring-app:v2 .
docker run --rm -d --name spring-test -p 8080:8080 spring-app:v1
curl http://localhost:8080/hello
curl http://localhost:8080/actuator/health/readiness
docker inspect spring-app:v1
docker stop spring-test
```
Attendre le démarrage avant curl. Sous PowerShell utiliser curl.exe. Les réponses contiennent version v1 (ou v2) et le nom d'hôte. Tester aussi v2 si souhaité.
Si Maven est installé : mvn clean verify.

## 3. Charger les images dans Minikube
```bash
minikube image load spring-app:v1
minikube image load spring-app:v2
```
Avec kind, utiliser kind load docker-image spring-app:v1 spring-app:v2 (adapter le nom du cluster). Pour un cluster distant, publier les images dans un registre accessible :
```bash
docker login
docker tag spring-app:v1 OWNER/spring-app:v1
docker tag spring-app:v2 OWNER/spring-app:v2
docker push OWNER/spring-app:v1
docker push OWNER/spring-app:v2
```
Remplacer OWNER par votre namespace ; utiliser un token dans le prompt, pas dans le code. Modifier image: dans deployment.yaml et les commandes set image pour utiliser les références du registre. Si privé, configurer imagePullSecrets. GHCR fonctionne de manière similaire avec ghcr.io/OWNER/spring-app:v1.

## 4. Déploiement initial
Avec Minikube, choisir NodePort :
```bash
kubectl apply -f deployment.yaml -f service-nodeport.yaml
kubectl rollout status deployment/spring-boot-deployment --timeout=300s
kubectl get pods
kubectl get deployments
kubectl get services
minikube service spring-boot-service --url
```
Avec un cluster supportant LoadBalancer, utiliser service.yaml à la place de service-nodeport.yaml. Ne pas appliquer les deux ensemble : il s'agit du même Service. Pour un accès universel en local :
```bash
kubectl port-forward svc/spring-boot-service 8080:80
```
Ouvrir http://localhost:8080/hello. Quitter avec Ctrl+C.
Le Service sélectionne app=spring-boot-app ; port 80 -> conteneur 8080.

## 5. Logs et mise à l'échelle
```bash
kubectl logs -l app=spring-boot-app
kubectl get endpointslice -l kubernetes.io/service-name=spring-boot-service
kubectl scale deployment spring-boot-deployment --replicas=5
kubectl rollout status deployment/spring-boot-deployment --timeout=300s
kubectl get pods -l app=spring-boot-app
kubectl scale deployment spring-boot-deployment --replicas=2
kubectl rollout status deployment/spring-boot-deployment --timeout=300s
```
Vérifier que la mémoire disponible est suffisante pour cinq instances Spring Boot.

## 6. Rolling update vers v2
```bash
kubectl set image deployment/spring-boot-deployment spring-boot-container=spring-app:v2
kubectl rollout status deployment/spring-boot-deployment --timeout=300s
kubectl get pods -l app=spring-boot-app
kubectl rollout history deployment/spring-boot-deployment
```
Tester /hello via port-forward (recréer le port-forward si le Pod d'origine est supprimé). La réponse doit contenir v2. maxUnavailable=0 et maxSurge=1 visent à conserver des Pods disponibles pendant la transition.

## 7. Version invalide et rollback
```bash
kubectl set image deployment/spring-boot-deployment spring-boot-container=spring-app:v3-broken
kubectl get pods -l app=spring-boot-app
kubectl rollout status deployment/spring-boot-deployment --timeout=60s
kubectl get events --field-selector type=Warning
kubectl rollout undo deployment/spring-boot-deployment
kubectl rollout status deployment/spring-boot-deployment --timeout=300s
kubectl rollout history deployment/spring-boot-deployment
```
La version v3-broken n'existe pas : ImagePullBackOff/ErrImagePull ou équivalent et timeout attendus. Le rollback restaure v2. Si le cluster utilise un registre, employer sa référence correspondante.
L'image du fichier deployment.yaml reste v1 ; ne pas réappliquer le manifeste sans tenir compte de la version souhaitée.

## 8. Nettoyage du TP
```bash
kubectl delete service spring-boot-service --ignore-not-found
kubectl delete -f deployment.yaml --ignore-not-found
```

## 9. Vérifications locales facultatives
```bash
mkdir -p local/classes
javac -d local/classes src/main/java/com/example/demo/VersionInfo.java local/LocalCheck.java
java -cp local/classes LocalCheck
python -m pip install pyyaml
python local/check_manifests.py
```
Le test Java utilise la logique de version réelle, sans Spring Boot. Le script Python vérifie les manifestes et simule les opérations (pas de vrai cluster). Maven, Docker, Kubernetes et Minikube n'ont pas été exécutés dans l'environnement de création du ZIP.
