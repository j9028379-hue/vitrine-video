#!/usr/bin/env python3
"""Host-side regression tests for the read-only assembly contract checker."""
import hashlib
import io
import json
import unittest
import zipfile
from pathlib import Path

from verify_assembly_contract import (
    Audit,
    form_keys_and_required,
    schema_scene_ids,
)


class AssemblyContractTest(unittest.TestCase):
    def setUp(self):
        self.audit = Audit()

    def tearDown(self):
        self.audit.close()

    def test_form_shapes_keep_their_declared_keys(self):
        self.assertEqual(form_keys_and_required({"nom": "Nom", "produit": "Produit"})[0], ["nom", "produit"])
        self.assertEqual(
            form_keys_and_required({"champs": [{"cle": "nom"}, {"cle": "prix"}]})[0],
            ["nom", "prix"],
        )
        self.assertEqual(form_keys_and_required({"fields": [{"id": "nom"}]})[0], ["nom"])
        self.assertEqual(
            form_keys_and_required([{"champs": [{"cle": "commerce"}]}, {"champs": [{"cle": "produit"}]}])[0],
            ["commerce", "produit"],
        )

    def test_prefix_items_prove_ordered_capture_scenes(self):
        captures = {
            "prefixItems": [
                {"properties": {"scene": {"const": "S1"}}},
                {"properties": {"scene": {"const": "S2"}}},
            ]
        }
        self.assertEqual(schema_scene_ids(captures), ["S1", "S2"])

    def test_cloudflare_dry_run_is_not_a_deployment(self):
        self.assertEqual(
            self.audit.cloudflare_findings(
                "worker.sh", "npx --yes wrangler@4.45.0 deploy --dry-run --outdir /tmp/worker"
            ),
            [],
        )
        self.assertTrue(
            self.audit.cloudflare_findings("worker.sh", "npx --yes wrangler deploy --outdir /tmp/worker")
        )
        self.assertEqual(
            self.audit.cloudflare_findings("README.md", "wrangler deploy", documentation=True), []
        )
        self.assertTrue(
            self.audit.cloudflare_findings("wrangler.toml", "workers_dev = true\n", config=True)
        )

    def test_generic_test_buttons_are_not_invisible_to_the_gate(self):
        self.audit.check_test_controls([("fake.html", "<button>Test</button>")])
        self.audit.check_test_controls([
            ("fake.js", "const b=document.createElement('button'); b.textContent='Test';")
        ])
        self.assertEqual(sum("generic test button" in error for error in self.audit.errors), 2)

    def test_nested_workflow_cannot_hide_a_cloudflare_action(self):
        inner = io.BytesIO()
        with zipfile.ZipFile(inner, "w") as archive:
            archive.writestr(
                ".github/workflows/deploy.yml",
                "jobs:\n  deploy:\n    steps:\n      - uses: cloudflare/wrangler-action@v1\\n        with:\\n          command: deploy\\n",
            )
        outer = io.BytesIO()
        with zipfile.ZipFile(outer, "w") as archive:
            archive.writestr("nested/inner.zip", inner.getvalue())
        self.audit.scan_zip(outer.getvalue(), "fixture.zip")
        self.assertTrue(any("Cloudflare deployment action" in error for error in self.audit.errors))

    def test_nested_zip_is_scanned_without_writing_it(self):
        inner = io.BytesIO()
        with zipfile.ZipFile(inner, "w") as archive:
            archive.writestr("deploy.sh", "#!/bin/sh\nnpx wrangler deploy\n")
        outer = io.BytesIO()
        with zipfile.ZipFile(outer, "w") as archive:
            archive.writestr("nested/inner.zip", inner.getvalue())
        before = outer.getvalue()
        self.audit.scan_zip(before, "fixture.zip")
        self.assertEqual(outer.getvalue(), before)
        self.assertTrue(any("effective Cloudflare deploy command" in error for error in self.audit.errors))

    def test_restauration_t1_schema_revision_preserves_montage(self):
        root = Path(__file__).resolve().parents[1]
        package = root / "vitrine-video-app/src/main/assets/packages/RESTAURATION-T1-1.0.0.zip"
        form_path = "templates/restauration/restauration-t1/form/schema.json"
        job_path = "templates/restauration/restauration-t1/schemas/render-job.json"
        plan_path = "templates/restauration/restauration-t1/montage/contrat-candidat.json"
        with zipfile.ZipFile(package) as archive:
            form = json.loads(archive.read(form_path))
            job = json.loads(archive.read(job_path))
            plan = archive.read(plan_path)
            manifest = json.loads(archive.read("MANIFEST.json"))
            rows = {row["path"]: row for row in manifest["files"]}
            for path in (form_path, job_path):
                raw = archive.read(path)
                self.assertEqual(rows[path]["bytes"], len(raw))
                self.assertEqual(rows[path]["sha256"], hashlib.sha256(raw).hexdigest())

        self.assertIs(form["additionalProperties"], False)
        response = job["properties"]["merchant_payload"]
        self.assertIs(response["additionalProperties"], False)
        self.assertEqual(
            response["required"],
            ["nom", "produit", "prix", "whatsapp", "quartier", "accroche"],
        )
        self.assertEqual(set(response["properties"]), set(response["required"]))
        self.assertEqual(
            hashlib.sha256(plan).hexdigest(),
            "153f156f2850908b1307fee9518350a83cbb10eec2f60cd1ec7e7a73ea66a9bb",
        )
        wiring = json.loads((root / "docs/engineering/assembly-wiring-map.json").read_text())
        self.assertEqual(
            hashlib.sha256(package.read_bytes()).hexdigest(),
            wiring["t1_adaptation"]["package_sha256"],
        )


if __name__ == "__main__":
    unittest.main()
