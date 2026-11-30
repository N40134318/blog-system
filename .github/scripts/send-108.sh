#!/usr/bin/env bash
set -euo pipefail
umask 077
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
printf '%s\n' "$DEPLOY_KEY" > "$work/key"
ssh-keyscan -p "$VPS_PORT" "$VPS_HOST" 2>/dev/null > "$work/candidates"
while IFS= read -r line; do
  case "$line" in ''|\#*) continue ;; esac
  printf '%s\n' "$line" > "$work/one"
  fingerprint=$(ssh-keygen -lf "$work/one" | awk '{print $2}')
  if [ "$fingerprint" = "$VPS_FINGERPRINT" ]; then
    cat "$work/one" >> "$work/known_hosts"
  fi
done < "$work/candidates"
if [ ! -s "$work/known_hosts" ]; then
  echo 'No scanned VPS host key matched the configured fingerprint.' >&2
  exit 1
fi
python3 - <<'PY' > "$work/request.json"
import json, os
request = {'sha': os.environ['GITHUB_SHA'], 'token': os.environ['GHCR_TOKEN']}
for service in ('frontend', 'backend'):
    request[service] = os.environ[service.upper() + '_DIGEST']
print(json.dumps(request))
PY
ssh -i "$work/key" -p "$VPS_PORT" -o BatchMode=yes -o IdentitiesOnly=yes \
  -o StrictHostKeyChecking=yes -o UserKnownHostsFile="$work/known_hosts" \
  -o ServerAliveInterval=15 -o ServerAliveCountMax=4 \
  "$VPS_USER@$VPS_HOST" '/usr/local/sbin/blog108-relay deploy-registry' < "$work/request.json"
