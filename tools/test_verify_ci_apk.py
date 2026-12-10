import importlib.util
import pathlib
import unittest

spec=importlib.util.spec_from_file_location("verify_apk", pathlib.Path(__file__).with_name("verify-ci-apk.py"))
module=importlib.util.module_from_spec(spec)
spec.loader.exec_module(module)

class SignerFingerprintTest(unittest.TestCase):
    def test_plain_and_colon_hex(self):
        digest="ab"*32
        for value in (digest, ":".join(["AB"]*32)):
            self.assertEqual({1:digest},module.signer_fingerprints("Signer #1 certificate SHA-256 digest: "+value))
    def test_source_stamp_and_public_key_not_signer(self):
        digest="ab"*32
        self.assertEqual({},module.signer_fingerprints("Source Stamp Signer certificate SHA-256 digest: "+digest+"\nSigner #1 public key SHA-256 digest: "+digest))
    def test_multiple_signers_not_collapsed(self):
        digest="ab"*32
        self.assertEqual({1:digest,2:digest},module.signer_fingerprints("Signer #1 certificate SHA-256 digest: "+digest+"\nSigner #2 certificate SHA-256 digest: "+digest))
    def test_conflicting_duplicate(self):
        with self.assertRaises(ValueError):
            module.signer_fingerprints("Signer #1 certificate SHA-256 digest: "+"ab"*32+"\nSigner #1 certificate SHA-256 digest: "+"cd"*32)

    def test_real_build13_format(self):
        report = """Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): true
Verified using v3 scheme (APK Signature Scheme v3): false
Number of signers: 1
V2 Signer: certificate DN: CN=Orbit CI, O=NOUS
V2 Signer: certificate SHA-256 digest: a2a1f0f014667e1f844e0a6ff8f22aab48c553edd56c4f0efa70fefcce0ff938
V2 Signer: public key SHA-256 digest: 5d7e0df9863f7f62bfb0a96795be145e0591160d11833b2db38b63365b69cb26
"""
        self.assertEqual({1:"a2a1f0f014667e1f844e0a6ff8f22aab48c553edd56c4f0efa70fefcce0ff938"}, module.signer_fingerprints(report))
    def test_scheme_requires_count(self):
        with self.assertRaises(ValueError):
            module.signer_fingerprints("V2 Signer: certificate SHA-256 digest: "+"ab"*32)
    def test_reject_multiple_scheme_signers(self):
        with self.assertRaises(ValueError):
            module.signer_fingerprints("Number of signers: 2\nV2 Signer: certificate SHA-256 digest: "+"ab"*32)
    def test_cross_scheme_same_certificate(self):
        digest="ab"*32
        self.assertEqual({1:digest},module.signer_fingerprints("Number of signers: 1\nV2 Signer: certificate SHA-256 digest: "+digest+"\nV3 Signer: certificate SHA-256 digest: "+digest))
    def test_cross_scheme_conflict(self):
        with self.assertRaises(ValueError):
            module.signer_fingerprints("Number of signers: 1\nV2 Signer: certificate SHA-256 digest: "+"ab"*32+"\nV3 Signer: certificate SHA-256 digest: "+"cd"*32)

if __name__=="__main__":
    unittest.main()
