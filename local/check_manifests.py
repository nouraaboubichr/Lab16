"""Static checks, not kubectl."""
from pathlib import Path
import yaml
root=Path(__file__).resolve().parents[1]
def load(name):
    return yaml.safe_load((root/name).read_text())
d=load("deployment.yaml")
spec=d["spec"]
c=spec["template"]["spec"]["containers"][0]
assert d["apiVersion"]=="apps/v1" and d["kind"]=="Deployment"
assert spec["replicas"]==2
assert spec["selector"]["matchLabels"]==spec["template"]["metadata"]["labels"]
assert spec["strategy"]["rollingUpdate"]=={"maxSurge":1,"maxUnavailable":0}
assert c["ports"][0]["containerPort"]==8080
print("PASS: Deployment, 2 replicas, selector and template")
print("Image:",c["image"])
print("RollingUpdate: maxSurge=1, maxUnavailable=0")
for key in ["startupProbe","livenessProbe","readinessProbe"]:
    p=c[key]["httpGet"]
    assert p["port"]=="http" and p["path"].startswith("/actuator/health/")
    print("PASS:",key,p["path"])
for name in ["service.yaml","service-nodeport.yaml"]:
    s=load(name)["spec"]
    assert s["selector"]==spec["selector"]["matchLabels"]
    assert s["ports"][0]["port"]==80 and s["ports"][0]["targetPort"]==8080
    print("PASS:",name,s["type"],"80 -> 8080","nodePort="+str(s["ports"][0].get("nodePort","-")))
print("\nSIMULATION PEDAGOGIQUE (pas un cluster)")
replicas=spec["replicas"]
image=c["image"]
history=[image]
for count in [5,2]:
    print(f"Scale: {replicas} -> {count} replicas (desired)")
    replicas=count
history.append("spring-app:v2")
print("Rolling update:",history[-2],"->",history[-1],"(simulated success)")
print("Rollout:", "spring-app:v3-broken", "(simulated failure, previous version retained)")
print("Rollback:",history[-1])
assert replicas==2 and history[-1]=="spring-app:v2"
print("PASS: simulated recovery")
