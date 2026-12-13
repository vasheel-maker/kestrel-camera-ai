# Mandatory reliability contract

Discover capabilities per selected camera and active session. Enable controls only when both hardware support and implemented execution are verified. Disable unsupported controls with accessible explanation; validate every request again at execution. Recompute on lens/mode changes and session failures. Do not infer proprietary OEM features from device brand.

Check memory, storage, permissions and camera availability before work. Bound allocations, use tiled processing where appropriate, handle cancellation and lifecycle changes, release resources, and use CPU fallback for failed acceleration. Preserve original files and publish enhanced outputs only after successful writes. Never silently overwrite originals. Handle incompatible stream combinations and manual/automatic setting conflicts. Use thermal status to throttle optional processing.

Tests: absent camera, denied/revoked permission, fixed-focus lens, no flash, missing RAW, invalid ISO/shutter, camera busy/disconnected, low memory/storage, corrupt image, rotation, cancellation, process death, thermal throttling and failed save. Test on real low-, mid- and high-end devices. Build/lint success alone is not proof of runtime reliability. No claim of zero defects.
