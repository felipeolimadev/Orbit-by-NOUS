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

if __name__=="__main__":
    unittest.main()
