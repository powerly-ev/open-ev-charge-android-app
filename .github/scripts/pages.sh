#!/usr/bin/env bash
# Publishes a website to the gh-pages branch, and keeps the other one: main is at the root, test is in /test.
# Usage: pages.sh <main|test> <folder>
set -euo pipefail

SITE="${1:?usage: pages.sh <main|test> <folder>}"
FOLDER="${2:?usage: pages.sh <main|test> <folder>}"
[ -f "$FOLDER/index.html" ] || { echo "::error::No index.html in $FOLDER" >&2; exit 1; }

PAGES=$(mktemp -d)
FOUND=0
git ls-remote --exit-code --heads origin gh-pages > /dev/null || FOUND=$?
case "$FOUND" in
  0)
    git fetch --quiet --depth 1 origin gh-pages
    git archive FETCH_HEAD | tar -x -C "$PAGES"
    ;;
  2) echo "Creating the gh-pages branch" ;;
  # publishing now would remove the other website
  *) echo "::error::Can't read the gh-pages branch" >&2; exit 1 ;;
esac

case "$SITE" in
  main)
    find "$PAGES" -mindepth 1 -maxdepth 1 ! -name test -exec rm -rf {} +
    cp -R "$FOLDER/." "$PAGES/"
    ;;
  test)
    rm -rf "$PAGES/test"
    mkdir "$PAGES/test"
    cp -R "$FOLDER/." "$PAGES/test/"
    ;;
  *) echo "::error::Unknown website $SITE" >&2; exit 1 ;;
esac
# serves the files as they are
touch "$PAGES/.nojekyll"

# one commit without history, so old builds don't pile up in the repository
export GIT_INDEX_FILE="$PAGES.index"
export GIT_AUTHOR_NAME="github-actions[bot]" GIT_COMMITTER_NAME="github-actions[bot]"
export GIT_AUTHOR_EMAIL="41898282+github-actions[bot]@users.noreply.github.com"
export GIT_COMMITTER_EMAIL="$GIT_AUTHOR_EMAIL"
git --work-tree="$PAGES" add --all --force "$PAGES"
COMMIT=$(git commit-tree "$(git write-tree)" -m "Deploy $SITE")
git push --quiet --force origin "$COMMIT:refs/heads/gh-pages"
