import io
import os
import unittest
from unittest.mock import patch
from urllib.error import HTTPError, URLError
import sync_design_system as sync

class SyncAuthTest(unittest.TestCase):
    env = {"GITHUB_ACTIONS": "true", "NOUS_PACKAGES_USER": "example", "NOUS_PACKAGES_TOKEN": "ghp_dummy_test_value"}

    def test_missing_explicit_token(self):
        with patch.dict(os.environ, {"GITHUB_ACTIONS": "true", "GITHUB_TOKEN": "ghs_job"}, clear=True):
            with self.assertRaisesRegex(ValueError, "Missing NOUS_PACKAGES_USER or NOUS_PACKAGES_TOKEN"):
                sync.credentials()

    def test_installation_token_rejected(self):
        with patch.dict(os.environ, dict(self.env, NOUS_PACKAGES_TOKEN="ghs_job"), clear=True):
            with self.assertRaisesRegex(ValueError, "installation token"):
                sync.credentials()

    def test_http_error_is_safe(self):
        error = HTTPError("https://example.invalid/secret", 404, "secret", {}, io.BytesIO(b"secret"))
        with patch.dict(os.environ, self.env, clear=True), patch.object(sync.urllib.request, "urlopen", side_effect=error) as request:
            with self.assertRaisesRegex(ValueError, "GitHub API: upstream main: HTTP 404") as caught:
                sync.resolve()
            self.assertNotIn("secret", str(caught.exception))
            self.assertEqual(request.call_count, 1)

    def test_transient_retries(self):
        errors = [HTTPError("https://example.invalid/", 503, "unavailable", {}, io.BytesIO()) for _ in range(3)]
        with patch.dict(os.environ, self.env, clear=True), patch.object(sync.urllib.request, "urlopen", side_effect=errors) as request, patch.object(sync.time, "sleep") as sleep:
            with self.assertRaisesRegex(ValueError, "HTTP 503"):
                sync.resolve()
            self.assertEqual(request.call_count, 3)
            self.assertEqual(sleep.call_count, 2)

    def test_network_retries(self):
        with patch.dict(os.environ, self.env, clear=True), patch.object(sync.urllib.request, "urlopen", side_effect=URLError("private detail")) as request, patch.object(sync.time, "sleep"):
            with self.assertRaisesRegex(ValueError, "network request failed after 3 attempts"):
                sync.resolve()
            self.assertEqual(request.call_count, 3)

class PinnedPublicationTest(unittest.TestCase):
    def setUp(self):
        self.pin = {"version": "0.1.0-artefact.13", "source_sha": "a"*40, "publication_sha": "b"*40,
                    "publication_run_id": 123, "publication_run_attempt": 1, "publication_branch": "experiment/artefact-foundation",
                    "branch": "main", "group": "com.nous"}
        self.run = {"id": 123, "run_attempt": 1, "head_sha": "b"*40, "head_branch": "experiment/artefact-foundation",
                    "path": ".github/workflows/artefact-package.yml", "status": "completed", "conclusion": "success"}
    def api(self, path, stage):
        if path.startswith("/actions/"): return self.run
        if path.startswith("/compare/"): return {"status": "ahead"}
        raise AssertionError(path)
    def maven(self, path, stage, auth):
        artifact = "backdrop" if "/backdrop/" in path else "designsystem"
        if path.endswith("maven-metadata.xml"):
            return b"<metadata><versioning><versions><version>0.1.0-artefact.13</version></versions></versioning></metadata>"
        return f"<project><groupId>com.nous</groupId><artifactId>{artifact}</artifactId><version>0.1.0-artefact.13</version></project>".encode()
    def test_verified_promoted_pin(self):
        with patch.object(sync, "library_tree", return_value={"designsystem": "tree"}), patch.object(sync, "source_version", return_value=self.pin["version"]):
            self.assertEqual(sync.verify_pin(self.pin, self.api, self.maven), self.pin)
    def test_reject_wrong_commit(self):
        self.run["head_sha"] = "c"*40
        with self.assertRaisesRegex(ValueError, "provenance mismatch"):
            sync.verify_pin(self.pin, self.api, self.maven)
    def test_reject_changed_library(self):
        with patch.object(sync, "library_tree", side_effect=[{"designsystem":"a"}, {"designsystem":"b"}]):
            with self.assertRaisesRegex(ValueError, "differs"):
                sync.verify_pin(self.pin, self.api, self.maven)
    def test_reject_bad_pom(self):
        def bad(path, stage, auth):
            return b"<project/>" if path.endswith(".pom") else self.maven(path, stage, auth)
        with patch.object(sync, "library_tree", return_value={}), patch.object(sync, "source_version", return_value=self.pin["version"]):
            with self.assertRaisesRegex(ValueError, "POM provenance mismatch"):
                sync.verify_pin(self.pin, self.api, bad)
    def test_reject_legacy(self):
        with self.assertRaisesRegex(ValueError, "lock schema"):
            sync.verify_pin({"version":"0.1.0-dev.48.1"}, self.api, self.maven)

if __name__ == "__main__":
    unittest.main()
