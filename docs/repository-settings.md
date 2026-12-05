# Repository settings

Canonical local nonsecret administrative readback for `heatwaveqc/Tyr-Library`. GitHub remains authoritative. Authorization and coordination: [Standards #103](https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103), [local readback](https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194). Observed at **2026-12-04T22:43:59Z** using existing owner-local GitHub CLI access as `heatwaveqc`; no credential values were exported. This is an initial mirror, not authority to merge, release or activate automation.

## Verified scalar settings

The owner confirmed repository variable `TYR_NATIVE_INTEGRATION_ENABLED` is set to literal **true** via GitHub UI, recorded at 2026-12-05T03:20:04Z in [the activation readback](https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7430976074). The connector cannot independently read the privileged variable endpoint; the actual hosted execute entrypoint must corroborate the value before any native grant. All other scalar receipts retain their original verification times. No other setting change was requested or reported. Release enablement and secret values are outside this snapshot.

<!-- tyr-settings:begin -->
```json
{
  "repository": "heatwaveqc/Tyr-Library",
  "schema": 1,
  "settings": {
    "actions.setting.allowed_actions": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194",
      "kind": "nonsecret",
      "value": "selected",
      "verified_at": "2026-12-04T22:43:59Z",
      "verified_by": "heatwaveqc",
      "workstream": "Codex Standards #103 administrative rollout"
    },
    "actions.setting.can_approve_pull_request_reviews": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194",
      "kind": "nonsecret",
      "value": false,
      "verified_at": "2026-12-04T22:43:59Z",
      "verified_by": "heatwaveqc",
      "workstream": "Codex Standards #103 administrative rollout"
    },
    "actions.setting.default_workflow_permissions": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194",
      "kind": "nonsecret",
      "value": "read",
      "verified_at": "2026-12-04T22:43:59Z",
      "verified_by": "heatwaveqc",
      "workstream": "Codex Standards #103 administrative rollout"
    },
    "actions.setting.enabled": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-04T22:43:59Z",
      "verified_by": "heatwaveqc",
      "workstream": "Codex Standards #103 administrative rollout"
    },
    "actions.variable.TYR_NATIVE_INTEGRATION_ENABLED": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7430976074",
      "kind": "nonsecret",
      "value": "true",
      "verified_at": "2026-12-05T03:20:04Z",
      "verified_by": "heatwaveqc",
      "workstream": "Owner UI activation readback; Library #16 / Standards #103"
    },
    "repository.allow_auto_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194",
      "kind": "nonsecret",
      "value": false,
      "verified_at": "2026-12-04T22:43:59Z",
      "verified_by": "heatwaveqc",
      "workstream": "Codex Standards #103 administrative rollout"
    },
    "repository.allow_merge_commit": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-04T22:43:59Z",
      "verified_by": "heatwaveqc",
      "workstream": "Codex Standards #103 administrative rollout"
    },
    "repository.delete_branch_on_merge": {
      "authorization": "https://github.com/heatwaveqc/Tyr-Development-Standards/issues/103",
      "evidence": "https://github.com/heatwaveqc/Tyr-Library/issues/16#issuecomment-7426276194",
      "kind": "nonsecret",
      "value": true,
      "verified_at": "2026-12-04T22:43:59Z",
      "verified_by": "heatwaveqc",
      "workstream": "Codex Standards #103 administrative rollout"
    }
  }
}
```
<!-- tyr-settings:end -->

## Native protection baseline

- Repository numeric ID: `1479768009`; trusted default: `main`; intended integration target: `main`.
- Default source at capture: `4fc7766aaa17ec490352859fb3cc17472f47055e`. This is historical provenance, not an expected future branch tip.
- Governance at initial capture: `613440fc962af4b7649c81b0d2ac270ef9634b84`. Current reviewed executable adoption pin: `d45fed5b3b96b9ad993ba90de9e62097e9dcab15`; no floating executable ref.
- Verified native required contexts/apps: `[{"context": "module / verify", "integration_id": 15368}]`.
- Native ruleset/effective-rule GETs were performed with owner authority; ordinary runner omission is not empty/no-bypass proof. Runtime must follow the accepted baseline-and-native-enforcement contract.

### Protect Main (28529235)

Active enforcement `active`, target conditions `{"ref_name": {"exclude": [], "include": ["refs/heads/main"]}}`, owner-visible bypass actors `[]`, owner bypass capability `never`. Exact reviewed rule definitions:

```json
[
  {
    "type": "deletion"
  },
  {
    "type": "non_fast_forward"
  },
  {
    "type": "pull_request",
    "parameters": {
      "required_approving_review_count": 0,
      "dismiss_stale_reviews_on_push": false,
      "required_reviewers": [],
      "require_code_owner_review": false,
      "require_last_push_approval": false,
      "required_review_thread_resolution": false,
      "require_extra_approval_for_unattributed_changes": true,
      "allowed_merge_methods": [
        "merge",
        "squash",
        "rebase"
      ]
    }
  },
  {
    "type": "required_status_checks",
    "parameters": {
      "strict_required_status_checks_policy": true,
      "do_not_enforce_on_create": false,
      "required_status_checks": [
        {
          "context": "module / verify",
          "integration_id": 15368
        }
      ]
    }
  }
]
```

Effective rules for the intended target: corroborated with the exact ruleset definitions above. Zero platform approvals does not waive recorded semantic review and a bounded authenticated grant.

## Actions visibility and CI evidence

Provider `heatwaveqc/Tyr-Development-Standards` is public and shares the repository owner. Existing Actions policy is preserved. GitHub documents same-owner actions/reusable workflows as allowed in selected-owner policy; no broad wildcard was added. Actual reusable resolution and repository-local token operation must still be verified after reviewed installation.

Selected external policy: `{"github_owned_allowed": true, "patterns_allowed": ["gradle/actions/*"], "verified_allowed": false}`.

Observed successful [run 47025918101](https://github.com/heatwaveqc/Tyr-Library/actions/runs/47025918101) at `4fc7766aaa17ec490352859fb3cc17472f47055e`, workflow ID `437549996`, path `.github/workflows/module-ci.yml`, workflow blob `fd36ed323e9c96966c667895b7948a31c64629aa`. This is historical gate inventory, not a fresh receipt for a future PR.

- `module / verify`: success, native job `143978669250`. Ordered observed steps: `Set up job`; `Checkout exact candidate`; `Verify checkout and toolchain selection`; `Run actions/setup-java@v4`; `Run gradle/actions/setup-gradle@v4`; `Compile, run module checks, build local JAR`; `Verify tests, JAR metadata and record artifact provenance`; `Retain verification evidence`; `Post Run gradle/actions/setup-gradle@v4`; `Post Run actions/setup-java@v4`; `Post Checkout exact candidate`; `Complete job`.

## Adoption disposition

Protection baseline preserved. Local control/ledger #24 and fixture-only scope are installed; hosted shadow startup, exact candidate receipt, missing-authorization hold and test-grant revocation passed. Native opt-in is owner-confirmed; hosted execution and final transaction acceptance remain required.

No native protected merge, build, gameplay or release acceptance is asserted. No automated stale-head advancement. Local integration writer owns adoption and any separately reviewed activation; recheck settings/policy and reconcile this mirror on actual changes. [Shared installation contract](https://github.com/heatwaveqc/Tyr-Development-Standards/blob/613440fc962af4b7649c81b0d2ac270ef9634b84/docs/integration-consumer-installation.md). Existing local settings checklists and stricter authority remain in force.
