# Kestrel Camera AI
Offline only. Preserve originals and identity. Avoid aggressive saturation and sharpening. Never claim neural inference unless implemented. Test builds and device behaviour separately.

## Engineering gates
Use Android public camera APIs, capability checks per active lens/session, explicit lifecycle ownership, bounded memory, background processing and accessible controls. Validate inputs at execution. Keep lint errors fatal; run unit and instrumented tests. Preserve original files and verify outputs before publishing. Review dependencies and model licences. Never label unimplemented controls as available. See docs/reliability.md and docs/premium-roadmap.md.
