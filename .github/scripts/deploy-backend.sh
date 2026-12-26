set -euo pipefail

REGISTRY="${IMAGE%%/*}"

aws ecr get-login-password --region ap-northeast-2 | docker login --username AWS --password-stdin "$REGISTRY"
docker pull "$IMAGE"

docker rm -f crud >/dev/null 2>&1 || true
docker run -d --name crud --restart unless-stopped -p 8080:8080 \
  -e SPRING_CONFIG_IMPORT=aws-secretsmanager:crud/prod \
  "$IMAGE"

for i in $(seq 1 60); do
  if curl -sf -o /dev/null localhost:8080/api/posts/popular; then
    echo "Deployed: $IMAGE"
    docker image prune -af >/dev/null
    exit 0
  fi
  sleep 2
done

echo "App did not start within 2 minutes"
docker logs --tail 100 crud
exit 1
