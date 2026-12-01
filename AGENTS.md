# Tyr-Library — agent bootstrap and local contract

Shared repository: heatwaveqc/Tyr-Development-Standards
Revision: 501e4bb84f58e98f06f31a971c114a20c68111f4
Profile: Minecraft

Before mutations retrieve [shared core](https://github.com/heatwaveqc/Tyr-Development-Standards/blob/501e4bb84f58e98f06f31a971c114a20c68111f4/AGENTS.md), applicable routes and Minecraft profile at the exact revision. Follow shared adoption, engineering, work-management, branch lifecycle, integration and QA rules. If unavailable, stop affected mutations and report. Upgrade the pin only via reviewed PR.

## Local contract
- Purpose: Shared Java/Minecraft infrastructure, narrow independently usable services and optional adapters. History-preserving source import #1/#3 is complete; Tyr-Library owns the canonical imported library source and new shared service development. Retained standards/TMM copies are donors or installed baselines, not parallel development homes. No product-specific gameplay or dependencies on consumer products.
- State: owner-approved migration-first development (2026-12-01), coordinated with Tyr-Progression #1 and this repo #4. Move and correct genuinely shared services once in their destination, using demonstrated consumer requirements and exact donor provenance; no speculative abstraction or parallel active implementations. Imported source does not imply released artifact or installed consumer cutover.
- Design: approved decisions in linked GitHub issues and reviewed docs; distinguish proposals. Preserve donor history, licenses, tests, IDs, save compatibility and provenance. No duplicate active implementations.
- Writers: one writer per coherent workstream; Tyr Dev ecosystem integration manager has full integration authority over this repository (owner delegation 2026-12-01), subject to shared review, check and preservation requirements. Existing donor authority and release gates remain unchanged. Search live work in donor and destination before starting.
- Branches: main is the only permanent branch initially; temporary issue-linked PR branches from main. No force pushes or unapproved retirement.
- Checks: standalone module CI adopted in #7; Java 21, Gradle 8.14.3, check jar, exact prospective merge verification, nonempty passing JUnit, native JAR identity and provenance. No gameplay acceptance or binary publication implied.
- Runtime/release: no full Minecraft boot, full pack assembly, launcher packaging, publishing or dependency cutover without applicable explicit authorization. Packs consume immutable reviewed versioned artifacts, not floating branches. No secrets in source.
- Work ledger: GitHub issues and linked PRs, using pinned status vocabulary. Label administration must be verified; use exact textual statuses as fallback. Completed source import #1 and CI adoption #6/#7; coordinated shared extraction #4. Owner-approved release tooling adoption #8. Rehearsal is read-only; draft staging requires separate rights review, repository enablement and owner exact-version dispatch (direct or via owner-only console #10; fresh explicit authorization per stage, no replay or automatic retry). Owner manually publishes only after applicable QA/approval; Shared dispatch adoption approved under #8; no other new automation or exceptions authorized.
- Dependency direction: standards govern; library never depends on products; products may depend on approved library artifacts; packs own integration and pack-specific data. Any shared extraction needs demonstrated consumers, narrow contracts, regression evidence and reviewed migration.

Minecraft target for initial migration investigation: 1.21.1 NeoForge; verify exact loader, mappings, Java and dependency versions from donor before selecting build configuration.
