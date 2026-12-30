#!/usr/bin/env bash
# Sends a message to Slack, with a file when one is given.
# Usage: slack.sh <text> [file]
# Env:   SLACK_BOT_TOKEN, SLACK_CHANNEL (a file needs the channel's ID, ex: C0123456789)
set -euo pipefail

TEXT="${1:?usage: slack.sh <text> [file]}"
FILE="${2:-}"

# calls a Slack method, and stops when Slack refuses it
slack() {
  local method="$1" response
  shift
  response=$(curl -sS --fail-with-body "https://slack.com/api/$method" \
    -H "Authorization: Bearer $SLACK_BOT_TOKEN" "$@")
  if ! jq -e .ok <<< "$response" > /dev/null; then
    echo "::error::Slack $method: $(jq -r .error <<< "$response")" >&2
    return 1
  fi
  printf '%s' "$response"
}

if [ -z "$FILE" ]; then
  slack chat.postMessage --data-urlencode "channel=$SLACK_CHANNEL" --data-urlencode "text=$TEXT" > /dev/null
  exit 0
fi

if [[ ! "$SLACK_CHANNEL" =~ ^[CG][A-Z0-9]+$ ]]; then
  echo "::error::SLACK_CHANNEL must be the channel's ID, ex: C0123456789" >&2
  exit 1
fi
UPLOAD=$(slack files.getUploadURLExternal \
  --data-urlencode "filename=$(basename "$FILE")" --data-urlencode "length=$(wc -c < "$FILE" | tr -d ' ')")
curl -sS --fail-with-body -F "file=@$FILE" "$(jq -r .upload_url <<< "$UPLOAD")" > /dev/null
slack files.completeUploadExternal \
  --data-urlencode "files=$(jq -c '[{id: .file_id}]' <<< "$UPLOAD")" \
  --data-urlencode "channel_id=$SLACK_CHANNEL" --data-urlencode "initial_comment=$TEXT" > /dev/null
