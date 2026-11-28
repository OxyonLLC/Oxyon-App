# Oxyon Android working agreements

**Read docs/OPERATING-BRIEF.md first.** It sets the priorities for all work here: more things a stranger can verify in under 2 minutes without trusting us; Built / Public / Usable kept distinct; no over-claiming; security before features.

Read README.md and docs/handoff.md before changing a feature. Update the handoff alongside each milestone with evidence, verification results, pending work and product decisions.

Work within this project. Owner authorization covers local Android foundation development and testing. Website deployments, provider accounts, production requests that write data, Play Console, release signing and changes to siblings require separate approval.

Use the website catalog as the editorial source. Review each distribution claim and destination. To add a supported product, add its existing public ID and presentation metadata in tools/catalog.mjs, regenerate assets, run the check, then verify Explore on device. Keep unannounced entries out of production resources. The current registry ships with the APK.

Preserve source, network, timestamp and freshness on network views. Keep provider authorization in its owning service. Keep wallets, signing material and producer access outside the Hub.

Use the README commands for verification. Record whether each command actually ran and passed. A procedure becomes a candidate for oxyon-skills after repeatable verification. Keep project-specific state here.

For company branding, consult brand/Oxyon-Identity-Kit-v1/README.md and the visual guide in that directory. The original visual references and digital adaptations are identified there.

For local visual references, start with .local/image-library/visual-reference.html or run python tools/image_library.py --search "asset name". Run python tools/image_library.py to refresh the path inventory from the 2027 tree. The local SQLite index stores filenames and relative paths, including older copies. Search is substring-based. Confirm the source revision, ownership, and image contents before selecting an asset. For company identity, the owner's selected master remains 2028/oxyon-pictures/identity.png. The local gallery and inventory are excluded from Git and Android packaging.
