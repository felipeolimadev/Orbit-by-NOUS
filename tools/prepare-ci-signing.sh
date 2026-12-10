#!/usr/bin/env bash
set -euo pipefail
umask 077
dir="${1:?signing directory required}"
mkdir -p "$dir"
chmod 700 "$dir"
# Never print signing material. Reuse existing compatible keys.
if [[ -n "${ORBIT_CI_SIGNING_BUNDLE:-}" ]]; then
  export ACTIVE_BUNDLE="$ORBIT_CI_SIGNING_BUNDLE"
elif [[ -n "${ANDROID_CI_SIGNING_BUNDLE:-}" ]]; then
  export ACTIVE_BUNDLE="$ANDROID_CI_SIGNING_BUNDLE"
elif [[ -n "${ANDROID_CI_KEYSTORE_BASE64:-}" || -n "${ANDROID_CI_KEYSTORE_PASSWORD:-}" ]]; then
  test -n "${ANDROID_CI_KEYSTORE_BASE64:-}" && test -n "${ANDROID_CI_KEYSTORE_PASSWORD:-}" || { echo "::error::Incomplete existing signing secrets"; exit 1; }
  export ACTIVE_BUNDLE="$(python3 -c 'import os,json; print(json.dumps({"keystore_base64":os.environ["ANDROID_CI_KEYSTORE_BASE64"],"password":os.environ["ANDROID_CI_KEYSTORE_PASSWORD"],"alias":"nous-ci-debug","type":"PKCS12"}))')"
else
  [[ "${ORBIT_INITIALIZE_SIGNING:-false}" == true ]] || { echo "::error::Missing persistent Orbit signing bundle; restore the existing key, do not rotate"; exit 1; }
  test -n "${GH_TOKEN:-}" || { echo "::error::A token authorized to administer repository Actions secrets is required for one-time initialization"; exit 1; }
  [[ "$(gh repo view "$GITHUB_REPOSITORY" --json isPrivate --jq .isPrivate)" == true ]] || exit 1
  names="$(gh secret list --repo "$GITHUB_REPOSITORY" --json name --jq '.[].name')" || { echo "::error::Cannot inspect secret names safely; provision ORBIT_CI_SIGNING_BUNDLE manually"; exit 1; }
  if grep -Fxq -e ORBIT_CI_SIGNING_BUNDLE -e ANDROID_CI_SIGNING_BUNDLE -e ANDROID_CI_KEYSTORE_BASE64 -e ANDROID_CI_KEYSTORE_PASSWORD <<< "$names"; then
    echo "::error::Existing signing configuration is not available to this run; refusing to replace it"; exit 1
  fi
  prior="$(gh api --paginate "repos/$GITHUB_REPOSITORY/releases?per_page=100" --jq '.[].body')"
  if grep -Fq 'Persistent signing certificate SHA-256:' <<< "$prior"; then
    echo "::error::A persistent signing release already exists; restore its key"; exit 1
  fi
  export ORBIT_NEW_PASSWORD="$(openssl rand -hex 32)"
  echo "::add-mask::$ORBIT_NEW_PASSWORD"
  keytool -genkeypair -alias orbit-ci-debug -keyalg RSA -keysize 3072 -validity 10000 -storetype PKCS12 -keystore "$dir/new.p12" -storepass:env ORBIT_NEW_PASSWORD -keypass:env ORBIT_NEW_PASSWORD -dname 'CN=Orbit CI, O=NOUS'
  python3 - "$dir/new.p12" > "$dir/new.json" <<'PY'
import base64,json,os,sys,pathlib
print(json.dumps({"keystore_base64":base64.b64encode(pathlib.Path(sys.argv[1]).read_bytes()).decode(),"password":os.environ["ORBIT_NEW_PASSWORD"],"alias":"orbit-ci-debug","type":"PKCS12"}))
PY
  gh secret set ORBIT_CI_SIGNING_BUNDLE --repo "$GITHUB_REPOSITORY" < "$dir/new.json" || { echo "::error::Unable to persist signing key; no APK will be published"; exit 1; }
  export ACTIVE_BUNDLE="$(cat "$dir/new.json")"
  rm -f "$dir/new.p12" "$dir/new.json"
  unset ORBIT_NEW_PASSWORD
  echo "Persistent Orbit signing key initialized in repository Actions secrets."
fi
python3 - "$dir" <<'PY'
import base64,json,os,pathlib,re,sys
d=pathlib.Path(sys.argv[1])
b=json.loads(os.environ["ACTIVE_BUNDLE"])
password=b["password"]; alias=b.get("alias","nous-ci-debug"); kind=b.get("type","PKCS12")
if not isinstance(password,str) or not password or any(c in password for c in "\r\n\x00"):
    raise SystemExit("Invalid signing password format")
if not re.fullmatch(r"[A-Za-z0-9_.-]+",alias) or kind not in ("PKCS12","JKS"):
    raise SystemExit("Invalid signing alias or store type")
(d/"key").write_bytes(base64.b64decode(b["keystore_base64"],validate=True))
(d/"password").write_text(password)
(d/"alias").write_text(alias)
(d/"type").write_text(kind)
PY
unset ACTIVE_BUNDLE ORBIT_CI_SIGNING_BUNDLE ANDROID_CI_SIGNING_BUNDLE ANDROID_CI_KEYSTORE_BASE64 ANDROID_CI_KEYSTORE_PASSWORD
export ORBIT_SIGNING_PASSWORD="$(cat "$dir/password")"
echo "::add-mask::${ORBIT_SIGNING_PASSWORD//%/%25}"
keytool -exportcert -keystore "$dir/key" -storetype "$(cat "$dir/type")" -alias "$(cat "$dir/alias")" -storepass:env ORBIT_SIGNING_PASSWORD | sha256sum | cut -d' ' -f1 > "$dir/fingerprint"
grep -Eq '^[0-9a-f]{64}$' "$dir/fingerprint"

# Reject a changed key before building or uploading any deliverable.
test -n "$ORBIT_RELEASE_READ_TOKEN"
prior="$(GH_TOKEN="$ORBIT_RELEASE_READ_TOKEN" gh api --paginate "repos/$GITHUB_REPOSITORY/releases?per_page=100" --jq '.[].body')"
fingerprint="$(cat "$dir/fingerprint")"
while IFS= read -r previous; do
  [[ -z "$previous" || "$previous" == "$fingerprint" ]] || { echo "::error::Persistent signing certificate differs from previous release"; exit 1; }
done < <(sed -n 's/^Persistent signing certificate SHA-256: \([0-9a-f]\{64\}\).*/\1/p' <<< "$prior")
